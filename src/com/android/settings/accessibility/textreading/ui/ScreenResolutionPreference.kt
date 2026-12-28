/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.accessibility.textreading.ui

import android.content.Context
import androidx.preference.Preference
import com.android.settings.R
import com.android.settings.display.ScreenResolutionController
import com.android.settings.display.ScreenResolutionFragment
import com.android.settings.display.checkSupportedResolutions
import com.android.settingslib.metadata.preferencesapi.preconditions.PreconditionStability
import com.android.settingslib.metadata.PreferenceAvailabilityProvider
import com.android.settingslib.metadata.PreferenceLifecycleContext
import com.android.settingslib.metadata.PreferenceLifecycleProvider
import com.android.settingslib.metadata.PreferenceMetadata
import com.android.settingslib.metadata.PreferenceSummaryProvider
import com.android.settingslib.metadata.UI_ONLY_PREFERENCE
import com.android.settingslib.preference.PreferenceBinding

/**
 * Preference that navigates to the [ScreenResolutionFragment] so users can switch the screen
 * resolution.
 *
 * This is a UI-only entry point: the actual value/API surface is provided by
 * `ScreenResolutionApiScreen` (when the corresponding flag is enabled), hence it is tagged with
 * [UI_ONLY_PREFERENCE].
 */
internal class ScreenResolutionPreference :
    PreferenceMetadata,
    PreferenceBinding,
    PreferenceSummaryProvider,
    PreferenceAvailabilityProvider,
    PreferenceLifecycleProvider {

    override val key: String
        get() = KEY

    override val purpose: Int
        get() = R.string.screen_resolution_purpose

    override val title: Int
        get() = R.string.screen_resolution_title

    override val keywords: Int
        get() = R.string.keywords_screen_resolution

    override fun tags(context: Context): Array<String> = arrayOf(UI_ONLY_PREFERENCE)

    override val availabilityDescription =
        "The device must support switching between multiple display resolutions."

    override fun getAvailabilityStability() = PreconditionStability.STABLE_UNTIL_APK_UPDATE

    override fun isAvailable(context: Context): Boolean = context.checkSupportedResolutions()

    override fun getSummary(context: Context): CharSequence? =
        ScreenResolutionController(context, KEY).summary

    override fun bind(preference: Preference, metadata: PreferenceMetadata) {
        super.bind(preference, metadata)
        // Opens the legacy ScreenResolutionFragment when the row is clicked.
        preference.fragment = ScreenResolutionFragment::class.java.name
    }

    override fun onResume(context: PreferenceLifecycleContext) {
        // Refresh the summary (current resolution) after returning from the fragment.
        context.notifyPreferenceChange(KEY)
    }

    companion object {
        const val KEY = "screen_resolution"
    }
}
