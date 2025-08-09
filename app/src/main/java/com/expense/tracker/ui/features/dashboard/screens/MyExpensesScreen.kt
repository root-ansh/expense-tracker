package com.expense.tracker.ui.features.dashboard.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.expense.tracker.R
import com.expense.tracker.commons.capitaliseEachWord
import com.expense.tracker.data.usecase.ExpensesModel
import com.expense.tracker.ui.core.AppColors
import com.expense.tracker.ui.core.ExpenseTrackerSharedViewmodel
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography
import com.expense.tracker.ui.features.dashboard.components.ExpenseCard
import com.expense.tracker.ui.features.dashboard.intents.DashboardUIIntent
import com.expense.tracker.ui.features.dashboard.states.DashboardState
import kotlin.collections.orEmpty

@Composable
fun MyExpensesScreen(
    state: DashboardState = DashboardState(), clicks: (DashboardUIIntent) -> Unit = {}
) {
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Your Daily Expenses",
                style = typography.titleLarge,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val text = buildAnnotatedString {
                    append("Showing Results for ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.ExtraBold, textDecoration = TextDecoration.Underline)){
                        append(state.historyScreenSelectedDate)
                    }
                }
                Text(
                    text = text,
                    style = typography.bodySmall
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Filled.DateRange,
                    contentDescription = null,
                    tint = colors.stateActive,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { clicks.invoke(DashboardUIIntent.ShowDateChooser()) }
                )
                Text(
                    "Change",
                    style = typography.bodySmallB,
                    color = colors.stateActive,
                    modifier = Modifier.clickable { clicks.invoke(DashboardUIIntent.ShowDateChooser()) }

                )

            }
        }
        itemsIndexed(
            items = state.allExpenses?.data.orEmpty(),
            key = {idx,item -> item.id},
        ) {idx,item ->
            ExpenseCard(item)
        }
        item { Spacer(Modifier.size(120.dp)) }
    }
}

@Preview
@Composable
fun ExpenseCard(expense: ExpensesModel.ExpenseItemModel = ExpensesModel.ExpenseItemModel(billImageUrl = "https://www.google.com", timestamp = "2025-07-29T04:39:21Z")) {
    var menuExpanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    val themeColors = MaterialTheme.colorScheme

    Column(Modifier.fillMaxWidth()) {
        if(expense.billImageUrl.isNotBlank()) {
            val shape =RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            Row(
                modifier = Modifier.align(Alignment.End)
                    .padding(end = 8.dp)
                    .background(color = colors.stateActive, shape = shape)
                    .padding(vertical = 2.dp, horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = colors.white,
                    modifier = Modifier.padding(end = 4.dp).size(12.dp)
                )
                Text(
                    "Bill Available",
                    style = typography.labelSmall,
                    color = colors.white
                )
            }
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = colors.barOutline,
                    shape = RoundedCornerShape(8.dp)
                ),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = colors.white),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            val alignment = if(expense.notes.orEmpty().isNotBlank()|| expense.category.isNotEmpty()) Alignment.Top else Alignment.CenterVertically
            Row(
                verticalAlignment = alignment,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
            {
                PaymentMethodIcon(paymentMethod = expense.paymentMethod)
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "${expense.currencyIcon()} ${expense.amount}",
                        style = typography.titleSmall
                    )

                    val subtitle = listOf(
                    expense.getDate().ifBlank { null },
                    expense.getTime().ifBlank { null },
                    expense.paymentMethodUi().ifBlank { null }
                    ).filter { it.orEmpty().isNotBlank() }.joinToString(" • ")

                    Text(
                        text = subtitle.capitaliseEachWord(),
                        style = typography.bodySmall,
                        color = colors.textDarkV1
                    )
                    expense.notes?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = it.capitaliseEachWord(),
                            style = typography.bodySmall,
                            color = colors.textDarkV1,
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .fillMaxWidth()
                                .background(colors.surfaceMain, RoundedCornerShape(25))
                                .padding(8.dp)
                        )
                    }
                    HorizontalDivider(color = colors.surfaceMain, thickness = 1.dp)
                    Spacer(Modifier.size(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    {
                        expense.category.forEach { cat ->
                            CategoryPill(cat)
                        }
                    }
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "More",
                        )
                    }
                    DropdownMenu(
                        containerColor = colors.surfaceMain,
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    )
                    {
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = colors.black,
                                    modifier = Modifier.size(18.dp)

                                )
                            },
                            text = { Text("Delete Expense", style = typography.ctaRegular) },
                            onClick = { menuExpanded = false /* Handle */}
                        )
                        if(expense.billImageUrl.isNotBlank()){
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = colors.black,
                                        modifier = Modifier.size(18.dp)

                                    )
                                },
                                text = { Text("PreView Bill", style = typography.ctaRegular) },
                                onClick = { menuExpanded = false /* Handle */}
                            )
                        }
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = null,
                                    tint = colors.black,
                                    modifier = Modifier.size(18.dp)

                                )
                            },
                            text = { Text("Share as Message", style = typography.ctaRegular) },
                            onClick = { menuExpanded = false /* Handle */}
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Send,
                                    contentDescription = null,
                                    tint = colors.black,
                                    modifier = Modifier.size(18.dp)

                                )
                            },
                            text = { Text("Export as PDF", style = typography.ctaRegular) },
                            onClick = { menuExpanded = false /* Handle */}
                        )
                    }

                }
            }
        }
    }


}

@Preview
@Composable
fun CategoryPill(category: String = "general") {
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    Box(
        modifier = Modifier
            .background(colors.barSurface, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = category.capitaliseEachWord(),
            style = typography.labelSmall,
            color = colors.black
        )
    }
}

@Preview
@Composable
fun PaymentMethodIcon(paymentMethod: String= "cash") {
    val colors = MaterialTheme.appColors

    val iconRes = when (paymentMethod.lowercase()) {
        "debit_card" -> R.drawable.ic_card
        "credit_card" -> R.drawable.ic_card
        "upi" -> R.drawable.ic_upi
        "cash" -> R.drawable.ic_cash
        else -> R.drawable.ic_heart_smil
    }

    val bg = when(paymentMethod.lowercase()){
        "debit_card" -> colors.pastelV1Surface
        "credit_card" -> colors.pastelV2Surface
        "upi" -> colors.pastelV3Surface
        "cash" -> colors.pastelV4Surface
        else -> colors.pastelV5Surface
    }

    val tint = when(paymentMethod.lowercase()){
        "debit_card" -> colors.iconBlue
        "credit_card" -> colors.alertError
        "upi" -> colors.orange
        "cash" -> colors.pink
        else -> colors.purple
    }

    Image(
        painter = painterResource(id = iconRes),
        contentDescription = paymentMethod,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(colors.barOutline, CircleShape)
            .padding(8.dp),
        colorFilter = ColorFilter.tint(colors.textDarkV1)
    )
}
