package ua.kpi.tv33.gas

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

class GasAppUiTest {
    private val permission: GrantPermissionRule =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)
        else GrantPermissionRule.grant()
    private val compose = createAndroidComposeRule<MainActivity>()

    // дозвіл на сповіщення має бути виданий до запуску активності
    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(permission).around(compose)

    @Test
    fun startScreenShowsTitleAndTabs() {
        compose.onNodeWithText("Моніторинг ТЕС на газі").assertIsDisplayed()
        compose.onNodeWithText("Монітор").assertIsDisplayed()
        compose.onNodeWithText("Ресурси").assertIsDisplayed()
    }

    @Test
    fun dataTabHasExportButtons() {
        compose.onNodeWithText("Дані").performClick()
        compose.onNodeWithText("Експорт CSV").assertIsDisplayed()
        compose.onNodeWithText("Експорт JSON").assertIsDisplayed()
    }

    @Test
    fun filesTabHasPhotoButton() {
        compose.onNodeWithText("Файли").performClick()
        compose.onNodeWithText("Зробити фото").assertIsDisplayed()
        compose.onNodeWithText("Додати документ").assertIsDisplayed()
    }

    @Test
    fun reportTabHasPdfButton() {
        compose.onNodeWithText("PDF").performClick()
        compose.onNodeWithText("Сформувати PDF").assertIsDisplayed()
    }

    @Test
    fun manualPowerSaveShowsBanner() {
        compose.onNodeWithText("Ресурси").performClick()
        compose.onNodeWithText("Економний режим").performClick()
        compose.onNodeWithText("Економний режим увімкнено", substring = true).assertIsDisplayed()
    }
}
