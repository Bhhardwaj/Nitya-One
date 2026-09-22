package com.nityaone.app.ai.config

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.nityaone.app.BuildConfig

/**
 * Manages Firebase App Check initialization.
 * - DEBUG: Uses DebugAppCheckProviderFactory for local emulators and development.
 * - PRODUCTION: Uses PlayIntegrityAppCheckProviderFactory for real devices via Google Play.
 *
 * Firebase Console Setup Required:
 * 1. Register Android app in Firebase Console with SHA-256 fingerprint.
 * 2. Under App Check -> Apps, register your app with Play Integrity.
 * 3. In Debug mode, copy the debug token printed in Logcat and register it under Debug Tokens in Firebase Console.
 */
object AppCheckHelper {
    private const val TAG = "AppCheckHelper"

    fun initAppCheck(context: Context) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                try {
                    FirebaseApp.initializeApp(context)
                } catch (_: Exception) {
                    // Google Services resources may not be bundled in development or test environments
                }
            }

            if (FirebaseApp.getApps(context).isEmpty()) {
                Log.i(TAG, "Default FirebaseApp is not initialized; skipping Firebase App Check.")
                return
            }

            val appCheck = FirebaseAppCheck.getInstance()
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "Initializing Firebase App Check with Debug provider")
                appCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
            } else {
                Log.d(TAG, "Initializing Firebase App Check with Play Integrity provider")
                appCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance()
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Firebase App Check initialization skipped: ${e.message}")
        }
    }
}
