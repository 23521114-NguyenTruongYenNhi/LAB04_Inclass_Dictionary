package com.example.dictionaryexercise

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DictionaryDbHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_WORDS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_WORD TEXT NOT NULL UNIQUE,
                $COLUMN_DEFINITION TEXT NOT NULL
            )
            """.trimIndent()
        )

        seedDictionary(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WORDS")
        onCreate(db)
    }

    fun findExactWord(query: String): DictionaryEntry? {
        if (query.isBlank()) return null

        val db = readableDatabase
        val cursor = db.query(
            TABLE_WORDS,
            arrayOf(COLUMN_WORD, COLUMN_DEFINITION),
            "LOWER($COLUMN_WORD) = ?",
            arrayOf(query.trim().lowercase()),
            null,
            null,
            null,
            "1"
        )

        cursor.use {
            return if (it.moveToFirst()) {
                DictionaryEntry(
                    word = it.getString(it.getColumnIndexOrThrow(COLUMN_WORD)),
                    definition = it.getString(it.getColumnIndexOrThrow(COLUMN_DEFINITION))
                )
            } else {
                null
            }
        }
    }

    fun findContainingWords(query: String): List<DictionaryEntry> {
        if (query.isBlank()) return emptyList()

        val db = readableDatabase
        val results = mutableListOf<DictionaryEntry>()
        val cursor = db.query(
            TABLE_WORDS,
            arrayOf(COLUMN_WORD, COLUMN_DEFINITION),
            "LOWER($COLUMN_WORD) LIKE ?",
            arrayOf("%${query.trim().lowercase()}%"),
            null,
            null,
            "$COLUMN_WORD COLLATE NOCASE ASC"
        )

        cursor.use {
            while (it.moveToNext()) {
                results.add(
                    DictionaryEntry(
                        word = it.getString(it.getColumnIndexOrThrow(COLUMN_WORD)),
                        definition = it.getString(it.getColumnIndexOrThrow(COLUMN_DEFINITION))
                    )
                )
            }
        }
        return results
    }

    private fun seedDictionary(db: SQLiteDatabase) {
        DEFAULT_WORDS.forEach { entry ->
            val values = ContentValues().apply {
                put(COLUMN_WORD, entry.word)
                put(COLUMN_DEFINITION, entry.definition)
            }
            db.insert(TABLE_WORDS, null, values)
        }
    }

    companion object {
        private const val DATABASE_NAME = "dictionary.db"
        private const val DATABASE_VERSION = 2
        private const val TABLE_WORDS = "words"
        private const val COLUMN_ID = "id"
        private const val COLUMN_WORD = "word"
        private const val COLUMN_DEFINITION = "definition"

        private val DEFAULT_WORDS = listOf(
            DictionaryEntry("algorithm", "A step-by-step method used to solve a problem or perform a computation."),
            DictionaryEntry("android", "An operating system from Google designed primarily for touchscreen mobile devices."),
            DictionaryEntry("application", "A software program created to help users perform specific tasks."),
            DictionaryEntry("array", "A collection of elements stored in sequence and accessed by index."),
            DictionaryEntry("awesome", "Extremely impressive, excellent, or inspiring admiration."),
            DictionaryEntry("beauty", "A quality that gives pleasure to the senses or the mind."),
            DictionaryEntry("beautiful", "Pleasing the senses or mind aesthetically; very attractive."),
            DictionaryEntry("book", "A written or printed work consisting of pages bound together."),
            DictionaryEntry("brave", "Showing courage and readiness to face danger or difficulty."),
            DictionaryEntry("bright", "Giving out or reflecting a lot of light; intelligent and quick-witted."),
            DictionaryEntry("calm", "Not showing or feeling nervousness, anger, or strong emotions."),
            DictionaryEntry("cat", "A small domesticated carnivorous mammal often kept as a pet."),
            DictionaryEntry("cloud", "A visible mass of condensed water vapor in the sky; also remote internet-based computing resources."),
            DictionaryEntry("computer", "An electronic device that processes data according to instructions."),
            DictionaryEntry("database", "An organized collection of data that can be stored, managed, and retrieved."),
            DictionaryEntry("debug", "To identify, analyze, and fix errors in a program."),
            DictionaryEntry("developer", "A person who creates software applications or systems."),
            DictionaryEntry("dictionary", "A reference source that stores words together with their meanings."),
            DictionaryEntry("dog", "A domesticated mammal known for loyalty and companionship."),
            DictionaryEntry("education", "The process of receiving or giving systematic instruction."),
            DictionaryEntry("elegant", "Graceful and stylish in appearance or manner."),
            DictionaryEntry("energy", "The strength and vitality required for sustained activity."),
            DictionaryEntry("family", "A group of people related by blood, marriage, or close bonds."),
            DictionaryEntry("fragment", "A reusable portion of an Android user interface hosted by an activity."),
            DictionaryEntry("friend", "A person whom one knows, likes, and trusts."),
            DictionaryEntry("function", "A named block of code that performs a specific task."),
            DictionaryEntry("gradle", "The build automation tool commonly used in Android projects."),
            DictionaryEntry("happy", "Feeling or showing pleasure and contentment."),
            DictionaryEntry("house", "A building for human habitation."),
            DictionaryEntry("intent", "An Android messaging object used to request an action from another app component."),
            DictionaryEntry("java", "A popular object-oriented programming language used in many software systems."),
            DictionaryEntry("kind", "Having or showing a friendly, generous, and considerate nature."),
            DictionaryEntry("kotlin", "A modern programming language officially supported for Android development."),
            DictionaryEntry("layout", "The arrangement of visual elements on a screen."),
            DictionaryEntry("library", "A reusable package of code that provides specific functionality."),
            DictionaryEntry("lifecycle", "The series of states and callbacks an Android component goes through."),
            DictionaryEntry("love", "An intense feeling of deep affection."),
            DictionaryEntry("manifest", "The Android project file that declares app components and essential configuration."),
            DictionaryEntry("mobile", "Able to move or be moved easily; commonly relating to smartphones and tablets."),
            DictionaryEntry("nature", "The physical world and everything in it that is not made by humans."),
            DictionaryEntry("network", "A group of connected computers or devices that share resources."),
            DictionaryEntry("peace", "Freedom from disturbance; tranquility."),
            DictionaryEntry("phone", "A device used to make and receive calls and other communications."),
            DictionaryEntry("practice", "Repeated exercise in or performance of an activity to improve skill."),
            DictionaryEntry("recycler", "A UI component that efficiently displays scrollable collections of items."),
            DictionaryEntry("school", "An institution for educating children or students."),
            DictionaryEntry("science", "The systematic study of the structure and behavior of the physical and natural world."),
            DictionaryEntry("search", "To look carefully for something or to try to find information."),
            DictionaryEntry("smart", "Intelligent or clever; stylish in appearance."),
            DictionaryEntry("student", "A person who is studying at a school, college, or university."),
            DictionaryEntry("sqlite", "A lightweight relational database engine embedded directly in applications."),
            DictionaryEntry("strong", "Having power, vigor, or resilience."),
            DictionaryEntry("success", "The accomplishment of a goal or purpose."),
            DictionaryEntry("teacher", "A person who teaches, especially in a school."),
            DictionaryEntry("technology", "The application of scientific knowledge for practical purposes."),
            DictionaryEntry("travel", "To make a journey, typically over some distance."),
            DictionaryEntry("university", "An educational institution designed for higher learning and research."),
            DictionaryEntry("water", "A clear liquid essential for most plant and animal life."),
            DictionaryEntry("widget", "A user interface element such as a button, text field, or image.")
        )
    }
}
