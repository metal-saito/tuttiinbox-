package com.cellomsai.tuttiinbox.core.alert

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AlertDeciderTest {

    @Test
    fun `通常モードでは設定した音量で鳴らしバイブも行う`() {
        val action = AlertDecider.decide(AlertSettings(volumePercent = 70, vibrate = true), RingerMode.NORMAL)
        assertEquals(0.7f, action.volume, 0.0001f)
        assertTrue(action.playSound)
        assertTrue(action.vibrate)
    }

    @Test
    fun `通常モードでバイブをオフにすると音だけ`() {
        val action = AlertDecider.decide(AlertSettings(volumePercent = 100, vibrate = false), RingerMode.NORMAL)
        assertEquals(1f, action.volume, 0.0001f)
        assertFalse(action.vibrate)
    }

    @Test
    fun `音量0なら通常モードでも音を鳴らさない`() {
        val action = AlertDecider.decide(AlertSettings(volumePercent = 0, vibrate = true), RingerMode.NORMAL)
        assertFalse(action.playSound)
        assertTrue(action.vibrate)
    }

    @Test
    fun `マナーモードでは音を鳴らさずバイブのみ`() {
        val action = AlertDecider.decide(AlertSettings(volumePercent = 100, vibrate = true), RingerMode.VIBRATE)
        assertFalse(action.playSound)
        assertTrue(action.vibrate)
    }

    @Test
    fun `マナーモードでバイブをオフにしていると何もしない`() {
        val action = AlertDecider.decide(AlertSettings(volumePercent = 100, vibrate = false), RingerMode.VIBRATE)
        assertTrue(action.isSilent)
    }

    @Test
    fun `サイレントでは設定に関わらず何もしない`() {
        val action = AlertDecider.decide(AlertSettings(volumePercent = 100, vibrate = true), RingerMode.SILENT)
        assertTrue(action.isSilent)
    }

    @Test
    fun `範囲外の音量は丸める`() {
        assertEquals(1f, AlertDecider.decide(AlertSettings(volumePercent = 250), RingerMode.NORMAL).volume, 0.0001f)
        assertEquals(0f, AlertDecider.decide(AlertSettings(volumePercent = -5), RingerMode.NORMAL).volume, 0.0001f)
    }
}

class AlertSettingsStoreTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun store(name: String = "alert_settings.json") = AlertSettingsStore(File(folder.root, name))

    @Test
    fun `ファイルが無ければ初期値`() {
        assertEquals(AlertSettings(), store().load())
        assertEquals(VOLUME_PERCENT_DEFAULT, store().load().volumePercent)
    }

    @Test
    fun `保存した設定を読み戻せる`() {
        val store = store()
        assertTrue(store.save(AlertSettings(volumePercent = 30, vibrate = false)))
        assertEquals(AlertSettings(volumePercent = 30, vibrate = false), store.load())
    }

    @Test
    fun `上書き保存できる`() {
        val store = store()
        store.save(AlertSettings(volumePercent = 30, vibrate = false))
        store.save(AlertSettings(volumePercent = 90, vibrate = true))
        assertEquals(AlertSettings(volumePercent = 90, vibrate = true), store.load())
        assertFalse(File(folder.root, "alert_settings.json.tmp").exists())
    }

    @Test
    fun `壊れたファイルは初期値として読む`() {
        File(folder.root, "alert_settings.json").writeText("{ not json")
        assertEquals(AlertSettings(), store().load())
    }

    @Test
    fun `範囲外の値は丸めて読む`() {
        File(folder.root, "alert_settings.json").writeText("""{"volumePercent":999,"vibrate":false}""")
        assertEquals(AlertSettings(volumePercent = 100, vibrate = false), store().load())
    }

    @Test
    fun `未知の項目があっても読める`() {
        File(folder.root, "alert_settings.json").writeText("""{"volumePercent":40,"vibrate":true,"future":1}""")
        assertEquals(AlertSettings(volumePercent = 40, vibrate = true), store().load())
    }

    @Test
    fun `保存先フォルダーが無ければ作る`() {
        val store = AlertSettingsStore(File(folder.root, "nested/dir/alert_settings.json"))
        assertTrue(store.save(AlertSettings(volumePercent = 50)))
        assertEquals(50, store.load().volumePercent)
    }
}
