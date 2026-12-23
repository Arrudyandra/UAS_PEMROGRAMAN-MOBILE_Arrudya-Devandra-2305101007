package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object KostCareRoutes {
  const val HOME = "beranda"
  const val STOCK = "stok"
  const val ROUTINE = "rutinitas"
  const val FINANCE = "keuangan"
}

enum class BottomNavTab(
  val route: String,
  @param:StringRes val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  HOME(
    route = KostCareRoutes.HOME,
    labelRes = R.string.nav_home,
    selectedIcon = Icons.Filled.Home,
    unselectedIcon = Icons.Outlined.Home,
    testTag = "nav_tab_home",
  ),
  STOCK(
    route = KostCareRoutes.STOCK,
    labelRes = R.string.nav_stock,
    selectedIcon = Icons.Filled.Inventory2,
    unselectedIcon = Icons.Outlined.Inventory2,
    testTag = "nav_tab_stock",
  ),
  ROUTINE(
    route = KostCareRoutes.ROUTINE,
    labelRes = R.string.nav_routine,
    selectedIcon = Icons.Filled.CheckCircle,
    unselectedIcon = Icons.Outlined.CheckCircle,
    testTag = "nav_tab_routine",
  ),
  FINANCE(
    route = KostCareRoutes.FINANCE,
    labelRes = R.string.nav_finance,
    selectedIcon = Icons.Filled.AccountBalanceWallet,
    unselectedIcon = Icons.Outlined.AccountBalanceWallet,
    testTag = "nav_tab_finance",
  ),
}
