package org.phalanx.android.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Records the classes and methods a cold start touches, so release builds compile them ahead of
 * time instead of interpreting them on the first launches. Sign in on the device first: a signed-in
 * start reaches the chat list, which is the start worth recording.
 *
 * Start-up only for now: opening a chat and scrolling it can be added to the block as they are
 * scripted, and each journey makes the profile cover more of the app.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(packageName = TARGET_PACKAGE, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
    }
}
