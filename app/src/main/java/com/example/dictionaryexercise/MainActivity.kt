package com.example.dictionaryexercise

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DictionaryDbHelper
    private lateinit var suggestionAdapter: SuggestionAdapter
    private lateinit var searchInput: TextInputEditText
    private lateinit var lookupButton: MaterialButton
    private lateinit var stateTitle: TextView
    private lateinit var stateSubtitle: TextView
    private lateinit var definitionCard: MaterialCardView
    private lateinit var definitionWord: TextView
    private lateinit var definitionText: TextView
    private lateinit var suggestionHeader: TextView
    private lateinit var suggestionList: RecyclerView
    private lateinit var emptyStateText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DictionaryDbHelper(this)
        bindViews()
        setupRecyclerView()
        setupActions()
        showWelcomeState()
    }

    private fun bindViews() {
        searchInput = findViewById(R.id.searchInput)
        lookupButton = findViewById(R.id.lookupButton)
        stateTitle = findViewById(R.id.stateTitle)
        stateSubtitle = findViewById(R.id.stateSubtitle)
        definitionCard = findViewById(R.id.definitionCard)
        definitionWord = findViewById(R.id.definitionWord)
        definitionText = findViewById(R.id.definitionText)
        suggestionHeader = findViewById(R.id.suggestionHeader)
        suggestionList = findViewById(R.id.suggestionList)
        emptyStateText = findViewById(R.id.emptyStateText)
    }

    private fun setupRecyclerView() {
        suggestionAdapter = SuggestionAdapter { entry ->
            searchInput.setText(entry.word)
            showDefinition(entry)
        }

        suggestionList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = suggestionAdapter
        }
    }

    private fun setupActions() {
        lookupButton.setOnClickListener {
            lookupWord()
        }

        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                lookupWord()
                true
            } else {
                false
            }
        }
    }

    private fun lookupWord() {
        val query = searchInput.text?.toString()?.trim().orEmpty()
        if (query.isBlank()) {
            showMessage(getString(R.string.empty_query_message))
            return
        }

        val exactMatch = dbHelper.findExactWord(query)
        if (exactMatch != null) {
            showDefinition(exactMatch)
            return
        }

        val suggestions = dbHelper.findContainingWords(query)
        if (suggestions.isNotEmpty()) {
            showSuggestions(query, suggestions)
        } else {
            showEmptySearch(query)
        }
    }

    private fun showDefinition(entry: DictionaryEntry) {
        stateTitle.text = getString(R.string.definition_title)
        stateSubtitle.text = getString(R.string.definition_subtitle, entry.word)
        definitionWord.text = entry.word
        definitionText.text = entry.definition
        definitionCard.isVisible = true
        suggestionHeader.isVisible = false
        suggestionList.isVisible = false
        emptyStateText.isVisible = false
    }

    private fun showSuggestions(query: String, suggestions: List<DictionaryEntry>) {
        stateTitle.text = getString(R.string.suggestion_title)
        stateSubtitle.text = getString(R.string.suggestion_subtitle, query)
        definitionCard.isVisible = false
        emptyStateText.isVisible = false
        suggestionHeader.isVisible = true
        suggestionList.isVisible = true
        suggestionAdapter.submitList(suggestions)
    }

    private fun showEmptySearch(query: String) {
        stateTitle.text = getString(R.string.not_found_title)
        stateSubtitle.text = getString(R.string.not_found_subtitle, query)
        definitionCard.isVisible = false
        suggestionHeader.isVisible = false
        suggestionList.isVisible = false
        emptyStateText.isVisible = true
        emptyStateText.text = getString(R.string.no_result_message, query)
    }

    private fun showWelcomeState() {
        stateTitle.text = getString(R.string.welcome_title)
        stateSubtitle.text = getString(R.string.welcome_subtitle)
        definitionCard.isVisible = false
        suggestionHeader.isVisible = false
        suggestionList.isVisible = false
        emptyStateText.isVisible = true
        emptyStateText.text = getString(R.string.welcome_hint)
    }

    private fun showMessage(message: String) {
        stateTitle.text = getString(R.string.lookup_prompt_title)
        stateSubtitle.text = getString(R.string.lookup_prompt_subtitle)
        definitionCard.isVisible = false
        suggestionHeader.isVisible = false
        suggestionList.isVisible = false
        emptyStateText.isVisible = true
        emptyStateText.text = message
    }
}
