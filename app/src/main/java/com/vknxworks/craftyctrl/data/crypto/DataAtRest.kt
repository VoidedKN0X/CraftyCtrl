package com.vknxworks.craftyctrl.data.crypto

import android.content.Context

/**
 * The one [DataKeyStore] of the app: the data key in `data.key` in the app's private folder, wrapped by the
 * Keystore key `craftyctrl_data_at_rest`. Separate from the keys that protect the login and the app lock.
 */
object DataAtRest {
    private const val ALIAS = "craftyctrl_data_at_rest"

    @Volatile
    private var store: DataKeyStore? = null

    private fun store(context: Context): DataKeyStore = store ?: synchronized(this) {
        store ?: DataKeyStore(context.applicationContext.filesDir, KeystoreWrapper(ALIAS)).also { store = it }
    }

    /**
     * The data key, made the first time it's needed. One the phone really lost makes way for a new one (it is kept
     * beside it). Null when the phone's secure storage doesn't answer now: nothing may be written then. Slow the first time in a run (it asks the phone's secure
     * hardware): never call it on the main thread.
     */
    fun key(context: Context): ByteArray? = try {
        store(context).keyForNew()
    } catch (e: Throwable) {
        null
    }
}
