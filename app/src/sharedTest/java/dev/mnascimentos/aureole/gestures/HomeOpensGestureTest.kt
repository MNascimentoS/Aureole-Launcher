package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.mnascimentos.aureole.MainActivity
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.feature.home.components.HOME_TOP_GRAB_ZONE_TAG
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/** The base of the gesture tests: the home opens with the fixed scenario, on the computer and on a phone. */
@RunWith(AndroidJUnit4::class)
class HomeOpensGestureTest {

    private val scenario = GestureScenarioRule()
    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(scenario).around(compose)

    @Test
    fun theHomeOpensWithTheFixedAppsTheGroupAndTheFolder() {
        compose.awaitText(GestureScenario.APP_ALPHA).assertIsDisplayed()
        compose.awaitText(GestureScenario.APP_BRAVO).assertIsDisplayed()
        compose.awaitTag(HOME_TOP_GRAB_ZONE_TAG)
        val home = compose.activity.viewModel
        compose.waitFor { home.groupsState.value.containers[GestureScenario.GROUP_ID]?.folders?.isNotEmpty() == true }

        val group = home.groupsState.value.containers.getValue(GestureScenario.GROUP_ID)
        assertEquals(listOf(GestureScenario.FOLDER_NAME), group.folders.map { it.name })
        assertEquals(listOf(GestureScenario.packageOf(GestureScenario.APP_ALPHA)), group.appPackageNames)
        assertEquals(GestureScenario.apps.map { it.label }, home.uiState.value.apps.map { it.label })
    }

    @Test
    fun eachTestStartsFromTheSameCleanHome() {
        compose.awaitText(GestureScenario.APP_ALPHA)

        assertEquals(GestureScenario.gridItems, GridRepository(scenario.context).getGridItems())
    }
}
