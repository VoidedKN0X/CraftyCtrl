package com.vknxworks.craftyctrl

import android.app.Application

/** Only here so code outside composables can read strings.xml (see [AppStrings]). */
class CraftyCtrlApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppStrings.context = this
        com.vknxworks.craftyctrl.data.lock.Lock.finishReset(this)
        // The panels the user accepted plain HTTP for.
        com.vknxworks.craftyctrl.data.CleartextPolicy.init(this)
        // The self-signed certificates the user confirmed by fingerprint.
        com.vknxworks.craftyctrl.data.CertPins.init(this)
        // Registers with ntfy again (same address) when push from Crafty is on.
        com.vknxworks.craftyctrl.push.Push.start(this)
    }
}
