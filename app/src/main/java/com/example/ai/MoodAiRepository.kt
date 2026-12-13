package com.example.ai

import android.util.Log
import com.example.data.DishCatalog
import com.example.model.AiMoodPick
import com.example.model.AppLanguage
import com.example.model.DietaryFilter
import com.example.model.MoodContext
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "MoodAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class MoodAiRepository {

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "picks" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "dishId" to Schema.string(description = "Exact dish id from the provided eligible catalog"),
                        "reason" to Schema.string(description = "1-2 short appetizing sentences explaining why this dish fits the user's mood/context in the requested language"),
                        "matchScore" to Schema.integer(description = "Match confidence score from 85 to 99")
                    )
                ),
                description = "Strictly 5 best-matching dish picks from the provided eligible catalog"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = this@MoodAiRepository.responseSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun getTop5MoodPicks(
        mood: MoodContext,
        dietaryFilter: DietaryFilter,
        language: AppLanguage
    ): List<AiMoodPick> {
        val eligibleDishes = DishCatalog.filterDishes(dietaryFilter = dietaryFilter)
        require(eligibleDishes.size >= 5) { "Not enough eligible dishes for filter $dietaryFilter" }

        val catalogSummary = eligibleDishes.joinToString("\n") { d ->
            val dietTag = if (d.pureVeg) "VEG" else "NON_VEG"
            "- id=${d.id} | name=${d.name} | origin=${d.stateOrOrigin} | diet=$dietTag | spice=${d.spiceLevel}/3 | moods=${d.moodTags.joinToString(",") { it.id }} | desc=${d.shortDesc}"
        }

        val languageInstruction = when (language) {
            AppLanguage.HINGLISH -> "Write every 'reason' in warm, conversational Hinglish (Roman script, e.g., 'Baarish mein garma-garam...', 'Yeh dish mood fresh kar degi')."
            AppLanguage.INDORI -> "Write every 'reason' in authentic Indori slang (Roman script using 'Bhiya', 'Ek number', 'Jhakas', 'Sarafa', 'Chatkara')."
            AppLanguage.RAJASTHANI -> "Write every 'reason' in warm Rajasthani/Marwari flavor (Roman script using 'Khamma Ghani', 'Ekdam chokho', 'Sa', 'Garma-garam')."
            AppLanguage.HINDI -> "Write every 'reason' in natural, appetizing pure Hindi (Devanagari script)."
            AppLanguage.ENGLISH -> "Write every 'reason' in crisp, warm, appetizing English."
        }

        val dietRule = when (dietaryFilter) {
            DietaryFilter.VEG -> "STRICT RULE: Select ONLY Pure Veg dishes (diet=VEG). NEVER pick any NON_VEG dish."
            DietaryFilter.NON_VEG -> "STRICT RULE: Select ONLY Non-Veg dishes (diet=NON_VEG)."
            DietaryFilter.BOTH -> "Include a balanced, appetizing mix of Indian regional and global dishes."
        }

        val prompt = """
            You are Badmosh's culinary mood sommelier.
            The user's current mood/context is: ${mood.name} (${mood.emoji}).
            $dietRule
            $languageInstruction

            From ONLY the eligible catalog below, select STRICTLY the Top 5 distinct dishes that best soothe, energize, or match the user's exact mood/condition.
            Return exact `dishId` values from the catalog (no invented IDs, no duplicates).

            Eligible Catalog:
            $catalogSummary
        """.trimIndent()

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }

        val root = JSONObject(jsonString)
        val picksArray = root.getJSONArray("picks")
        val eligibleById = eligibleDishes.associateBy { it.id }
        val result = mutableListOf<AiMoodPick>()
        val seenIds = mutableSetOf<String>()

        for (i in 0 until picksArray.length()) {
            if (result.size >= 5) break
            val item = picksArray.getJSONObject(i)
            val id = item.optString("dishId")
            val dish = eligibleById[id]
            if (dish != null && seenIds.add(id)) {
                val reason = item.optString("reason").ifBlank { dish.shortDesc }
                val score = item.optInt("matchScore", 95 - i).coerceIn(80, 99)
                result.add(AiMoodPick(dish = dish, aiReason = reason, matchScore = score))
            }
        }

        // Top up strictly from mood-matched eligible dishes ONLY if Gemini returned fewer than 5 valid IDs
        if (result.size < 5) {
            val remaining = eligibleDishes
                .filter { it.id !in seenIds }
                .sortedByDescending { if (mood in it.moodTags) 1 else 0 }
            for (extra in remaining) {
                if (result.size >= 5) break
                result.add(
                    AiMoodPick(
                        dish = extra,
                        aiReason = extra.shortDesc,
                        matchScore = 88
                    )
                )
            }
        }

        return result.take(5)
    }
}
