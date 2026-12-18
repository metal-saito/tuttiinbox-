package com.cellomsai.tuttiinbox.notification

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.VibrationEffect
import android.os.Vibrator
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.core.alert.AlertAction
import com.cellomsai.tuttiinbox.core.alert.AlertDecider
import com.cellomsai.tuttiinbox.core.alert.AlertSettings
import com.cellomsai.tuttiinbox.core.alert.RingerMode

/**
 * 新着のお知らせ（通知音とバイブ）を実際に鳴らす。
 *
 * 何を鳴らすかの判断は [AlertDecider] に委譲し、端末のマナーモード・サイレントに従う。
 * 音はアプリ同梱の優しいチャイム（`res/raw/gentle_chime.wav`）を使い、
 * 音量は端末の通知音量に対する割合として適用する。
 */
class PostAlerter(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(AudioManager::class.java)

    @Suppress("DEPRECATION")
    private val vibrator = appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    /** 端末の現在の着信モード。 */
    fun currentRingerMode(): RingerMode = when (audioManager?.ringerMode) {
        AudioManager.RINGER_MODE_SILENT -> RingerMode.SILENT
        AudioManager.RINGER_MODE_VIBRATE -> RingerMode.VIBRATE
        else -> RingerMode.NORMAL
    }

    /**
     * [settings] と現在の着信モードに従ってお知らせする。
     *
     * @return 実際に行った内容（マナーモードなどで抑えられた結果を画面に伝えるため）
     */
    fun alert(settings: AlertSettings): AlertAction {
        val action = AlertDecider.decide(settings, currentRingerMode())
        if (action.playSound) playSound(action.volume)
        if (action.vibrate) vibrate()
        return action
    }

    private fun playSound(volume: Float) {
        runCatching {
            val player = MediaPlayer()
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            appContext.resources.openRawResourceFd(R.raw.gentle_chime).use { fd ->
                player.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            player.setVolume(volume, volume)
            player.setOnPreparedListener { it.start() }
            player.setOnCompletionListener { it.release() }
            player.setOnErrorListener { mp, _, _ ->
                mp.release()
                true
            }
            player.prepareAsync()
        }
    }

    private fun vibrate() {
        runCatching {
            vibrator?.vibrate(
                VibrationEffect.createOneShot(VIBRATION_MILLIS, VibrationEffect.DEFAULT_AMPLITUDE),
            )
        }
    }

    private companion object {
        /** バイブレーションの長さ（ミリ秒）。 */
        const val VIBRATION_MILLIS = 250L
    }
}
