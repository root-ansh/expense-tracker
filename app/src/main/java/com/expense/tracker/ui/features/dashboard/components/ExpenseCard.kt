package com.expense.tracker.ui.features.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.expense.tracker.commons.capitaliseEachWord
import com.expense.tracker.data.usecase.ExpensesModel
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography
import com.expense.tracker.ui.features.dashboard.screens.CategoryPill
import com.expense.tracker.ui.features.dashboard.screens.PaymentMethodIcon

@Preview
@Composable
fun ExpenseCard(expense: ExpensesModel.ExpenseItemModel = ExpensesModel.ExpenseItemModel(billImageUrl = "https://www.google.com", timestamp = "2025-07-29T04:39:21Z")) {
    var menuExpanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    val themeColors = MaterialTheme.colorScheme

    Column(Modifier.Companion.fillMaxWidth()) {
        if (expense.billImageUrl.isNotBlank()) {
            val shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            Row(
                modifier = Modifier.Companion.align(Alignment.Companion.End)
                    .padding(end = 8.dp)
                    .background(color = colors.stateActive, shape = shape)
                    .padding(vertical = 2.dp, horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = colors.white,
                    modifier = Modifier.Companion.padding(end = 4.dp).size(12.dp)
                )
                Text(
                    "Bill Available",
                    style = typography.labelSmall,
                    color = colors.white
                )
            }
        }
        Card(
            modifier = Modifier.Companion
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = colors.barOutline,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = colors.white),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            val alignment = if (expense.notes.orEmpty()
                    .isNotBlank() || expense.category.isNotEmpty()
            ) Alignment.Companion.Top else Alignment.Companion.CenterVertically
            Row(
                verticalAlignment = alignment,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.Companion
                    .fillMaxWidth()
                    .padding(8.dp)
            )
            {
                PaymentMethodIcon(paymentMethod = expense.paymentMethod)
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.Companion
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
                            modifier = Modifier.Companion
                                .padding(vertical = 2.dp)
                                .fillMaxWidth()
                                .background(
                                    colors.surfaceMain,
                                    androidx.compose.foundation.shape.RoundedCornerShape(25)
                                )
                                .padding(8.dp)
                        )
                    }
                    HorizontalDivider(color = colors.surfaceMain, thickness = 1.dp)
                    Spacer(Modifier.Companion.size(2.dp))
                    Row(
                        verticalAlignment = Alignment.Companion.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.Companion.fillMaxWidth()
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
                                    modifier = Modifier.Companion.size(18.dp)

                                )
                            },
                            text = { Text("Delete Expense", style = typography.ctaRegular) },
                            onClick = { menuExpanded = false /* Handle */ }
                        )
                        if (expense.billImageUrl.isNotBlank()) {
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = colors.black,
                                        modifier = Modifier.Companion.size(18.dp)

                                    )
                                },
                                text = { Text("Pre view bill image", style = typography.ctaRegular) },
                                onClick = { menuExpanded = false /* Handle */ }
                            )
                        }
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = null,
                                    tint = colors.black,
                                    modifier = Modifier.Companion.size(18.dp)

                                )
                            },
                            text = { Text("Share as Message", style = typography.ctaRegular) },
                            onClick = { menuExpanded = false /* Handle */ }
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Send,
                                    contentDescription = null,
                                    tint = colors.black,
                                    modifier = Modifier.Companion.size(18.dp)

                                )
                            },
                            text = { Text("Export as PDF", style = typography.ctaRegular) },
                            onClick = { menuExpanded = false /* Handle */ }
                        )
                    }

                }
            }
        }
    }


}