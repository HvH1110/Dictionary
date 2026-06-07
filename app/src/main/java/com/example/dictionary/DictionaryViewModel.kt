package com.example.dictionary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class SearchResult {
    object Idle : SearchResult()
    data class ExactMatch(val word: Word) : SearchResult()
    data class SubstringMatches(val words: List<Word>) : SearchResult()
    object NoMatch : SearchResult()
}

class DictionaryViewModel(application: Application) : AndroidViewModel(application) {
    private val wordDao = AppDatabase.getDatabase(application).wordDao()

    private val _searchResult = MutableStateFlow<SearchResult>(SearchResult.Idle)
    val searchResult: StateFlow<SearchResult> = _searchResult

    init {
        viewModelScope.launch {
            val sampleWords = listOf(
                Word(word = "apple", definition = "A round fruit with red or green skin."),
                Word(word = "apply", definition = "To make a formal application or request."),
                Word(word = "application", definition = "A formal request to an authority."),
                Word(word = "banana", definition = "A long curved fruit which grows in clusters."),
                Word(word = "book", definition = "A written or printed work consisting of pages."),
                Word(word = "test", definition = "A procedure intended to establish the quality, performance, or reliability of something."),
                Word(word = "verisimilitude", definition = "The appearance of being true or real."),
                Word(word = "android", definition = "An open-source operating system used for smartphones and tablets."),
                Word(word = "kotlin", definition = "A modern, cross-platform, statically typed, general-purpose programming language."),
                Word(word = "compose", definition = "A modern toolkit for building native Android UI."),
                Word(word = "database", definition = "A structured set of data held in a computer."),
                Word(word = "interface", definition = "A point where two systems, subjects, organizations, etc., meet and interact."),
                Word(word = "function", definition = "A relationship or expression involving one or more variables."),
                Word(word = "variable", definition = "An element, feature, or factor that is liable to vary or change."),
                Word(word = "object", definition = "A material thing that can be seen and touched."),
                Word(word = "class", definition = "A set or category of things having some property or attribute in common."),
                Word(word = "algorithm", definition = "A process or set of rules to be followed in calculations or other problem-solving operations.")
            )
            // In a real app, you'd check if DB is empty before inserting
            wordDao.insertAll(sampleWords)
        }
    }

    fun lookup(query: String) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isBlank()) {
            _searchResult.value = SearchResult.Idle
            return
        }

        viewModelScope.launch {
            val exactMatch = wordDao.getWord(trimmedQuery)
            if (exactMatch != null) {
                _searchResult.value = SearchResult.ExactMatch(exactMatch)
            } else {
                val matches = wordDao.searchWords(trimmedQuery).first()
                if (matches.isNotEmpty()) {
                    _searchResult.value = SearchResult.SubstringMatches(matches)
                } else {
                    _searchResult.value = SearchResult.NoMatch
                }
            }
        }
    }
}
