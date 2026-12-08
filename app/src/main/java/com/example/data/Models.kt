package com.example.data

data class MaterialItem(
    val id: String,
    val title: String,
    val mode: String, // "original" or "explanatory"
    val rawText: String,
    val totalSessions: Int,
    val completedSessions: List<Int>,
    val createdAt: Long,
    val updatedAt: Long
)

data class Curiosity(
    val id: Int,
    val question: String,
    val cardIndex: Int
)

data class YouTubeClip(
    val id: String,
    val videoId: String,
    val title: String,
    val channel: String,
    val startSec: Int,
    val endSec: Int,
    val keywords: List<String>
)

data class ReadingCard(
    val number: Int,
    val text: String,
    val highlights: List<String>,
    val glossaryTerms: List<String>,
    val audioConceptTitle: String,
    val audioExplanation: String,
    val videoMatch: YouTubeClip?,
    val curiosityIndex: Int?,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val isExactSubstring: Boolean = true
)

data class SessionData(
    val title: String,
    val topic: String,
    val mode: String,
    val curiosities: List<Curiosity>,
    val cards: List<ReadingCard>
)

sealed interface FeedItem {
    data class Reading(val card: ReadingCard, val readingIndex: Int) : FeedItem
    data class Audio(val conceptTitle: String, val spokenScript: String, val durationSec: Int) : FeedItem
    data class Video(val clip: YouTubeClip) : FeedItem
}

data class VocabularyItem(
    val key: String,
    val displayWord: String,
    val category: String,
    val language: String,
    val meaning: String,
    val sentence: String,
    val materialId: String,
    val isNew: Boolean,
    val learnedAt: Long?,
    val updatedAt: Long
)

data class SessionHistoryItem(
    val id: String,
    val materialId: String,
    val materialTitle: String,
    val sessionNumber: Int,
    val mode: String,
    val correctCount: Int,
    val totalCount: Int,
    val doubtText: String,
    val completedAt: Long
)

data class ReviewBankItem(
    val id: String,
    val materialId: String,
    val materialTitle: String,
    val sourceType: String, // "error" or "doubt"
    val doubtLabel: String? = null,
    val contextText: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val wrongCount: Int,
    val masteredCount: Int,
    val lastReviewedAt: Long,
    val createdAt: Long
)

data class BetaFeedbackItem(
    val id: String,
    val category: String,
    val description: String,
    val status: String,
    val deviceInfo: String,
    val createdAt: Long
)

data class GlossaryLookup(
    val key: String,
    val word: String,
    val sentence: String,
    val loading: Boolean,
    val error: String?,
    val data: GlossaryData?
)

data class GlossaryData(
    val displayWord: String,
    val category: String,
    val language: String,
    val meaning: String
)
