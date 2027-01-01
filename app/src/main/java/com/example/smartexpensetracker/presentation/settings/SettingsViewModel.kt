package com.example.smartexpensetracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.domain.repository.AuthRepository
import com.example.smartexpensetracker.domain.usecase.ExportPdfUseCase
import com.example.smartexpensetracker.domain.usecase.ExportType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.OutputStream
import javax.inject.Inject

data class PendingExportRequest(
    val fileName: String,
    val startDate: Long,
    val endDate: Long,
    val periodLabel: String
)

data class SettingsUiState(
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val pendingExport: PendingExportRequest? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val exportPdfUseCase: ExportPdfUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun prepareExport(
        exportType: ExportType,
        year: Int,
        month: Int,
        dayOfMonth: Int
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val user = authRepository.getLoggedInUser().first()
            if (user == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    userMessage = "User not logged in."
                )
                return@launch
            }

            val dateRange = exportPdfUseCase.calculateDateRangeAndFileName(
                exportType = exportType,
                year = year,
                month = month,
                dayOfMonth = dayOfMonth
            )

            val count = exportPdfUseCase.getTransactionCount(
                userId = user.userId,
                startDate = dateRange.startDate,
                endDate = dateRange.endDate
            )

            if (count == 0) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    userMessage = "NO_TRANSACTIONS"
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pendingExport = PendingExportRequest(
                        fileName = dateRange.fileName,
                        startDate = dateRange.startDate,
                        endDate = dateRange.endDate,
                        periodLabel = dateRange.periodLabel
                    )
                )
            }
        }
    }

    fun clearPendingExport() {
        _uiState.value = _uiState.value.copy(pendingExport = null)
    }

    fun exportPdf(
        outputStream: OutputStream?,
        startDate: Long,
        endDate: Long,
        periodLabel: String
    ) {
        if (outputStream == null) {
            _uiState.value = _uiState.value.copy(userMessage = "EXPORT_FAILED: Null output stream")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = exportPdfUseCase.generatePdf(
                startDate = startDate,
                endDate = endDate,
                periodLabel = periodLabel,
                outputStream = outputStream
            )
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        userMessage = "EXPORT_SUCCESS"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        userMessage = "EXPORT_FAILED: ${e.message ?: "Unknown error"}"
                    )
                }
            )
        }
    }

    fun clearUserMessage() {
        _uiState.value = _uiState.value.copy(userMessage = null)
    }
}
