package com.expense.tracker.ui.features.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.expense.tracker.commons.capitaliseEachWord
import com.expense.tracker.commons.share
import com.expense.tracker.commons.sharePDF
import com.expense.tracker.data.usecase.ExpensesModel
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography
import com.expense.tracker.ui.features.dashboard.intents.DashboardUIIntent
import com.expense.tracker.ui.features.dashboard.screens.CategoryPill
import com.expense.tracker.ui.features.dashboard.screens.PaymentMethodIcon

@Preview
@Composable
fun ExpenseCard(
    expense: ExpensesModel.ExpenseItemModel = ExpensesModel.ExpenseItemModel(
        billImageUrl = "https://www.google.com", timestamp = "2025-07-29T04:39:21Z",
        category = listOf("category1","category1","category1","category1","d")
    ),
    clicks: (DashboardUIIntent) -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    val themeColors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val menuItems = listOfNotNull(
        if(expense.billImageUrl.isBlank())
            null
        else Triple(Icons.Filled.Info, "View Bill Image"){clicks.invoke(DashboardUIIntent.OpenPreview(expense))},

        if(expense.locallyEntered.not())
            Triple(Icons.Outlined.Edit, "Edit Not Available for mock items",null)
        else
            Triple(Icons.Outlined.Edit, "Edit Expense") { clicks.invoke(DashboardUIIntent.ViewExpense(expense)) },
        if(expense.locallyEntered.not())
            Triple(Icons.Outlined.Delete, "Delete Not Available for mock items",null)
        else Triple(Icons.Outlined.Delete, "Delete Expense") { clicks.invoke(DashboardUIIntent.DeleteExpense(expense)) },

        Triple(Icons.Outlined.Share, "Share As Text"){expense.share(context)},
        Triple(Icons.Filled.Menu, "Export As PDF"){expense.sharePDF(context)},

        )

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
                ) {
                    Row(Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.Companion.weight(1f).padding(horizontal = 16.dp)
                        ){
                            Text(
                                text = "${expense.currencyIcon()} ${expense.amount}",
                                style = typography.titleSmall
                            )
                            val subtitle = listOfNotNull(
                                expense.getDate().ifBlank { null },
                                expense.getTime().ifBlank { null },
                                expense.paymentMethodUi().ifBlank { null }
                            ).joinToString(" • ")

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
                                menuItems.forEach { (icon,title,onclick) ->
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = title,
                                                tint = if(onclick==null) colors.textDarkV4 else colors.black,
                                                modifier = Modifier.Companion.size(18.dp)

                                            )
                                        },
                                        enabled = onclick!=null,
                                        text = { Text(title, style = typography.ctaRegular) },
                                        onClick = {
                                            onclick?.invoke()
                                            menuExpanded = false
                                        }
                                    )
                                }
                            }

                        }
                    }


                    FlowRow(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.Companion.fillMaxWidth().padding(horizontal = 16.dp)
                    ) { expense.category.forEach { cat -> CategoryPill(cat) } }
                }

            }
        }
    }


}