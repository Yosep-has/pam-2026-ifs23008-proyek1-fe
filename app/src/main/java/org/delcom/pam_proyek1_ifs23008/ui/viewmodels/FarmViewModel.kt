package org.delcom.pam_proyek1_ifs23008.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestFarm
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestUserChange
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestUserChangePassword
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseFarmData
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseUserData
import org.delcom.pam_proyek1_ifs23008.network.farm.service.IFarmRepository
import javax.inject.Inject

sealed interface ProfileUIState {
    data class Success(val data: ResponseUserData) : ProfileUIState
    data class Error(val message: String) : ProfileUIState
    object Loading : ProfileUIState
}

sealed interface ProfileActionUIState {
    data class Success(val message: String) : ProfileActionUIState
    data class Error(val message: String) : ProfileActionUIState
    object Loading : ProfileActionUIState
}

sealed interface FarmsUIState {
    data class Success(val data: List<ResponseFarmData>) : FarmsUIState
    data class Error(val message: String) : FarmsUIState
    object Loading : FarmsUIState
}

sealed interface FarmUIState {
    data class Success(val data: ResponseFarmData) : FarmUIState
    data class Error(val message: String) : FarmUIState
    object Loading : FarmUIState
}

sealed interface FarmActionUIState {
    data class Success(val message: String) : FarmActionUIState
    data class Error(val message: String) : FarmActionUIState
    object Loading : FarmActionUIState
}

data class UIStateFarm(
    val profile: ProfileUIState = ProfileUIState.Loading,
    var profileChange: ProfileActionUIState = ProfileActionUIState.Loading,
    var profileChangePhoto: ProfileActionUIState = ProfileActionUIState.Loading,
    var profileChangePassword: ProfileActionUIState = ProfileActionUIState.Loading,
    val farms: FarmsUIState = FarmsUIState.Loading,
    var farm: FarmUIState = FarmUIState.Loading,
    var farmAdd: FarmActionUIState = FarmActionUIState.Loading,
    var farmChange: FarmActionUIState = FarmActionUIState.Loading,
    var farmDelete: FarmActionUIState = FarmActionUIState.Loading,
    var farmChangeCover: FarmActionUIState = FarmActionUIState.Loading,
    val activeFilter: String = "all",
    val allFarms: List<ResponseFarmData> = emptyList(),
    val visibleCount: Int = 10,
    val hasMore: Boolean = false
)

@HiltViewModel
@Keep
class FarmViewModel @Inject constructor(
    private val repository: IFarmRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateFarm())
    val uiState = _uiState.asStateFlow()

    private val pageSize = 10

    // ----------------------------------
    // Profile
    // ----------------------------------

    fun getProfile(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profile = ProfileUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.getUserMe(authToken) }.fold(
                    onSuccess = { if (it.status == "success" && it.data != null) ProfileUIState.Success(it.data.user) else ProfileUIState.Error(it.message) },
                    onFailure = { ProfileUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profile = result)
            }
        }
    }

    fun putProfile(authToken: String, name: String, username: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChange = ProfileActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.putUserMe(authToken, RequestUserChange(name, username)) }.fold(
                    onSuccess = { if (it.status == "success") ProfileActionUIState.Success(it.message) else ProfileActionUIState.Error(it.message) },
                    onFailure = { ProfileActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profileChange = result)
            }
        }
    }

    fun putProfilePhoto(authToken: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChangePhoto = ProfileActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.putUserMePhoto(authToken, file) }.fold(
                    onSuccess = { if (it.status == "success") ProfileActionUIState.Success(it.message) else ProfileActionUIState.Error(it.message) },
                    onFailure = { ProfileActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profileChangePhoto = result)
            }
        }
    }

    fun putProfilePassword(authToken: String, password: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChangePassword = ProfileActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.putUserMePassword(authToken, RequestUserChangePassword(password, newPassword)) }.fold(
                    onSuccess = { if (it.status == "success") ProfileActionUIState.Success(it.message) else ProfileActionUIState.Error(it.message) },
                    onFailure = { ProfileActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profileChangePassword = result)
            }
        }
    }

    // ----------------------------------
    // Farms dengan infinite scroll (client-side)
    // ----------------------------------

    fun getAllFarms(authToken: String, search: String? = null, filter: String? = null) {
        val activeFilter = filter ?: _uiState.value.activeFilter
        viewModelScope.launch {
            _uiState.update { it.copy(farms = FarmsUIState.Loading, activeFilter = activeFilter, visibleCount = pageSize) }
            runCatching { repository.getFarms(authToken, search, activeFilter) }.fold(
                onSuccess = { resp ->
                    if (resp.status == "success" && resp.data != null) {
                        val all = resp.data.farms
                        val visible = all.take(pageSize)
                        _uiState.update {
                            it.copy(
                                allFarms = all,
                                visibleCount = pageSize,
                                hasMore = all.size > pageSize,
                                farms = FarmsUIState.Success(visible)
                            )
                        }
                    } else {
                        _uiState.update { it.copy(farms = FarmsUIState.Error(resp.message)) }
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(farms = FarmsUIState.Error(e.message ?: "Unknown error")) }
                }
            )
        }
    }

    // Tambah 10 item lagi saat scroll ke bawah
    fun loadMoreFarms() {
        val state = _uiState.value
        if (!state.hasMore) return
        val newCount = state.visibleCount + pageSize
        val newVisible = state.allFarms.take(newCount)
        _uiState.update {
            it.copy(
                visibleCount = newCount,
                hasMore = newCount < state.allFarms.size,
                farms = FarmsUIState.Success(newVisible)
            )
        }
    }

    // ----------------------------------
    // Farm CRUD
    // ----------------------------------

    fun postFarm(authToken: String, title: String, description: String, lastVaccinationDate: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(farmAdd = FarmActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.postFarm(authToken, RequestFarm(title, description, lastVaccinationDate = lastVaccinationDate))
                }.fold(
                    onSuccess = { if (it.status == "success") FarmActionUIState.Success(it.message) else FarmActionUIState.Error(it.message) },
                    onFailure = { FarmActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(farmAdd = result)
            }
        }
    }

    fun getFarmById(authToken: String, farmId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(farm = FarmUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.getFarmById(authToken, farmId) }.fold(
                    onSuccess = { if (it.status == "success" && it.data != null) FarmUIState.Success(it.data.farm) else FarmUIState.Error(it.message) },
                    onFailure = { FarmUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(farm = result)
            }
        }
    }

    fun putFarm(authToken: String, farmId: String, title: String, description: String, isDone: Boolean, lastVaccinationDate: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(farmChange = FarmActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.putFarm(authToken, farmId, RequestFarm(title, description, isDone, lastVaccinationDate))
                }.fold(
                    onSuccess = { if (it.status == "success") FarmActionUIState.Success(it.message) else FarmActionUIState.Error(it.message) },
                    onFailure = { FarmActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(farmChange = result)
            }
        }
    }

    fun putFarmCover(authToken: String, farmId: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(farmChangeCover = FarmActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.putFarmCover(authToken, farmId, file) }.fold(
                    onSuccess = { if (it.status == "success") FarmActionUIState.Success(it.message) else FarmActionUIState.Error(it.message) },
                    onFailure = { FarmActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(farmChangeCover = result)
            }
        }
    }

    fun deleteFarm(authToken: String, farmId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(farmDelete = FarmActionUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching { repository.deleteFarm(authToken, farmId) }.fold(
                    onSuccess = { if (it.status == "success") FarmActionUIState.Success(it.message) else FarmActionUIState.Error(it.message) },
                    onFailure = { FarmActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(farmDelete = result)
            }
        }
    }
}