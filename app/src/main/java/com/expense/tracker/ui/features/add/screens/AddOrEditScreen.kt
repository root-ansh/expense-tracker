package com.expense.tracker.ui.features.add.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.expense.tracker.R
import com.expense.tracker.commons.DateFormats.IMAGE_TITLE
import com.expense.tracker.commons.LifecycleOwnerEvents
import com.expense.tracker.commons.capitaliseEachWord
import com.expense.tracker.commons.components.AppBottomSheets
import com.expense.tracker.commons.components.CommonFullScreenLoader
import com.expense.tracker.commons.components.HandleAppBottomSheet
import com.expense.tracker.commons.toFormattedString
import com.expense.tracker.data.usecase.ExpensesModel
import com.expense.tracker.ui.core.ExpenseTrackerSharedViewmodel
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography
import com.expense.tracker.ui.features.add.intents.AddExpenseUIIntent
import com.expense.tracker.ui.features.add.states.AddExpenseState
import com.expense.tracker.ui.features.add.viewmodel.AddExpenseViewModel
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber
import java.io.File
import java.util.Date


@Composable
fun AddOrEditScreen(
    onBackPressed: () -> Boolean,
    windowPaddings: PaddingValues,
    navController: NavHostController,
    commonViewModel: ExpenseTrackerSharedViewmodel,
    addExpenseViewModel: AddExpenseViewModel = hiltViewModel<AddExpenseViewModel>()

) {
    val customBackPress: ()->Unit = {
        commonViewModel.selectedExpense = null
        onBackPressed.invoke()
    }
    val lifeCycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val activity = LocalActivity.current
    val bottomSheetState = remember { mutableStateOf<AppBottomSheets?>(null) }
    val uiState by addExpenseViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        addExpenseViewModel.ownerEvents.flowWithLifecycle(lifeCycleOwner.lifecycle).collectLatest{
            Timber.tag("check").d(message = "event = $it")
            bottomSheetState.value = null
            when(it){
                is LifecycleOwnerEvents.NavigateToComposable -> navController.navigate(it.route)
                is LifecycleOwnerEvents.ShowToast -> Toast.makeText(context,context.getString(it.resId),it.duration).show()
                is LifecycleOwnerEvents.ShowError -> bottomSheetState.value = AppBottomSheets.ErrorBottomSheet(it.info)
                is LifecycleOwnerEvents.GoBack -> {
                    commonViewModel.refreshDashboard = it.refresh
                    customBackPress.invoke()
                }
                LifecycleOwnerEvents.DoNothing -> {}
            }
        }
    }
    LaunchedEffect(Unit) {
        addExpenseViewModel.handleIntent(AddExpenseUIIntent.Init(commonViewModel.selectedExpense))
    }
    AddOrEditScreenUI(
        windowPaddings = windowPaddings,
        title = if (commonViewModel.selectedExpense!=null ) "Update Your Expense" else "Add new expense",
        button = if (commonViewModel.selectedExpense!=null ) "Update" else "Submit",
        state = uiState,
        todayExpenses = commonViewModel.dashboardResp?.todayExpenses,
        clicks = {it: AddExpenseUIIntent -> addExpenseViewModel.handleIntent(it)},
        back = customBackPress
    )
    bottomSheetState.value?.let {
        HandleAppBottomSheet(
            sheetType = it,
            onDismiss = { bottomSheetState.value = null },
        )
    }
}
@Preview
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddOrEditScreenUI(
    title:String = "Add new",
    button:String = "Submit",
    todayExpenses: Double? = 50.5,
    windowPaddings: PaddingValues = PaddingValues(0.dp),
    state: AddExpenseState = AddExpenseState(),
    clicks: (AddExpenseUIIntent) -> Unit = {},
    back : () -> Unit = {}
) {
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = "Bill_Receipt_${Date().toFormattedString(IMAGE_TITLE)}.jpg"
            val cacheFile = File(context.cacheDir, fileName)
            context.contentResolver.openInputStream(it)?.use { inputStream ->
                cacheFile.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            clicks.invoke(AddExpenseUIIntent.SelectFileReceived(cacheFile.absolutePath))
        }
    }

    CommonFullScreenLoader(state.isLoading)

    Column(
        modifier = Modifier
            .padding(windowPaddings)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Back",
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable{back.invoke()}
            )
            Text(
                text = title.capitaliseEachWord(),
                style = typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
        }
        val text = buildAnnotatedString {

            val amount = state.todayAmount(todayExpenses)
            if (amount.isNotBlank()) append("Total Amount Spent Today : ")
            withStyle(style = SpanStyle(fontWeight = FontWeight.ExtraBold, color = colors.primary)){
                append(amount)
            }

        }
        Text(
            text = text,
            style = typography.bodySmall
        )
        OutlinedTextField(
            value = state.title.orEmpty(),
            isError = state.titleError().isNotBlank(),
            supportingText = { Text(state.titleError(), style = typography.bodyXS, color = colors.alertError) },
            onValueChange = { clicks(AddExpenseUIIntent.TitleChanged(it)) },
            label = { Text("Title", style = typography.bodySmall) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),

            )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val options = listOf("₹", "$")

                SingleChoiceSegmentedButtonRow(
                    space = 0.dp
                ) { options.forEachIndexed { index, currency ->

                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = options.size
                            ),
                            onClick = { clicks(AddExpenseUIIntent.CurrencyChanged(currency))  },
                            selected = state.currency == currency,
                            label = { Text(currency, style = typography.bodySmallB, modifier = Modifier.padding(vertical = 8.dp))},
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = colors.barOutline,
                                activeBorderColor = colors.primary,
                                inactiveBorderColor = colors.primary,
                                inactiveContainerColor = colors.transparent
                            ),
                            icon = {}
                        )
                    }
                }

            }

            OutlinedTextField(
                value = state.amount.orEmpty(),
                isError = state.amountError().isNotBlank(),
                supportingText = { Text(state.amountError(), style = typography.bodyXS, color = colors.alertError) },
                onValueChange = { if (it.all { ch -> ch.isDigit() || ch == '.' }) clicks(
                    AddExpenseUIIntent.AmountChanged(it)) },
                label = { Text("Amount", style = typography.bodySmall) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                )
        }

        Text("Category", style = typography.bodySmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Food", "Transportation", "Shopping", "Utilities", "Others").forEach { category ->
                val selected = category in state.categories
                FilterChip(
                    selected = selected,
                    onClick = { clicks(AddExpenseUIIntent.CategoryToggled(category)) },
                    label = { Text(category,style = typography.titleXXS) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.barSurface,
                        selectedLabelColor = colors.black
                    )
                )
            }
        }

        Text("Payment Mode", style = typography.bodySmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("UPI", "Cash", "Debit Card", "Credit Card", "Others").forEach { mode ->
                val selected = state.paymentMethod == mode
                FilterChip(
                    selected = selected,
                    onClick = { clicks(AddExpenseUIIntent.PaymentMethodChanged(mode)) },
                    label = { Text(mode, style = typography.titleXXS) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.barSurface,
                        selectedLabelColor = colors.black
                    )
                )
            }
        }

        OutlinedTextField(
            value = state.description,
            onValueChange = { clicks(AddExpenseUIIntent.DescriptionChanged(it)) },
            label = { Text("Description", style = typography.bodySmall) },
            singleLine = false,
            maxLines = 5,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val fileName = state.selectedFileName
            val displayName = runCatching {
                File(fileName).name
            }.getOrDefault(fileName)
            Text(
                text = displayName.ifBlank { "Your chosen filename will appear here" },
                style = typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            if(fileName.isBlank()){
                Button(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.barSurface, contentColor = colors.black)
                ) {
                    Text("Select File", style = typography.titleXS)
                }
            }
            if(fileName.isNotBlank()){
                Button(
                    onClick = { clicks.invoke(AddExpenseUIIntent.SelectFileReceived("")) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.barSurface, contentColor = colors.black)
                ) {
                    Text("Clear", style = typography.titleXS)
                }
            }
        }

        Button(
            onClick = { clicks(AddExpenseUIIntent.SubmitClicked) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
        ) {
            Text(button, style = typography.titleRegular.copy(color = colors.white))
        }
    }
}
@Composable
fun ImageUploadAndPreviewScreen() {
    val context = LocalContext.current
    var imagePath by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = "picked_${System.currentTimeMillis()}.jpg"
            val cacheFile = File(context.cacheDir, fileName)
            context.contentResolver.openInputStream(it)?.use { inputStream ->
                cacheFile.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            imagePath = cacheFile.absolutePath
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upload button
        Button(onClick = { imagePickerLauncher.launch("image/*") }) {
            Text("Upload Image")
        }

        // Preview button
        Button(onClick = {
            imagePath?.let {
                // Could navigate to a preview screen here
            }
        }) {
            Text("Preview Image")
        }

        // Show preview directly in same screen for demo
        imagePath?.let { path ->
            AsyncImage(
                model = File(path),
                contentDescription = null,
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
                error = painterResource(id = R.drawable.ic_error)
            )
        }
    }
}

