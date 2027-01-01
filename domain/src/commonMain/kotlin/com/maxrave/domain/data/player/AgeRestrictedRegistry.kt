package com.maxrave.domain.data.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * The videos YouTube refused to hand out because they are age-restricted, in this run of the app.
 *
 * Every extractor fetches streams without the user's session, so an age-restricted video fails in
 * all of them ("This age-restricted video cannot be watched anonymously" / LOGIN_REQUIRED "Sign in
 * to confirm your age"). Retrying cannot fix that, so the extractors record it here and the player
 * skips the track instead of retrying it for minutes in silence.
 *
 * In memory on purpose, like [LiveStreamRegistry]: the next run asks YouTube again.
 */
object AgeRestrictedRegistry {
    private val ids = MutableStateFlow<Set<String>>(emptySet())

    fun isAgeRestricted(videoId: String): Boolean = videoId in ids.value

    fun record(
        videoId: String,
        ageRestricted: Boolean,
    ) = ids.update { if (ageRestricted) it + videoId else it - videoId }

    /** Whether an extractor's failure message is YouTube's age gate rather than any other failure. */
    fun isAgeGateMessage(message: String?): Boolean =
        message != null &&
            (message.contains("age-restricted", ignoreCase = true) || message.contains("confirm your age", ignoreCase = true))
}
