package com.onlysex.app

import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class ApplicationUiTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)
    private val context = instrumentation.targetContext
    private val tags = listOf("hub_onlysex", "hub_desires", "hub_signals")
    private var activity: MainActivity? = null

    @Before fun launch() {
        device.setOrientationNatural()
        val intent = android.content.Intent(context, MainActivity::class.java)
            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
        activity = instrumentation.startActivitySync(intent) as MainActivity
        assertTrue(device.wait(Until.hasObject(By.res(tags.first())), 10000))
    }

    @After fun cleanup() {
        try { activity?.let { a -> instrumentation.runOnMainSync { a.finish() } } }
        finally { device.unfreezeRotation() }
    }

    private fun openAndReturn(tag: String) {
        val card = device.wait(Until.findObject(By.res(tag)), 5000)
        assertNotNull("Missing module: $tag", card)
        card!!.click()
        assertTrue("Module did not open: $tag", device.wait(Until.gone(By.res(tag)), 5000))
        device.pressBack()
        assertTrue("Back did not return to hub: $tag", device.wait(Until.hasObject(By.res(tags.first())), 5000))
    }

    @Test fun modulesOpenAndReturnInLandscape() {
        device.setOrientationLeft()
        assertTrue(device.wait(Until.hasObject(By.res(tags.first())), 5000))
        tags.forEach { openAndReturn(it) }
    }

    @Test fun firstTwoModulesOpenAndReturnInPortrait() {
        tags.take(2).forEach { openAndReturn(it) }
    }

    @Test fun installedManifestHasNoInternetOrBackup() {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        assertFalse(info.requestedPermissions.orEmpty().contains(android.Manifest.permission.INTERNET))
        assertEquals(0, info.applicationInfo!!.flags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP)
    }
}
