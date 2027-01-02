package com.qafashtak.settings

import android.content.Context

/** مفيش اهتزاز خلاص — كل تنبيه بقى صوت قصير */
object Alerts {
    fun buzz(ctx: Context, ms: Long) {
        Sound.tap()
    }

    fun timeUp(ctx: Context) {
        Sound.win()
    }
}
