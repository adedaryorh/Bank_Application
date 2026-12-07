package com.example.fintechapp

import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.auth.FirebaseAuth
import java.util.UUID
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.startsWith
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BankJourneyTest {
    @Test
    fun signupTransferHistoryLogoutAndLogin() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("firebaseAuthEmulator") == "true")
        val auth = FirebaseAuth.getInstance()
        auth.useEmulator("10.0.2.2", 9099)
        auth.signOut()
        val email = "bank-test-${UUID.randomUUID()}@example.com"
        val password = "demo-pass-123"

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.sign_up_button)).perform(click())
            onView(withId(R.id.et_email)).perform(replaceText(email))
            onView(withId(R.id.et_password)).perform(replaceText(password))
            onView(withId(R.id.et_password2)).perform(replaceText(password))
            closeSoftKeyboard()
            onView(withId(R.id.btnRegister)).perform(click())

            waitFor {
                onView(withId(R.id.transfer)).check(matches(allOf(isDisplayed(), isEnabled())))
            }
            onView(withId(R.id.transfer)).perform(click())
            waitFor { onView(withId(R.id.review)).check(matches(isEnabled())) }
            onView(withId(R.id.fromAccount)).perform(click())
            onData(startsWith("Checking")).inRoot(isPlatformPopup()).perform(click())
            onView(withId(R.id.toAccount)).perform(click())
            onData(startsWith("Savings")).inRoot(isPlatformPopup()).perform(click())
            onView(withId(R.id.amount)).perform(replaceText("10.13"))
            closeSoftKeyboard()
            onView(withId(R.id.review)).perform(click())

            scenario.recreate()
            onView(withId(R.id.confirm)).perform(click())
            waitFor { onView(withText(R.string.transfer_completed)).check(matches(isDisplayed())) }
            androidx.test.espresso.Espresso.pressBack()
            onView(withId(R.id.transactionHistoryFragment)).perform(click())
            waitFor { onView(withText("Completed")).check(matches(isDisplayed())) }

            onView(withId(R.id.usersFragment)).perform(click())
            onView(withId(R.id.profileEmail)).check(matches(withText(email)))
            onView(withId(R.id.signOut)).perform(click())
            onView(withId(R.id.login_button)).perform(click())
            onView(withId(R.id.et_email)).perform(replaceText(email))
            onView(withId(R.id.et_password)).perform(replaceText(password))
            closeSoftKeyboard()
            onView(withId(R.id.btn_login)).perform(click())
            waitFor { onView(withId(R.id.transfer)).check(matches(isDisplayed())) }

            onView(withId(R.id.transactionHistoryFragment)).perform(click())
            waitFor { onView(withText("Completed")).check(matches(isDisplayed())) }
        }
        auth.signOut()
    }

    private fun waitFor(assertion: () -> Unit) {
        val deadline = SystemClock.elapsedRealtime() + 15_000
        while (true) {
            try {
                assertion()
                return
            } catch (failure: androidx.test.espresso.NoMatchingViewException) {
                if (SystemClock.elapsedRealtime() >= deadline) throw failure
            } catch (failure: AssertionError) {
                if (SystemClock.elapsedRealtime() >= deadline) throw failure
            }
            SystemClock.sleep(150)
        }
    }
}
