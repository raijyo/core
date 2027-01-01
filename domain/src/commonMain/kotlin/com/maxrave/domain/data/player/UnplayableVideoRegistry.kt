package com.maxrave.domain.data.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * The videos YouTube's player answered as not playable (UNPLAYABLE or ERROR), in this run of the app.
 *
 * The player request is made with the user's session and, for UNPLAYABLE, once more as the YouTube
 * web client, so a refusal that survives both is YouTube's final answer for this video. Retrying it
 * only kept the player silent for minutes and then stopped playback, so the resolver records it here
 * and the player skips the track instead.
 *
 * In memory on purpose, like [AgeRestrictedRegistry]: the next run asks YouTube again, and an OK
 * answer in this run removes the video again.
 */
object UnplayableVideoRegistry {
    private val ids = MutableStateFlow<Set<String>>(emptySet())

    fun isUnplayable(videoId: String): Boolean = videoId in ids.value

    fun record(
        videoId: String,
        unplayable: Boolean,
    ) = ids.update { if (unplayable) it + videoId else it - videoId }

    /** Player statuses that mean this video cannot be played, as opposed to a bot check or sign-in prompt. */
    fun isFinalRefusal(status: String?): Boolean = status == "UNPLAYABLE" || status == "ERROR"
}
