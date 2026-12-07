package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.util.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HewanListUiState {
    object Loading : HewanListUiState
    data class Success(
        val items: List<HewanDto>,
        val totalCount: Int,
        val tersediaCount: Int,
        val terjualCount: Int
    ) : HewanListUiState
    data class Empty(
        val isFiltered: Boolean,
        val totalCount: Int,
        val tersediaCount: Int,
        val terjualCount: Int
    ) : HewanListUiState
    data class Error(val message: String) : HewanListUiState
}

sealed interface HewanDetailUiState {
    object Loading : HewanDetailUiState
    data class Success(val hewan: HewanDto) : HewanDetailUiState
    data class Error(val message: String) : HewanDetailUiState
}

data class HewanFormUiState(
    val editingId: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val hargaText: String = "",
    val status: String = "tersedia",
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val isLoadingInitial: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitError: String? = null
)

class HewanViewModel(
    private val repository: HewanRepository
) : ViewModel() {

    private var cachedList: List<HewanDto> = emptyList()

    private val _listUiState = MutableStateFlow<HewanListUiState>(HewanListUiState.Loading)
    val listUiState: StateFlow<HewanListUiState> = _listUiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatus = MutableStateFlow("Semua")
    val selectedStatus: StateFlow<String> = _selectedStatus.asStateFlow()

    private val _detailUiState = MutableStateFlow<HewanDetailUiState>(HewanDetailUiState.Loading)
    val detailUiState: StateFlow<HewanDetailUiState> = _detailUiState.asStateFlow()

    private val _formUiState = MutableStateFlow(HewanFormUiState())
    val formUiState: StateFlow<HewanFormUiState> = _formUiState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _hewanToDelete = MutableStateFlow<HewanDto?>(null)
    val hewanToDelete: StateFlow<HewanDto?> = _hewanToDelete.asStateFlow()

    fun loadHewanList() {
        viewModelScope.launch {
            _listUiState.value = HewanListUiState.Loading
            repository.getAllHewan()
                .onSuccess { list ->
                    cachedList = list
                    applyListFilter()
                }
                .onFailure { err ->
                    _listUiState.value = HewanListUiState.Error(err.message ?: "Gagal memuat data")
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (_listUiState.value !is HewanListUiState.Error && _listUiState.value !is HewanListUiState.Loading) {
            applyListFilter()
        }
    }

    fun onStatusFilterChange(status: String) {
        _selectedStatus.value = status
        if (_listUiState.value !is HewanListUiState.Error && _listUiState.value !is HewanListUiState.Loading) {
            applyListFilter()
        }
    }

    private fun applyListFilter() {
        val q = _searchQuery.value.trim().lowercase()
        val st = _selectedStatus.value
        val filtered = cachedList.filter { item ->
            val matchQuery = q.isEmpty() ||
                item.nama.lowercase().contains(q) ||
                item.jenis.lowercase().contains(q)
            val matchStatus = st == "Semua" || item.status.equals(st, ignoreCase = true)
            matchQuery && matchStatus
        }

        val total = cachedList.size
        val tersedia = cachedList.count { it.status.equals("tersedia", ignoreCase = true) }
        val terjual = cachedList.count { it.status.equals("terjual", ignoreCase = true) }
        val isFiltered = q.isNotEmpty() || st != "Semua"

        _listUiState.value = if (filtered.isEmpty()) {
            HewanListUiState.Empty(
                isFiltered = isFiltered,
                totalCount = total,
                tersediaCount = tersedia,
                terjualCount = terjual
            )
        } else {
            HewanListUiState.Success(
                items = filtered,
                totalCount = total,
                tersediaCount = tersedia,
                terjualCount = terjual
            )
        }
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            _detailUiState.value = HewanDetailUiState.Loading
            repository.getHewanById(id)
                .onSuccess { hewan ->
                    _detailUiState.value = HewanDetailUiState.Success(hewan)
                }
                .onFailure { err ->
                    _detailUiState.value = HewanDetailUiState.Error(err.message ?: "Gagal memuat detail")
                }
        }
    }

    fun prepareNewForm() {
        _formUiState.value = HewanFormUiState()
    }

    fun prepareEditForm(id: Int) {
        viewModelScope.launch {
            _formUiState.value = HewanFormUiState(editingId = id, isLoadingInitial = true)
            repository.getHewanById(id)
                .onSuccess { hewan ->
                    _formUiState.value = HewanFormUiState(
                        editingId = hewan.id,
                        nama = hewan.nama,
                        jenis = hewan.jenis,
                        tanggalLahir = hewan.tanggalLahir.orEmpty(),
                        hargaText = hewan.harga.toString(),
                        status = hewan.status.lowercase(),
                        isLoadingInitial = false
                    )
                }
                .onFailure { err ->
                    _formUiState.value = HewanFormUiState(
                        editingId = id,
                        isLoadingInitial = false,
                        submitError = err.message ?: "Gagal memuat data untuk diubah"
                    )
                }
        }
    }

    fun updateFormNama(value: String) {
        _formUiState.value = _formUiState.value.copy(nama = value, namaError = null, submitError = null)
    }

    fun updateFormJenis(value: String) {
        _formUiState.value = _formUiState.value.copy(jenis = value, jenisError = null, submitError = null)
    }

    fun updateFormTanggal(value: String) {
        _formUiState.value = _formUiState.value.copy(tanggalLahir = value, tanggalError = null, submitError = null)
    }

    fun updateFormHarga(value: String) {
        _formUiState.value = _formUiState.value.copy(hargaText = value, hargaError = null, submitError = null)
    }

    fun updateFormStatus(value: String) {
        _formUiState.value = _formUiState.value.copy(status = value, submitError = null)
    }

    fun submitForm(onSuccess: () -> Unit) {
        val current = _formUiState.value
        val namaErr = if (current.nama.isBlank()) "Nama hewan wajib diisi" else null
        val jenisErr = if (current.jenis.isBlank()) "Jenis hewan wajib diisi" else null
        val hargaErr = ValidationUtils.validateHarga(current.hargaText)
        val tanggalTrim = current.tanggalLahir.trim()
        val tanggalErr = if (tanggalTrim.isNotEmpty() && !ValidationUtils.isValidIsoDate(tanggalTrim)) {
            "Format tanggal harus YYYY-MM-DD"
        } else {
            null
        }

        if (namaErr != null || jenisErr != null || hargaErr != null || tanggalErr != null) {
            _formUiState.value = current.copy(
                namaError = namaErr,
                jenisError = jenisErr,
                hargaError = hargaErr,
                tanggalError = tanggalErr
            )
            return
        }

        val request = HewanRequest(
            nama = current.nama.trim(),
            jenis = current.jenis.trim(),
            tanggalLahir = tanggalTrim.ifEmpty { null },
            harga = current.hargaText.trim().toInt(),
            status = current.status.lowercase()
        )

        viewModelScope.launch {
            _formUiState.value = current.copy(isSubmitting = true, submitError = null)
            val result = if (current.editingId == null) {
                repository.createHewan(request)
            } else {
                repository.updateHewan(current.editingId, request)
            }

            result.onSuccess {
                _formUiState.value = _formUiState.value.copy(isSubmitting = false)
                _snackbarMessage.value = if (current.editingId == null) {
                    "Data ternak berhasil ditambahkan"
                } else {
                    "Data ternak berhasil diperbarui"
                }
                loadHewanList()
                onSuccess()
            }.onFailure { err ->
                _formUiState.value = _formUiState.value.copy(
                    isSubmitting = false,
                    submitError = err.message ?: "Gagal menyimpan data"
                )
            }
        }
    }

    fun requestDelete(hewan: HewanDto) {
        _hewanToDelete.value = hewan
    }

    fun dismissDelete() {
        _hewanToDelete.value = null
    }

    fun confirmDelete(onDeleted: () -> Unit = {}) {
        val target = _hewanToDelete.value ?: return
        viewModelScope.launch {
            _hewanToDelete.value = null
            repository.deleteHewan(target.id)
                .onSuccess { msg ->
                    _snackbarMessage.value = msg
                    loadHewanList()
                    onDeleted()
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Gagal menghapus data"
                }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun resetFiltersAndSession() {
        cachedList = emptyList()
        _searchQuery.value = ""
        _selectedStatus.value = "Semua"
        _listUiState.value = HewanListUiState.Loading
        _snackbarMessage.value = null
        _hewanToDelete.value = null
    }
}
