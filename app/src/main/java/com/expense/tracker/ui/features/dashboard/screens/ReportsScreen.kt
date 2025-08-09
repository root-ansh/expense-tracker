package com.expense.tracker.ui.features.dashboard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.expense.tracker.commons.capitaliseEachWord
import com.expense.tracker.commons.formattedAsAmount
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography
import com.expense.tracker.ui.features.dashboard.components.ReportsScreenLoader
import com.expense.tracker.ui.features.dashboard.intents.DashboardUIIntent
import com.expense.tracker.ui.features.dashboard.states.DashboardState
import com.himanshoe.charty.bar.BarChart
import com.himanshoe.charty.bar.HorizontalBarChart
import com.himanshoe.charty.bar.config.BarChartColorConfig
import com.himanshoe.charty.bar.config.BarChartConfig
import com.himanshoe.charty.bar.config.BarTooltip
import com.himanshoe.charty.bar.config.HorizontalBarLabelConfig
import com.himanshoe.charty.bar.model.BarData
import com.himanshoe.charty.common.LabelConfig
import com.himanshoe.charty.common.asSolidChartColor
import com.himanshoe.charty.pie.PieChart
import com.himanshoe.charty.pie.model.PieChartData
import timber.log.Timber

@Preview()
@Composable
fun ReportsScreen(state: DashboardState = DashboardState(), clicks: (DashboardUIIntent) -> Unit = {}) {
    ReportsScreenLoader(isVisible = state.isLoading)
    val colors = MaterialTheme.appColors
    val pieColors = listOf(colors.barSurface,colors.stateActive,colors.barOutline)

    val typography = MaterialTheme.appTypography
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceMain)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Text(
                text = "Your Daily Reports",
                style = typography.titleLarge,
                modifier = Modifier.padding(top = 24.dp)
            )
        }

        item{
            Row(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(25)).padding(8.dp), verticalAlignment = Alignment.CenterVertically){
                Column(Modifier.weight(1f))  {
                    Text(state.todayExpenses.formattedAsAmount().orEmpty(), style = typography.headerLargeB)
                    Text("Spent Today", style = typography.bodyRegular)
                }
                Text(
                    text = "+ New Expense",
                    style = typography.ctaSmall,
                    color = colors.white,
                    modifier = Modifier.wrapContentSize().background(colors.primary,RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 8.dp).clickable{clicks.invoke(
                        DashboardUIIntent.AddNew())}
                )
            }


        }

        item {
            Column(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(12.dp)).padding(8.dp)) {
                Text("Category Wise Usage", style = typography.bodyRegularB)
                PieChart(
                    data = {
                        state.categoryGrouped.mapIndexedNotNull {idx,it ->
                            Timber.tag("payments").v("$it")
                            if (it.second < 1) null else
                                PieChartData(
                                    value = it.second.toFloat(),
                                    color = pieColors[idx%pieColors.size].asSolidChartColor(),
                                    labelColor = colors.textDarkV1.asSolidChartColor(),
                                    label = it.first.capitaliseEachWord()
                                )
                        }
                    },
                    isDonutChart = false,
                    onPieChartSliceClick = { slice -> println("Clicked: ${slice.label}") },
                    modifier = Modifier.size(350.dp)
                )
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(12.dp)).padding(8.dp))  {
                Text("Most Used Payment Method", style = typography.bodyRegularB)
                BarChart(
                    modifier = Modifier
                        .padding(10.dp)
                        .fillMaxWidth()
                        .height(200.dp),
                    target = null,
                    barTooltip = BarTooltip.GraphTop,
                    labelConfig = LabelConfig.default().copy(
                        showXLabel = true,
                        xAxisCharCount = 4,
                        showYLabel = true,
                        labelTextStyle = typography.bodyXS
                    ),
                    barChartColorConfig = BarChartColorConfig.default().copy(
                        fillBarColor = colors.barSurface.asSolidChartColor(),
                        negativeBarColors = colors.textDarkV1.asSolidChartColor()
                    ),
                    data = {
                        state.paymentGrouped.mapNotNull {
                            Timber.tag("payments").v("$it")
                            if (it.second < 1) null else BarData(it.second.toFloat(), it.first)
                        }
                    },
                    barChartConfig = BarChartConfig.default().copy(
                        cornerRadius = CornerRadius(12f, 12f),
                        minimumBarCount = 1
                    ),
                    onBarClick = {_,_ -> }
                )
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(12.dp)).padding(8.dp)) {
                Text(text = "MonthWise usage",style = typography.bodyRegularB)
                HorizontalBarChart(
                    modifier = Modifier
                        .padding(10.dp)
                        .fillMaxWidth()
                        .height(200.dp),
                    horizontalBarLabelConfig = HorizontalBarLabelConfig.default().copy(
                        showLabel = true,
                        labelTextStyle = typography.bodyXS
                    ),
                    barChartColorConfig = BarChartColorConfig.default().copy(
                        fillBarColor = colors.barSurface.asSolidChartColor(),
                        negativeBarColors = colors.surfaceMain.asSolidChartColor()
                    ),
                    data = {
                        state.monthGrouped.mapNotNull {
                            Timber.tag("months").v("$it")
                            if (it.second < 1) null else BarData(it.second.toFloat(), it.first+": ${it.second.formattedAsAmount()}")
                        }
                    },
                    barChartConfig = BarChartConfig.default().copy(
                        cornerRadius = CornerRadius(12f, 12f),
                        minimumBarCount = 1
                    ),
                    onBarClick = {}
                )

            }
        }

        item {
            Column(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(12.dp)).padding(8.dp)) {
                Text("Top 5 Most Expensive purchases",style = typography.bodyRegularB)
                PieChart(
                    data = {
                        state.top5MostExpensivePurchases.mapIndexedNotNull {idx,it ->
                            Timber.tag("payments").v("$it")
                            if (it < 1) null else
                                PieChartData(
                                    value = it.toFloat(),
                                    color = pieColors[idx%pieColors.size].asSolidChartColor(),
                                    labelColor = colors.textDarkV1.asSolidChartColor(),
                                    label = it.toString().formattedAsAmount()
                                )
                        }
                    },
                    isDonutChart = false,
                    onPieChartSliceClick = { slice -> println("Clicked: ${slice.label}") },
                    modifier = Modifier.size(350.dp)
                )
            }
        }
        item {
            Spacer(Modifier.size(200.dp))
        }
    }
}


