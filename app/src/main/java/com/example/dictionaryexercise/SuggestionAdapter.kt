package com.example.dictionaryexercise

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class SuggestionAdapter(
    private val onItemClick: (DictionaryEntry) -> Unit
) : RecyclerView.Adapter<SuggestionAdapter.SuggestionViewHolder>() {

    private val items = mutableListOf<DictionaryEntry>()

    fun submitList(entries: List<DictionaryEntry>) {
        items.clear()
        items.addAll(entries)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_suggestion,
            parent,
            false
        )
        return SuggestionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class SuggestionViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.suggestionCard)
        private val wordText: TextView = itemView.findViewById(R.id.wordText)
        private val definitionPreviewText: TextView = itemView.findViewById(R.id.definitionPreviewText)

        fun bind(entry: DictionaryEntry) {
            wordText.text = entry.word
            definitionPreviewText.text = entry.definition
            cardView.setOnClickListener { onItemClick(entry) }
        }
    }
}
