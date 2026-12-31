package com.example.studentregistration.lab6

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CafeNavigationTest {

    @get:Rule
    val rule = createComposeRule()

    private lateinit var navController: TestNavHostController

    @Before
    fun setUp() {
        rule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            CafeApp(navController)
        }
    }

    private inline fun <reified T : Any> isAt(): Boolean =
        navController.currentDestination?.hasRoute<T>() == true

    private inline fun <reified T : Any> stackHas(): Boolean =
        navController.currentBackStack.value.any { it.destination.hasRoute<T>() }

    // R2: each tab saves and restores its own back stack
    @Test
    fun r2_tabRestoresItsBackStack() {
        rule.onNodeWithText("Club Sandwich").performClick()
        rule.runOnIdle { assertTrue(isAt<ItemDetail>()) }

        rule.onNodeWithTag("tab_Cart").performClick()
        rule.runOnIdle { assertTrue(isAt<Cart>()) }

        rule.onNodeWithTag("tab_Menu").performClick()
        rule.runOnIdle {
            assertTrue(isAt<ItemDetail>())      // restored, not the menu list
            assertTrue(!stackHas<MenuList>() || isAt<ItemDetail>())
        }
    }

    // R4: tapping the selected tab returns it to its start screen
    @Test
    fun r4_reselectingTabReturnsToStart() {
        rule.onNodeWithText("Club Sandwich").performClick()
        rule.runOnIdle { assertTrue(isAt<ItemDetail>()) }

        rule.onNodeWithTag("tab_Menu").performClick()
        rule.runOnIdle {
            assertTrue(isAt<MenuList>())
            assertTrue(!stackHas<ItemDetail>())
        }
    }

    // R7: placing an order empties the cart; Done returns to Cart, flow removed
    @Test
    fun r7_placeOrderEmptiesCartAndDoneReturnsToCart() {
        rule.onNodeWithText("Chai").performClick()
        rule.onNodeWithText("Add to cart").performClick()
        rule.onNodeWithTag("tab_Cart").performClick()
        rule.onNodeWithText("Checkout").performClick()
        rule.runOnIdle { assertTrue(isAt<Checkout>()) }

        rule.onNodeWithText("Place order").performClick()
        rule.runOnIdle { assertTrue(isAt<OrderPlaced>()) }

        rule.onNodeWithText("Done").performClick()
        rule.runOnIdle {
            assertTrue(isAt<Cart>())
            assertTrue(!stackHas<Checkout>())
            assertTrue(!stackHas<OrderPlaced>())
        }
        rule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }
}