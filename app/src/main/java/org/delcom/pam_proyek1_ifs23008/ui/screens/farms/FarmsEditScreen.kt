package org.delcom.pam_proyek1_ifs23008.ui.screens.farms

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import org.delcom.pam_proyek1_ifs23008.helper.AlertHelper
import org.delcom.pam_proyek1_ifs23008.helper.AlertState
import org.delcom.pam_proyek1_ifs23008.helper.AlertType
import org.delcom.pam_proyek1_ifs23008.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23008.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23008.helper.SuspendHelper
import org.delcom.pam_proyek1_ifs23008.helper.SuspendHelper.SnackBarType
import org.delcom.pam_proyek1_ifs23008.helper.isoDateToHour
import org.delcom.pam_proyek1_ifs23008.helper.isoDateToMillis
import org.delcom.pam_proyek1_ifs23008.helper.isoDateToMinute
import org.delcom.pam_proyek1_ifs23008.helper.millisToDisplayDate
import org.delcom.pam_proyek1_ifs23008.helper.millisToIsoDate
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseFarmData
import org.delcom.pam_proyek1_ifs23008.ui.components.BottomNavComponent
import org.delcom.pam_proyek1_ifs23008.ui.components.LoadingUI
import org.delcom.pam_proyek1_ifs23008.ui.components.TopAppBarComponent
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.AuthUIState
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.AuthViewModel
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.FarmActionUIState
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.FarmUIState
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.FarmViewModel

@Composable
fun FarmsEditScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    farmViewModel: FarmViewModel,
    farmId: String
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateFarm by farmViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var farm by remember { mutableStateOf<ResponseFarmData?>(null) }
    val authToken = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        uiStateFarm.farm = FarmUIState.Loading
        uiStateFarm.farmChange = FarmActionUIState.Loading
        farmViewModel.getFarmById(authToken.value!!, farmId)
    }

    LaunchedEffect(uiStateFarm.farm) {
        if (uiStateFarm.farm !is FarmUIState.Loading) {
            if (uiStateFarm.farm is FarmUIState.Success) {
                farm = (uiStateFarm.farm as FarmUIState.Success).data
                isLoading = false
            } else {
                RouteHelper.back(navController)
                isLoading = false
            }
        }
    }

    fun onSave(title: String, description: String, isDone: Boolean, lastVaccinationDate: String?) {
        isLoading = true
        farmViewModel.putFarm(
            authToken = authToken.value!!,
            farmId = farmId,
            title = title,
            description = description,
            isDone = isDone,
            lastVaccinationDate = lastVaccinationDate
        )
    }

    LaunchedEffect(uiStateFarm.farmChange) {
        when (val state = uiStateFarm.farmChange) {
            is FarmActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                RouteHelper.to(
                    navController = navController,
                    destination = ConstHelper.RouteNames.FarmsDetail.path.replace("{farmId}", farmId),
                    popUpTo = ConstHelper.RouteNames.FarmsDetail.path.replace("{farmId}", farmId),
                    removeBackStack = true
                )
                isLoading = false
            }
            is FarmActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    if (isLoading || farm == null) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController = navController, title = "Ubah Data Farm", showBackButton = true)
        Box(modifier = Modifier.weight(1f)) { FarmsEditUI(farm = farm!!, onSave = ::onSave) }
        BottomNavComponent(navController = navController)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmsEditUI(
    farm: ResponseFarmData,
    onSave: (String, String, Boolean, String?) -> Unit
) {
    val alertState = remember { mutableStateOf(AlertState()) }
    var dataTitle by remember { mutableStateOf(farm.title) }
    var dataDescription by remember { mutableStateOf(farm.description) }
    var dataIsDone by remember { mutableStateOf(farm.isDone) }

    // Pre-fill dari data existing
    var selectedDateMillis by remember { mutableStateOf(isoDateToMillis(farm.lastVaccinationDate)) }
    var selectedHour by remember { mutableStateOf(isoDateToHour(farm.lastVaccinationDate)) }
    var selectedMinute by remember { mutableStateOf(isoDateToMinute(farm.lastVaccinationDate)) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
    val timePickerState = rememberTimePickerState(
        initialHour = selectedHour,
        initialMinute = selectedMinute,
        is24Hour = true
    )

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = dataTitle, onValueChange = { dataTitle = it },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
                cursorColor = MaterialTheme.colorScheme.primaryContainer,
                unfocusedBorderColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            label = { Text("Judul Farm", color = MaterialTheme.colorScheme.onPrimaryContainer) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Status Farm", color = MaterialTheme.colorScheme.onPrimaryContainer)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = dataIsDone, onClick = { dataIsDone = true })
                Text("Sudah Vaksin")
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(selected = !dataIsDone, onClick = { dataIsDone = false })
                Text("Belum Vaksin")
            }
        }

        OutlinedTextField(
            value = dataDescription, onValueChange = { dataDescription = it },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
                cursorColor = MaterialTheme.colorScheme.primaryContainer,
                unfocusedBorderColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            label = { Text("Deskripsi", color = MaterialTheme.colorScheme.onPrimaryContainer) },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
            maxLines = 5, minLines = 3
        )

        // Pilih Tanggal & Jam
        Column {
            Text(
                text = "Tanggal Vaksinasi Terakhir (opsional)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, MaterialTheme.colorScheme.onPrimaryContainer, RoundedCornerShape(8.dp))
                    .clickable { showDatePicker = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (selectedDateMillis != null)
                        millisToDisplayDate(selectedDateMillis!!, selectedHour, selectedMinute)
                    else "Pilih tanggal & jam...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (selectedDateMillis != null) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedDateMillis != null) {
                        IconButton(onClick = { selectedDateMillis = null; selectedHour = 0; selectedMinute = 0 }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.Default.CalendarMonth, contentDescription = "Kalender", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(64.dp))
    }

    // Date Picker → lanjut ke Time Picker
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        selectedDateMillis = it
                        showDatePicker = false
                        showTimePicker = true
                    }
                }) { Text("Lanjut →") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
        ) { DatePicker(state = datePickerState) }
    }

    // Time Picker
    if (showTimePicker) {
        Dialog(onDismissRequest = { showTimePicker = false }) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Pilih Jam Vaksinasi", style = MaterialTheme.typography.titleMedium)
                    TimePicker(state = timePickerState)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) { Text("Batal") }
                        TextButton(onClick = {
                            selectedHour = timePickerState.hour
                            selectedMinute = timePickerState.minute
                            showTimePicker = false
                        }) { Text("Pilih") }
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = {
                if (dataTitle.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Judul tidak boleh kosong!"); return@FloatingActionButton }
                if (dataDescription.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Deskripsi tidak boleh kosong!"); return@FloatingActionButton }
                val isoDate = selectedDateMillis?.let { millisToIsoDate(it, selectedHour, selectedMinute) }
                onSave(dataTitle, dataDescription, dataIsDone, isoDate)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) { Icon(Icons.Default.Save, contentDescription = "Simpan") }
    }

    if (alertState.value.isVisible) {
        AlertDialog(
            onDismissRequest = { AlertHelper.dismiss(alertState) },
            title = { Text(alertState.value.type.title) },
            text = { Text(alertState.value.message) },
            confirmButton = { TextButton(onClick = { AlertHelper.dismiss(alertState) }) { Text("OK") } }
        )
    }
}