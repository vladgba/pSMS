package x.vladgba.sms

import android.app.Activity
import android.os.Build
import android.os.Bundle

/**
 * Trampoline activity for copying text to clipboard from notifications and widgets.
 * On Android 10+ (API 29+), background components (e.g. BroadcastReceiver) cannot write
 * to the clipboard because ClipboardService requires foreground window focus.
 */
class CopyActivity : Activity() {
    private var done = false

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) copyAndFinish()
    }

    override fun onResume() {
        super.onResume()
        if (hasWindowFocus()) {
            copyAndFinish()
        } else {
            window?.decorView?.postDelayed({ copyAndFinish() }, 250)
        }
    }

    private fun copyAndFinish() {
        if (done) return
        done = true
        val value = intent?.getStringExtra(ActionReceiver.EXTRA_VALUE)
        val otp = intent?.getBooleanExtra(ActionReceiver.EXTRA_OTP, false) ?: false
        if (!value.isNullOrEmpty()) {
            Picks.copy(this, value, otp)
        }
        finish()
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }
}
