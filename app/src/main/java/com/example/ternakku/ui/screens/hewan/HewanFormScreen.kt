package com.example.ternakku.ui.screens.hewan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.ui.components.FarmMeadowBackground
import com.example.ternakku.ui.components.TernakKuHeader
import com.example.ternakku.ui.theme.DeepAmberText
import com.example.ternakku.ui.theme.DeepMintText
import com.example.ternakku.ui.theme.SoftAmber
import com.example.ternakku.ui.theme.SoftMint
import com.example.ternakku.util.ValidationUtils
import com.example.ternakku.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formState by hewanViewModel.formUiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val inputCorner = 16.dp

    LaunchedEffect(hewanId) {
        if (hewanId == null) {
            hewanViewModel.prepareNewForm()
        } else {
            hewanViewModel.prepareEditForm(hewanId)
        }
    }

    val isEdit = formState.editingId != null

    FarmMeadowBackground(
        isLoginSky = false,
        modifier = modifier
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                TernakKuHeader(
                    title = stringResource(
                        if (isEdit) R.string.form_edit_judul else R.string.form_tambah_judul
                    ),
                    onNavigateBack = onNavigateBack
                )
            }
        ) { innerPadding ->
            if (formState.isLoadingInitial) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = paddingMedium, vertical = paddingMedium),
                    verticalArrangement = Arrangement.spacedBy(paddingMedium)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(paddingMedium),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.required_fields),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            OutlinedTextField(
                                value = formState.nama,
                                onValueChange = { hewanViewModel.updateFormNama(it) },
                                label = { Text(text = stringResource(R.string.label_nama_hewan)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Pets,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                isError = formState.namaError != null,
                                supportingText = formState.namaError?.let { err ->
                                    { Text(text = err) }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(inputCorner),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = formState.jenis,
                                onValueChange = { hewanViewModel.updateFormJenis(it) },
                                label = { Text(text = stringResource(R.string.label_jenis_hewan)) },
                                placeholder = { Text(text = stringResource(R.string.hint_jenis_hewan)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Category,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                isError = formState.jenisError != null,
                                supportingText = formState.jenisError?.let { err ->
                                    { Text(text = err) }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(inputCorner),
                                modifier = Modifier.fillMaxWidth()
                            )

                            val hargaPreview = formState.hargaText.toIntOrNull()?.takeIf { it > 0 }?.let {
                                ValidationUtils.formatRupiah(it)
                            }

                            OutlinedTextField(
                                value = formState.hargaText,
                                onValueChange = { input ->
                                    val cleaned = input.filter { it.isDigit() }
                                    hewanViewModel.updateFormHarga(cleaned)
                                },
                                label = { Text(text = stringResource(R.string.label_harga)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Payments,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                isError = formState.hargaError != null,
                                supportingText = when {
                                    formState.hargaError != null -> {
                                        { Text(text = formState.hargaError!!) }
                                    }
                                    hargaPreview != null -> {
                                        {
                                            Text(
                                                text = hargaPreview,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    else -> null
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                shape = RoundedCornerShape(inputCorner),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Column {
                                OutlinedTextField(
                                    value = formState.tanggalLahir,
                                    onValueChange = { hewanViewModel.updateFormTanggal(it) },
                                    label = { Text(text = stringResource(R.string.label_tanggal_lahir)) },
                                    placeholder = { Text(text = stringResource(R.string.hint_pilih_tanggal)) },
                                    leadingIcon = {
                                        IconButton(onClick = { showDatePicker = true }) {
                                            Icon(
                                                imageVector = Icons.Rounded.CalendarMonth,
                                                contentDescription = stringResource(R.string.hint_pilih_tanggal),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        if (formState.tanggalLahir.isNotEmpty()) {
                                            IconButton(onClick = { hewanViewModel.updateFormTanggal("") }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = stringResource(R.string.btn_batal)
                                                )
                                            }
                                        }
                                    },
                                    isError = formState.tanggalError != null,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    shape = RoundedCornerShape(inputCorner),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                if (formState.tanggalError != null) {
                                    Text(
                                        text = formState.tanggalError!!,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .padding(top = 1.dp)
                                                .size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.hint_tanggal_info),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(paddingSmall)) {
                                Text(
                                    text = stringResource(R.string.label_status),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val tersediaKey = stringResource(R.string.status_tersedia)
                                val terjualKey = stringResource(R.string.status_terjual)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    FilterChip(
                                        selected = formState.status.equals(tersediaKey, ignoreCase = true),
                                        onClick = { hewanViewModel.updateFormStatus(tersediaKey) },
                                        shape = RoundedCornerShape(12.dp),
                                        label = {
                                            Text(
                                                text = stringResource(R.string.filter_tersedia),
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = if (formState.status.equals(tersediaKey, ignoreCase = true)) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            null
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SoftMint,
                                            selectedLabelColor = DeepMintText,
                                            selectedLeadingIconColor = DeepMintText
                                        )
                                    )

                                    FilterChip(
                                        selected = formState.status.equals(terjualKey, ignoreCase = true),
                                        onClick = { hewanViewModel.updateFormStatus(terjualKey) },
                                        shape = RoundedCornerShape(12.dp),
                                        label = {
                                            Text(
                                                text = stringResource(R.string.filter_terjual),
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = if (formState.status.equals(terjualKey, ignoreCase = true)) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            null
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SoftAmber,
                                            selectedLabelColor = DeepAmberText,
                                            selectedLeadingIconColor = DeepAmberText
                                        )
                                    )
                                }
                            }

                            formState.submitError?.let { errMsg ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = errMsg,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { hewanViewModel.submitForm(onSuccess = onSaveSuccess) },
                        enabled = !formState.isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (formState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = stringResource(if (isEdit) R.string.btn_perbarui else R.string.btn_simpan),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            hewanViewModel.updateFormTanggal(formatter.format(Date(millis)))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = stringResource(R.string.btn_simpan))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.btn_batal))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
