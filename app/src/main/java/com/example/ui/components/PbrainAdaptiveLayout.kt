package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Screen

enum class PbrainWindowWidthClass {
  COMPACT,
  MEDIUM,
  EXPANDED
}

fun classifyWindowWidth(maxWidth: Dp): PbrainWindowWidthClass = when {
  maxWidth >= 840.dp -> PbrainWindowWidthClass.EXPANDED
  maxWidth >= 600.dp -> PbrainWindowWidthClass.MEDIUM
  else -> PbrainWindowWidthClass.COMPACT
}

/**
 * Adaptive workspace container that preserves [PbrainBottomBar] on phone/medium portrait
 * widths (< 840.dp) and upgrades to a left [NavigationRail] on wide tablets, 1366x768 laptops,
 * and 1920x1080 Full HD displays while keeping identical destination semantics and testTags.
 */
@Composable
fun PbrainAdaptiveWorkspace(
  currentScreen: Screen,
  onNavigate: (Screen) -> Unit,
  modifier: Modifier = Modifier,
  railContainerColor: Color = MaterialTheme.colorScheme.surface,
  railContentColor: Color = MaterialTheme.colorScheme.onSurface,
  railDividerColor: Color = MaterialTheme.colorScheme.outlineVariant,
  content: @Composable (widthClass: PbrainWindowWidthClass, useSideRail: Boolean, bottomBar: @Composable () -> Unit) -> Unit
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val availableWidth = maxWidth
    val widthClass = classifyWindowWidth(availableWidth)
    val useSideRail = widthClass == PbrainWindowWidthClass.EXPANDED

    if (useSideRail) {
      Row(modifier = Modifier.fillMaxSize()) {
        PbrainNavigationRail(
          currentScreen = currentScreen,
          onNavigate = onNavigate,
          containerColor = railContainerColor,
          contentColor = railContentColor,
          logoSize = if (availableWidth >= 1200.dp) 46.dp else 42.dp
        )
        VerticalDivider(
          color = railDividerColor,
          thickness = 1.dp,
          modifier = Modifier.fillMaxHeight()
        )
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          content(widthClass, true) {}
        }
      }
    } else {
      content(widthClass, false) {
        PbrainBottomBar(
          currentScreen = currentScreen,
          onNavigate = onNavigate
        )
      }
    }
  }
}

@Composable
fun PbrainNavigationRail(
  currentScreen: Screen,
  onNavigate: (Screen) -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  contentColor: Color = MaterialTheme.colorScheme.onSurface,
  logoSize: Dp = 44.dp
) {
  val activeColor = MaterialTheme.colorScheme.primary
  val inactiveColor = contentColor.copy(alpha = 0.68f)
  val isLearnSelected = currentScreen is Screen.Learn ||
    currentScreen is Screen.TopicDetail ||
    currentScreen is Screen.CCourse ||
    currentScreen is Screen.CppCourse ||
    currentScreen is Screen.PythonCourse ||
    currentScreen is Screen.JavaCourse ||
    currentScreen is Screen.HtmlCssCourse ||
    currentScreen is Screen.RCourse ||
    currentScreen is Screen.DataScienceCourse ||
    currentScreen is Screen.CyberSecurityCourse ||
    currentScreen is Screen.DsaCourse
  val isPracticeSelected = currentScreen is Screen.CodingPractice ||
    currentScreen is Screen.Quiz ||
    currentScreen is Screen.QuizZone

  NavigationRail(
    modifier = modifier
      .fillMaxHeight()
      .background(containerColor)
      .statusBarsPadding()
      .windowInsetsPadding(WindowInsets.navigationBars)
      .testTag("pbrain_navigation_rail"),
    containerColor = containerColor,
    contentColor = contentColor,
    header = {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
      ) {
        PbrainLogoMark(
          size = logoSize,
          modifier = Modifier.testTag("nav_rail_logo")
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Pbrain",
          fontSize = 11.sp,
          fontWeight = FontWeight.ExtraBold,
          color = contentColor
        )
      }
    }
  ) {
    val itemColors = NavigationRailItemDefaults.colors(
      selectedIconColor = activeColor,
      selectedTextColor = activeColor,
      indicatorColor = activeColor.copy(alpha = 0.14f),
      unselectedIconColor = inactiveColor,
      unselectedTextColor = inactiveColor
    )

    NavigationRailItem(
      selected = currentScreen is Screen.Home,
      onClick = { onNavigate(Screen.Home) },
      icon = {
        Icon(
          imageVector = if (currentScreen is Screen.Home) Icons.Filled.Home else Icons.Outlined.Home,
          contentDescription = "Home"
        )
      },
      label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
      colors = itemColors,
      modifier = Modifier
        .defaultMinSize(minWidth = 56.dp, minHeight = 52.dp)
        .testTag("nav_home")
    )
    NavigationRailItem(
      selected = isLearnSelected,
      onClick = { onNavigate(Screen.Learn) },
      icon = {
        Icon(
          imageVector = if (isLearnSelected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook,
          contentDescription = "Learn"
        )
      },
      label = { Text("Learn", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
      colors = itemColors,
      modifier = Modifier
        .defaultMinSize(minWidth = 56.dp, minHeight = 52.dp)
        .testTag("nav_learn")
    )
    NavigationRailItem(
      selected = isPracticeSelected,
      onClick = { onNavigate(Screen.CodingPractice()) },
      icon = {
        Icon(
          imageVector = if (isPracticeSelected) Icons.Filled.Code else Icons.Outlined.Code,
          contentDescription = "Practice"
        )
      },
      label = { Text("Practice", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
      colors = itemColors,
      modifier = Modifier
        .defaultMinSize(minWidth = 56.dp, minHeight = 52.dp)
        .testTag("nav_practice")
    )
    NavigationRailItem(
      selected = currentScreen is Screen.Progress,
      onClick = { onNavigate(Screen.Progress) },
      icon = {
        Icon(
          imageVector = if (currentScreen is Screen.Progress) Icons.Filled.BarChart else Icons.Outlined.BarChart,
          contentDescription = "Progress"
        )
      },
      label = { Text("Progress", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
      colors = itemColors,
      modifier = Modifier
        .defaultMinSize(minWidth = 56.dp, minHeight = 52.dp)
        .testTag("nav_progress")
    )
    NavigationRailItem(
      selected = currentScreen is Screen.Profile,
      onClick = { onNavigate(Screen.Profile) },
      icon = {
        Icon(
          imageVector = if (currentScreen is Screen.Profile) Icons.Filled.Person else Icons.Outlined.Person,
          contentDescription = "Profile"
        )
      },
      label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
      colors = itemColors,
      modifier = Modifier
        .defaultMinSize(minWidth = 56.dp, minHeight = 52.dp)
        .testTag("nav_profile")
    )
  }
}

/**
 * Centers child content up to [maxWidth] inside wide laptop/Full HD viewports without
 * shrinking compact screens.
 */
@Composable
fun PbrainCenteredContainer(
  modifier: Modifier = Modifier,
  maxWidth: Dp = 1160.dp,
  content: @Composable () -> Unit
) {
  Box(
    modifier = modifier.fillMaxWidth(),
    contentAlignment = Alignment.TopCenter
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = maxWidth)
    ) {
      content()
    }
  }
}
