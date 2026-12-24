package com.janeullah.hellokotlin

import android.content.Intent
import android.graphics.Bitmap
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.captureToBitmap
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test fun useAppContext() {
        assertEquals("com.janeullah.hellokotlin", context.packageName)
    }

    @Test fun greetAndReturnWithoutLosingTheName() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.edit_text)).perform(replaceText("Test User"))
            closeSoftKeyboard()
            onView(withId(R.id.edit_text)).check(matches(withText("Test User")))
            assertScreenMargin(R.id.edit_text)
            screenshot("main-synthetic-name")
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            val monitor = instrumentation.addMonitor(WelcomeActivity::class.java.name, null, false)
            try {
                onView(withId(R.id.hello_button)).perform(click())
                assertNotNull("The greeting activity must open", instrumentation.waitForMonitorWithTimeout(monitor, 5000))
            } finally { instrumentation.removeMonitor(monitor) }
            onView(withId(R.id.welcome_text)).check(matches(withText("Hello, Test User!")))
            screenshot("welcome-synthetic-name")
            pressBack()
            onView(withId(R.id.edit_text)).check(matches(withText("Test User")))
        }
    }

    @Test fun unicodeNameAndRecreationPreserveTheGreeting() {
        val intent = Intent(context, WelcomeActivity::class.java).putExtra("user", "Zoë 李")
        ActivityScenario.launch<WelcomeActivity>(intent).use { scenario ->
            onView(withId(R.id.welcome_text)).check(matches(withText("Hello, Zoë 李!")))
            scenario.recreate()
            onView(withId(R.id.welcome_text)).check(matches(withText("Hello, Zoë 李!")))
            onView(withId(R.id.welcome_text)).check(matches(isDisplayed()))
            assertScreenMargin(R.id.welcome_text)
            screenshot("welcome-unicode")
        }
    }

    @Test fun missingExtraShowsAnEmptyGreetingInsteadOfCrashing() {
        ActivityScenario.launch<WelcomeActivity>(Intent(context, WelcomeActivity::class.java)).use {
            onView(withId(R.id.welcome_text)).check(matches(withText("Hello, !")))
            screenshot("welcome-empty-name")
        }
    }

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun assertScreenMargin(id: Int) {
        onView(withId(id)).check { view, missing ->
            if (missing != null) throw missing
            val position = IntArray(2)
            view.getLocationOnScreen(position)
            val minimum = (16 * view.resources.displayMetrics.density).toInt()
            assertTrue("Text must keep the screen-edge margin", position[0] >= minimum)
        }
    }

    private fun screenshot(name: String) {
        val directory = File(context.getExternalFilesDir(null), "synthetic-screenshots")
        check(directory.mkdirs() || directory.isDirectory)
        onView(isRoot()).perform(captureToBitmap { bitmap ->
            FileOutputStream(File(directory, "$name.png")).use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            bitmap.recycle()
        })
    }
}
