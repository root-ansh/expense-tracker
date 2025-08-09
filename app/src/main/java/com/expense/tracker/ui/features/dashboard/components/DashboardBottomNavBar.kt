package com.expense.tracker.ui.features.dashboard.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography

@Preview
@Composable
fun DashboardBottomNavBar(
    modifier: Modifier = Modifier,
    tabs: List<DashboardTab> = DashboardTab.entries,
    selectedTab: DashboardTab = DashboardTab.MyExpenses,
    onTabSelected: (DashboardTab) -> Unit = {}
) {
    val colors = MaterialTheme.appColors
    val density = LocalDensity.current
    val tabPositions = remember { mutableStateMapOf<Int, Int>() }
    val tabWidths = remember { mutableStateMapOf<Int, Int>() }
    val selectedIndex = tabs.indexOf(selectedTab)


    val targetOffsetPx = tabPositions[selectedIndex] ?: 0
    val targetWidthPx = tabWidths[selectedIndex] ?: 0

    val targetOffsetDp = with(density) { targetOffsetPx.toDp() }
    val rawWidthDp = with(density) { targetWidthPx.toDp() }
    val targetWidthDp = (rawWidthDp ).coerceAtLeast(0.dp)

    val animatedOffset by animateDpAsState(
        targetValue = targetOffsetDp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f)
    )
    val animatedWidth by animateDpAsState(
        targetValue = targetWidthDp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f)
    )
    val barInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(4.dp,RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(colors.barOutline)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier.Companion
                .offset(x = animatedOffset)
                .width(animatedWidth)
                .fillMaxHeight()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                .background(colors.barSurface)
        )

        Row(
            modifier = Modifier.Companion.fillMaxSize(),
            verticalAlignment = Alignment.Companion.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                Box(
                    modifier = Modifier.Companion
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            onClick = { onTabSelected(tab) },
                            indication = null,
                            interactionSource = barInteraction
                        )
                        .onGloballyPositioned { coords ->
                            tabPositions[index] = coords.positionInParent().x.toInt()
                            tabWidths[index] = coords.size.width
                        },
                    contentAlignment = Alignment.Companion.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.Companion.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (tab == selectedTab) colors.alertSuccess else colors.textDarkV2
                        )
                        Text(
                            text = tab.tabText,
                            style = MaterialTheme.appTypography.labelSmall,
                            color = if (tab == selectedTab) colors.alertSuccess else colors.textDarkV2
                        )
                    }
                }
            }
        }
    }
}