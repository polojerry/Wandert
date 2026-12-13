package com.wandert

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/** Lets this debug build call the model, once its secret (see logcat) is registered in the Firebase console. */
internal fun installAppCheck(context: Context) {
    // Without google-services.json there is no Firebase app, and the chat shows "Agent unavailable".
    if (FirebaseApp.getApps(context).isEmpty()) return
    Firebase.appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
}
