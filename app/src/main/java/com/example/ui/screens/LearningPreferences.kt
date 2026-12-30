package com.example.ui.screens

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages user progress and completed lesson IDs in the Learning Center.
 */
class LearningPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("learning_hub_prefs", Context.MODE_PRIVATE)

    private val _completedLessonIds = MutableStateFlow<Set<String>>(loadCompletedLessonIds())
    val completedLessonIds: StateFlow<Set<String>> = _completedLessonIds.asStateFlow()

    private fun loadCompletedLessonIds(): Set<String> {
        return prefs.getStringSet(KEY_COMPLETED_LESSONS, emptySet()) ?: emptySet()
    }

    fun toggleLessonCompleted(lessonId: String) {
        val current = _completedLessonIds.value.toMutableSet()
        if (current.contains(lessonId)) {
            current.remove(lessonId)
        } else {
            current.add(lessonId)
        }
        prefs.edit().putStringSet(KEY_COMPLETED_LESSONS, current).apply()
        _completedLessonIds.value = current
    }

    fun markLessonCompleted(lessonId: String, completed: Boolean) {
        val current = _completedLessonIds.value.toMutableSet()
        if (completed) {
            current.add(lessonId)
        } else {
            current.remove(lessonId)
        }
        prefs.edit().putStringSet(KEY_COMPLETED_LESSONS, current).apply()
        _completedLessonIds.value = current
    }

    fun isLessonCompleted(lessonId: String): Boolean {
        return _completedLessonIds.value.contains(lessonId)
    }

    companion object {
        private const val KEY_COMPLETED_LESSONS = "key_completed_lesson_ids"
    }
}
