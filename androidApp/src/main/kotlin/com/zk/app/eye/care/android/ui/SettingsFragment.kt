package com.zk.app.eye.care.android.ui

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.zk.app.eye.care.android.R
import com.zk.app.eye.care.android.service.DistanceMonitorService
import com.zk.app.eye.care.android.utils.Logger
import com.zk.app.eye.care.android.utils.CrashReporter

class SettingsFragment : PreferenceFragmentCompat() {
    private lateinit var logger: Logger
    private lateinit var crashReporter: CrashReporter
    private lateinit var prefs: SharedPreferences

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)
        logger = Logger(javaClass.simpleName)
        crashReporter = CrashReporter()
        prefs = preferenceManager.sharedPreferences!!

        val distanceWarningEnabledPref = findPreference<Preference>("distance_warning_enabled")
        val warningDistancePref = findPreference<Preference>("warning_distance")
        val warningAnglePref = findPreference<Preference>("warning_angle")

        distanceWarningEnabledPref?.setOnPreferenceChangeListener { _, newValue ->
            DistanceMonitorService.setDistanceWarningEnabled(requireContext(), newValue as Boolean)
            true
        }

        warningDistancePref?.setOnPreferenceChangeListener { _, newValue ->
            try {
                val distance = newValue.toString().toFloat()
                DistanceMonitorService.setWarningDistance(requireContext(), distance)
                true
            } catch (e: Exception) {
                crashReporter.report(e)
                logger.error("Invalid distance value: ${e.message}")
                false
            }
        }

        warningAnglePref?.setOnPreferenceChangeListener { _, newValue ->
            try {
                val angle = newValue.toString().toFloat()
                DistanceMonitorService.setWarningAngle(requireContext(), angle)
                true
            } catch (e: Exception) {
                crashReporter.report(e)
                logger.error("Invalid angle value: ${e.message}")
                false
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return super.onCreateView(inflater, container, savedInstanceState)
    }
}