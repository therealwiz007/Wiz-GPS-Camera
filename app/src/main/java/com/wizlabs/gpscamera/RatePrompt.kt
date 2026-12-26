package com.wizlabs.gpscamera

import android.content.Context

/**
 * The "rate us on Google Play" dialog shown before the second photo after the app is opened, until the user taps
 * Rate. Google never says whether a rating was left, so tapping Rate is what counts as rated.
 */
object RatePrompt {
    /** Captures saved since the app was opened. */
    var photosThisOpen = 0
        private set
    var shownThisOpen = false
        private set

    /** A fresh open of the app (not a rotation or a process restore). */
    fun newOpen() { photosThisOpen = 0; shownThisOpen = false }
    fun photoSaved() { photosThisOpen++ }
    fun shown() { shownThisOpen = true }

    fun shouldShow(photos: Int, rated: Boolean, shown: Boolean): Boolean = photos >= 1 && !rated && !shown

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences("wiz_rate", Context.MODE_PRIVATE)
    fun due(c: Context): Boolean = shouldShow(photosThisOpen, prefs(c).getBoolean("rated", false), shownThisOpen)
    fun markRated(c: Context) = prefs(c).edit().putBoolean("rated", true).apply()
}
