package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Safe Firebase Bridge that guarantees zero crashes when `google-services.json`
 * is missing during Debug / GitHub Actions builds. Automatically falls back to
 * Local/Mock mode when Firebase is not configured, and activates cloud sync immediately
 * once `google-services.json` is added.
 */
object FirebaseSafeBridge {
    private const val TAG = "FirebaseSafeBridge"

    @Volatile
    private var initializedChecked = false

    @Volatile
    private var firebaseAvailable = false

    fun initializeSafely(context: Context): Boolean {
        if (initializedChecked) return firebaseAvailable
        synchronized(this) {
            if (initializedChecked) return firebaseAvailable
            firebaseAvailable = try {
                val apps = FirebaseApp.getApps(context.applicationContext)
                if (apps.isNotEmpty()) {
                    true
                } else {
                    val app = FirebaseApp.initializeApp(context.applicationContext)
                    app != null
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Firebase unavailable, activating Local/Mock Fallback: ${t.message}")
                false
            }
            initializedChecked = true
            return firebaseAvailable
        }
    }

    fun getCurrentAuthEmailOrNull(): String? {
        if (!firebaseAvailable) return null
        return try {
            FirebaseAuth.getInstance().currentUser?.email
        } catch (_: Throwable) {
            null
        }
    }

    fun getFirestoreOrNull(): FirebaseFirestore? {
        if (!firebaseAvailable) return null
        return try {
            FirebaseFirestore.getInstance()
        } catch (t: Throwable) {
            Log.w(TAG, "Firestore fallback active: ${t.message}")
            null
        }
    }

    fun syncUserBalanceToCloud(userId: String, newCoins: Int) {
        val db = getFirestoreOrNull() ?: return
        try {
            db.collection("users").document(userId)
                .update("coins", newCoins)
        } catch (t: Throwable) {
            Log.w(TAG, "Cloud balance sync skipped in fallback: ${t.message}")
        }
    }
}
