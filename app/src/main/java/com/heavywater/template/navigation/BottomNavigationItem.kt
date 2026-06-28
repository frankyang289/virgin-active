package com.virginactive.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.virginactive.R
import com.virginactive.core.designsystem.icon.AppIcons

data class BottomNavigationItem(
    @StringRes val labelTextId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

val HOME_NAV_ITEM = BottomNavigationItem(
    labelTextId = R.string.nav_label_home,
    selectedIcon = AppIcons.home,
    unselectedIcon = AppIcons.homeOutlined,
)

val TIMETABLE_NAV_ITEM = BottomNavigationItem(
    labelTextId = R.string.nav_label_classes,
    selectedIcon = AppIcons.timetable,
    unselectedIcon = AppIcons.timetableOutlined,
)
