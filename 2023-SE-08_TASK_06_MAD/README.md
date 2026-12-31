# StudentRegistration

Android Jetpack Compose lab project. Each lab lives in its own file or package, and earlier lab screens are left unchanged.

## Lab 6: Cafe Order (Bottom Tab Navigation)

A three-tab cafe ordering app built with type-safe Navigation Compose. Each tab (Menu, Cart, Account) owns a nested graph and keeps its own back stack. The cart is shared above the navigation host and drives a badge on the Cart tab. The checkout flow hides the bottom bar, and instrumented tests check the navigation.

- Code: `app/src/main/java/com/example/studentregistration/lab6/`
- Tests: `app/src/androidTest/java/com/example/studentregistration/lab6/CafeNavigationTest.kt`
- `MainActivity` shows `CafeApp()`. The earlier lab screens are still in the project.

### Files (package `lab6`)

| File | Purpose |
|------|---------|
| `Routes.kt` | Serializable routes: three graph routes, `MenuList`, `ItemDetail(id)`, `Cart`, `Checkout`, `OrderPlaced(orderNumber)`, `Account`, `Settings` |
| `MenuData.kt` | `MenuItem`, the five menu items, `CartLine`, `findMenuItem()` |
| `CartState.kt` | The shared cart (item id to quantity), totals, and a saver so it survives rotation |
| `CafeScreens.kt` | The seven stateless screens |
| `CafeApp.kt` | `Scaffold`, bottom bar with badge, the `NavHost` with three nested graphs |

### How each rule is met

| Rule | Implementation |
|------|----------------|
| R1 | A tab click calls `navigate(tab.graph)`, which is the graph route, not the first screen of the graph |
| R2 | `popUpTo(start) { saveState = true }` together with `restoreState = true` and `launchSingleTop = true` |
| R3 | A tab is selected when any parent of the current destination is that tab's graph (`hierarchy` with `hasRoute`), so detail screens keep the tab highlighted |
| R4 | Tapping the selected tab calls `popBackStack(tab.startRoute, inclusive = false)` |
| R5 | `CartState` is created in `CafeApp`, above the `NavHost`. The Cart tab shows a `Badge` with the total quantity and no badge when the cart is empty |
| R6 | The bottom bar is not drawn when the current destination is `Checkout` or `OrderPlaced` |
| R7 | Place order clears the cart. Done calls `popBackStack(Cart, inclusive = false)`, which removes Checkout and Order Placed |
| R8 | Three tests use `TestNavHostController` and assert on the current destination and the back stack |

### Menu items

| Id | Item | Category | Price (Rs) |
|----|------|----------|------------|
| 1 | Chicken Biryani | Meals | 350 |
| 2 | Club Sandwich | Snacks | 280 |
| 3 | Chai | Drinks | 60 |
| 4 | Fries | Snacks | 150 |
| 5 | Mint Lemonade | Drinks | 120 |

### Screenshots

| Menu tab | Cart tab | Account tab |
|---|---|---|
| ![Menu tab](screenshots/lab6/menu.png) | ![Cart tab](screenshots/lab6/cart.png) | ![Account tab](screenshots/lab6/account.png) |

| Badge on the Cart tab | Order Placed | Cart after Done |
|---|---|---|
| ![Badge](screenshots/lab6/badge.png) | ![Order Placed](screenshots/lab6/order_placed.png) | ![Cart after Done](screenshots/lab6/cart_after_done.png) |

| Item Detail (Menu stays highlighted) | Empty cart (no badge) | Checkout (bar hidden) |
|---|---|---|
| ![Item Detail](screenshots/lab6/item_detail.png) | ![Empty cart](screenshots/lab6/empty_cart.png) | ![Checkout](screenshots/lab6/checkout.png) |

Badge still shown on the Account tab, which shows the cart is shared:

![Account with badge](screenshots/lab6/account_badge.png)

Landscape, where the cart and badge survive rotation:

![Landscape cart](screenshots/lab6/landscape_cart.png)

### Tests

Run `CafeNavigationTest` from Android Studio (right-click the file, then Run) with an emulator or device connected.

| Test | Rule | What it asserts |
|------|------|-----------------|
| `r2_tabRestoresItsBackStack` | R2 | Open Club Sandwich, go to Cart, return to Menu: the current destination is `ItemDetail`, not `MenuList` |
| `r4_reselectingTabReturnsToStart` | R4 | Open Club Sandwich, tap Menu again: the current destination is `MenuList` and no `ItemDetail` is left on the back stack |
| `r7_placeOrderEmptiesCartAndDoneReturnsToCart` | R7 | Add Chai, Checkout, Place order, Done: the destination is `Cart`, `Checkout` and `OrderPlaced` are not on the back stack, and "Your cart is empty" is shown |

![Passing tests](screenshots/lab6/tests.png)

### Dry-run Exercise 1: Trace the tabs

| # | Action | Predicted screen | Predicted selected tab | Actual screen | Actual selected tab |
|---|--------|------------------|------------------------|---------------|---------------------|
| 1 | Start | Menu list | Menu | Menu list | Menu |
| 2 | Open Club Sandwich | Item Detail (Club Sandwich) | Menu | Item Detail (Club Sandwich) | Menu |
| 3 | Cart tab | Cart | Cart | Cart | Cart |
| 4 | Menu tab | Item Detail (Club Sandwich), restored | Menu | Item Detail (Club Sandwich), restored | Menu |
| 5 | Account tab | Account | Account | Account | Account |
| 6 | Settings | Settings | Account | Settings | Account |
| 7 | Menu tab | Item Detail (Club Sandwich), restored | Menu | Item Detail (Club Sandwich), restored | Menu |
| 8 | Menu tab again | Menu list (start screen) | Menu | Menu list (start screen) | Menu |
| 9 | Back | The app closes (home screen) | none | The app closes (home screen) | none |

Reasoning: each tab saves its own stack when the user leaves it and restores it when the user returns (R2), so the Menu tab comes back on Club Sandwich. Tapping the already selected tab returns it to its start screen (R4). The Menu list is the start of the app, so Back there leaves the app.

### Dry-run Exercise 2: Cart and checkout

Steps: add Chai twice and Fries once, open Cart, Checkout, Place order, Done.

| Step | Predicted (badge, total, bar visible) | Actual (badge, total, bar visible) |
|------|---------------------------------------|-------------------------------------|
| After adding Chai x2 and Fries x1 | Badge 3, total Rs 270 (2 x 60 + 150), bar visible | Badge 3, total Rs 270, bar visible |
| Cart | Chai x 2 = Rs 120, Fries x 1 = Rs 150, total Rs 270, bar visible | Chai x 2 = Rs 120, Fries x 1 = Rs 150, total Rs 270, bar visible |
| Checkout | Order total Rs 270, bar hidden (R6) | Order total Rs 270, bar hidden |
| Order Placed | Order number #1001, bar hidden (R6) | Order number #1001, bar hidden |
| After Done | Cart empty, no badge, bar visible (R7) | Cart empty, no badge, bar visible |

Cart tab back stack after Done: predicted `[Cart]` and actual `[Cart]`. Checkout and Order Placed are removed.


