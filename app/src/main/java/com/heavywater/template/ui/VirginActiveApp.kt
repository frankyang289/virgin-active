package com.virginactive.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.virginactive.AppViewModel
import com.virginactive.core.data.repository.SessionState
import com.virginactive.feature.auth.impl.LoginScreen
import com.virginactive.feature.classes.impl.BookingConfirmationScreen
import com.virginactive.feature.classes.impl.ClassDetailScreen
import com.virginactive.feature.classes.impl.TimetableScreen
import com.virginactive.feature.home.impl.HomeScreen
import com.virginactive.navigation.BookingConfirmationNavKey
import com.virginactive.navigation.ClassDetailNavKey
import com.virginactive.navigation.HOME_NAV_ITEM
import com.virginactive.navigation.HomeNavKey
import com.virginactive.navigation.LoginNavKey
import com.virginactive.navigation.TIMETABLE_NAV_ITEM
import com.virginactive.navigation.TimetableNavKey

@Composable
fun VirginActiveApp(viewModel: AppViewModel = hiltViewModel()) {
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val homeClubId by viewModel.homeClubId.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(LoginNavKey)

    val currentRoot = backStack.firstOrNull()
    val isLoggedIn = sessionState is SessionState.LoggedIn
    val showBottomNav = isLoggedIn && currentRoot !is LoginNavKey

    LaunchedEffect(sessionState) {
        when (sessionState) {
            is SessionState.LoggedIn -> {
                if (backStack.lastOrNull() is LoginNavKey) {
                    backStack.clear()
                    backStack.add(HomeNavKey)
                }
            }
            is SessionState.LoggedOut -> {
                backStack.clear()
                backStack.add(LoginNavKey)
            }
            SessionState.Loading -> Unit
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                AppBottomBar(
                    currentRoot = currentRoot,
                    onHomeClick = {
                        if (currentRoot !is HomeNavKey) {
                            backStack.clear()
                            backStack.add(HomeNavKey)
                        }
                    },
                    onClassesClick = {
                        val clubId = homeClubId ?: return@AppBottomBar
                        if (currentRoot !is TimetableNavKey) {
                            backStack.clear()
                            backStack.add(TimetableNavKey(clubId))
                        }
                    },
                )
            }
        }
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<LoginNavKey> {
                    LoginScreen(modifier = Modifier.fillMaxSize())
                }
                entry<HomeNavKey> {
                    HomeScreen(
                        modifier = Modifier.fillMaxSize(),
                        onOpenClass = { clubId, classId ->
                            backStack.add(ClassDetailNavKey(clubId, classId))
                        },
                        onOpenTimetable = { clubId ->
                            backStack.clear()
                            backStack.add(TimetableNavKey(clubId))
                        },
                    )
                }
                entry<TimetableNavKey> { key ->
                    TimetableScreen(
                        clubId = key.clubId,
                        modifier = Modifier.fillMaxSize(),
                        onClassClick = { clubId, classId ->
                            backStack.add(ClassDetailNavKey(clubId, classId))
                        },
                        onNavigateUp = { backStack.removeLastOrNull() },
                    )
                }
                entry<ClassDetailNavKey> { key ->
                    ClassDetailScreen(
                        clubId = key.clubId,
                        classId = key.classId,
                        modifier = Modifier.fillMaxSize(),
                        onNavigateUp = { backStack.removeLastOrNull() },
                        onBookingConfirmed = { result ->
                            backStack.removeLastOrNull()
                            backStack.add(BookingConfirmationNavKey(result))
                        },
                    )
                }
                entry<BookingConfirmationNavKey> { key ->
                    BookingConfirmationScreen(
                        result = key.result,
                        modifier = Modifier.fillMaxSize(),
                        onDone = { backStack.removeLastOrNull() },
                    )
                }
            }
        )
    }
}

@Composable
private fun AppBottomBar(
    currentRoot: NavKey?,
    onHomeClick: () -> Unit,
    onClassesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        NavigationBarItem(
            selected = currentRoot is HomeNavKey,
            onClick = onHomeClick,
            icon = {
                val item = HOME_NAV_ITEM
                Icon(
                    imageVector = if (currentRoot is HomeNavKey) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelTextId),
                )
            },
            label = { Text(stringResource(HOME_NAV_ITEM.labelTextId)) },
        )
        NavigationBarItem(
            selected = currentRoot is TimetableNavKey,
            onClick = onClassesClick,
            icon = {
                val item = TIMETABLE_NAV_ITEM
                Icon(
                    imageVector = if (currentRoot is TimetableNavKey) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelTextId),
                )
            },
            label = { Text(stringResource(TIMETABLE_NAV_ITEM.labelTextId)) },
        )
    }
}
