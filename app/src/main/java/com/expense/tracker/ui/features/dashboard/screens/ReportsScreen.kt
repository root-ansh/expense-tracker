package com.expense.tracker.ui.features.dashboard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.expense.tracker.commons.capitaliseEachWord
import com.expense.tracker.commons.formattedAsAmount
import com.expense.tracker.commons.toDateString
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colors.surfaceMain)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Your Daily Reports",
            style = typography.titleLarge,
            modifier = Modifier.padding(top = 24.dp)
        )
        TodaySpent(state,false,clicks)

        Column(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(12.dp)).padding(8.dp)) {
            Text("Category Wise Usage", style = typography.bodyRegularB)
            state.categoryGrouped.let {
                if(it.isNotEmpty()){
                    PieChart(
                        data = {
                            state.categoryGrouped.mapIndexedNotNull {idx,it ->
                                Timber.tag("payments").v("$it")
                                if (it.second < 1) null else
                                    PieChartData(
                                        value = it.second.toFloat(),
                                        color = pieColors[idx%pieColors.size].asSolidChartColor(),
                                        labelColor = colors.textDarkV1.asSolidChartColor(),
                                        label = it.first.capitaliseEachWord().ifBlank { "Others" }
                                    )
                            }
                        },
                        isDonutChart = false,
                        onPieChartSliceClick = { slice -> println("Clicked: ${slice.label}") },
                        modifier = Modifier.size(350.dp)
                    )
                }
            }
        }
        Column(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(12.dp)).padding(8.dp))  {
            Text("Most Used Payment Method", style = typography.bodyRegularB)
            state.paymentGrouped.let {
                if(it.isNotEmpty()){
                    BarChart(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth()
                            .height(200.dp).clickable(false){},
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
                                if (it.second < 1) null else BarData(it.second.toFloat(), it.first.ifBlank { "Others" })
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
        }
        Column(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(12.dp)).padding(8.dp)) {
            Text(text = "MonthWise usage",style = typography.bodyRegularB)
            state.monthGrouped.let {
                if(it.isNotEmpty()){
                    HorizontalBarChart(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth()
                            .height(200.dp).clickable(false){},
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

        }
        Column(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(12.dp)).padding(8.dp)) {
            Text("Top 5 Most Expensive purchases",style = typography.bodyRegularB)
            state.top5MostExpensivePurchases.let {
                if(it.isNotEmpty()){
                    PieChart(
                        data = {
                            state.top5MostExpensivePurchases.mapIndexedNotNull {idx,it ->
                                Timber.tag("payments").v("$it")
                                if (it.second < 1) null else
                                    PieChartData(
                                        value = it.second.toFloat(),
                                        color = pieColors[idx%pieColors.size].asSolidChartColor(),
                                        labelColor = colors.textDarkV1.asSolidChartColor(),
                                        label = it.second.toString().formattedAsAmount()+"(${it.first})"
                                    )
                            }
                        },
                        isDonutChart = false,
                        onPieChartSliceClick = { slice -> println("Clicked: ${slice.label}") },
                        modifier = Modifier.size(350.dp)
                    )
                }
            }
        }
        Spacer(Modifier.size(200.dp))

    }
}

@Composable
fun TodaySpent(state: DashboardState, isMyExpense: Boolean, clicks: (DashboardUIIntent) -> Unit) {
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    val amount = if(!isMyExpense) state.todayExpenses.formattedAsAmount()
    else{
        if(state.historyScreenSelectedDate.isNotBlank()) state.allExpensesFiltered.sumOf { it.amountInINR() }.formattedAsAmount()
        else state.todayExpenses.formattedAsAmount()
    }
    val day = if(!isMyExpense) "Today"
    else {
        if(state.historyScreenSelectedDate.isNotBlank())  "On ${state.historyScreenSelectedDate.toDateString()}"
        else "Today"

    }
    Row(Modifier.fillMaxWidth().background(colors.iconWhite, shape = RoundedCornerShape(25)).padding(8.dp), verticalAlignment = Alignment.CenterVertically){
        Column(Modifier.weight(1f))  {
            Text(amount, style = typography.headerLargeB)
            Text("Spent $day", style = typography.bodyRegular)
        }
        Text(
            text = "+ New Expense",
            style = typography.ctaSmall,
            color = colors.white,
            modifier = Modifier.wrapContentSize().clickable{clicks.invoke(DashboardUIIntent.AddNew())}
                .background(colors.primary,RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(50))

        )
    }

}


