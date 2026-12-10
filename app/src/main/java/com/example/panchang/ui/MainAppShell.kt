package com.example.panchang.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.panchang.ui.screens.*
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.SaffronPrimary

enum class MainTab(
  val titleGujarati: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String
) {
  HOME("હોમ", Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
  CALENDAR("કેલેન્ડર", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "tab_calendar"),
  PANCHANG("પંચાંગ", Icons.Filled.WbSunny, Icons.Outlined.WbSunny, "tab_panchang"),
  CHOGHADIYA("ચોઘડિયાં", Icons.Filled.AccessTime, Icons.Outlined.AccessTime, "tab_choghadiya"),
  MORE("વધુ", Icons.Filled.GridView, Icons.Outlined.GridView, "tab_more")
}

@Composable
fun MainAppShell(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState
) {
  var currentTab by remember { mutableStateOf(MainTab.HOME) }
  var subScreenRoute by remember { mutableStateOf<String?>(null) }

  // Handle back press if inside a subscreen
  if (subScreenRoute != null) {
    BackHandler {
      subScreenRoute = null
    }
  }

  Scaffold(
    bottomBar = {
      if (subScreenRoute == null) {
        NavigationBar(
          containerColor = MaterialTheme.colorScheme.surface,
          tonalElevation = 6.dp,
          windowInsets = WindowInsets.navigationBars
        ) {
          MainTab.values().forEach { tab ->
            val isSelected = currentTab == tab
            NavigationBarItem(
              selected = isSelected,
              onClick = { currentTab = tab },
              icon = {
                Icon(
                  imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.titleGujarati
                )
              },
              label = {
                Text(text = tab.titleGujarati)
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SaffronPrimary,
                selectedTextColor = SaffronPrimary,
                indicatorColor = SaffronPrimary.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag(tab.testTag)
            )
          }
        }
      }
    }
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(if (subScreenRoute == null) paddingValues else PaddingValues(0.dp))
    ) {
      if (subScreenRoute != null) {
        when (subScreenRoute) {
          "festivals" -> FestivalsScreen(
            viewModel = viewModel,
            uiState = uiState,
            onBack = { subScreenRoute = null }
          )
          "muhurat" -> MuhuratScreen(
            viewModel = viewModel,
            uiState = uiState,
            onBack = { subScreenRoute = null }
          )
          "horoscope" -> HoroscopeScreen(
            viewModel = viewModel,
            uiState = uiState,
            onBack = { subScreenRoute = null }
          )
          "kundali" -> KundaliScreen(
            viewModel = viewModel,
            uiState = uiState,
            onBack = { subScreenRoute = null }
          )
          "devotional" -> DevotionalScreen(
            viewModel = viewModel,
            uiState = uiState,
            onBack = { subScreenRoute = null }
          )
          "poster" -> PosterMakerScreen(
            viewModel = viewModel,
            uiState = uiState,
            onBack = { subScreenRoute = null }
          )
          "ai_assistant" -> AIAssistantScreen(
            viewModel = viewModel,
            uiState = uiState,
            onBack = { subScreenRoute = null }
          )
          "settings" -> SettingsScreen(
            viewModel = viewModel,
            uiState = uiState,
            onBack = { subScreenRoute = null }
          )
        }
      } else {
        when (currentTab) {
          MainTab.HOME -> HomeScreen(
            viewModel = viewModel,
            uiState = uiState,
            onNavigateToCalendar = { currentTab = MainTab.CALENDAR },
            onNavigateToPanchang = { currentTab = MainTab.PANCHANG },
            onNavigateToChoghadiya = { currentTab = MainTab.CHOGHADIYA },
            onNavigateToFestivals = { subScreenRoute = "festivals" },
            onNavigateToMuhurat = { subScreenRoute = "muhurat" },
            onNavigateToHoroscope = { subScreenRoute = "horoscope" },
            onNavigateToKundali = { subScreenRoute = "kundali" },
            onNavigateToDevotional = { subScreenRoute = "devotional" },
            onNavigateToPoster = { subScreenRoute = "poster" },
            onNavigateToAI = { subScreenRoute = "ai_assistant" }
          )
          MainTab.CALENDAR -> CalendarScreen(
            viewModel = viewModel,
            uiState = uiState,
            onNavigateToPanchang = { currentTab = MainTab.PANCHANG }
          )
          MainTab.PANCHANG -> DailyPanchangScreen(
            viewModel = viewModel,
            uiState = uiState
          )
          MainTab.CHOGHADIYA -> ChoghadiyaScreen(
            viewModel = viewModel,
            uiState = uiState
          )
          MainTab.MORE -> MoreTabScreen(
            viewModel = viewModel,
            uiState = uiState,
            onNavigateTo = { route -> subScreenRoute = route }
          )
        }
      }
    }
  }
}
