package com.cellomsai.tuttiinbox.core.alert

import kotlinx.serialization.Serializable

/** 通知音量の最小値（%）。0 は音を鳴らさない。 */
const val VOLUME_PERCENT_MIN = 0

/** 通知音量の最大値（%）。 */
const val VOLUME_PERCENT_MAX = 100

/** 通知音量の初期値（%）。控えめに鳴るよう小さめにしている。 */
const val VOLUME_PERCENT_DEFAULT = 30

/** 音量スライダーの刻み幅（%）。 */
const val VOLUME_PERCENT_STEP = 10

/**
 * 新着のお知らせ（音・バイブ）に関するユーザー設定。
 *
 * @property volumePercent 通知音の大きさ。端末の通知音量に対する割合（0〜100）
 * @property vibrate バイブレーションを使うか
 */
@Serializable
data class AlertSettings(
    val volumePercent: Int = VOLUME_PERCENT_DEFAULT,
    val vibrate: Boolean = true,
) {
    /** 範囲外の値を丸めた設定を返す（壊れた保存データへの備え）。 */
    fun normalized(): AlertSettings =
        copy(volumePercent = volumePercent.coerceIn(VOLUME_PERCENT_MIN, VOLUME_PERCENT_MAX))
}

/** 端末の着信モード。Android の `AudioManager.ringerMode` に対応する。 */
enum class RingerMode {
    /** 通常（音あり） */
    NORMAL,

    /** マナーモード（バイブのみ） */
    VIBRATE,

    /** サイレント（音もバイブもなし） */
    SILENT,
}

/**
 * 実際に行うお知らせの内容。
 *
 * @property volume 鳴らす音量（0.0〜1.0）。0 なら音を鳴らさない
 * @property vibrate バイブレーションを行うか
 */
data class AlertAction(
    val volume: Float,
    val vibrate: Boolean,
) {
    /** 音を鳴らすか。 */
    val playSound: Boolean get() = volume > 0f

    /** 音もバイブも行わないか。 */
    val isSilent: Boolean get() = !playSound && !vibrate
}

/** ユーザー設定と端末の着信モードから、お知らせの内容を決める。Android 非依存。 */
object AlertDecider {

    /**
     * マナーモードに従ってお知らせの内容を決める。
     *
     * - 通常: 設定した音量で鳴らし、設定がオンならバイブも行う
     * - マナーモード: 音は鳴らさず、設定がオンならバイブのみ行う
     * - サイレント: 何もしない
     */
    fun decide(settings: AlertSettings, ringerMode: RingerMode): AlertAction {
        val normalized = settings.normalized()
        return when (ringerMode) {
            RingerMode.NORMAL -> AlertAction(
                volume = normalized.volumePercent / VOLUME_PERCENT_MAX.toFloat(),
                vibrate = normalized.vibrate,
            )
            RingerMode.VIBRATE -> AlertAction(volume = 0f, vibrate = normalized.vibrate)
            RingerMode.SILENT -> AlertAction(volume = 0f, vibrate = false)
        }
    }
}
