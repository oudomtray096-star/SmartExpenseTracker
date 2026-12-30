package com.example.smartexpensetracker.presentation.dasboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.domain.repository.AccountRepository
import com.example.smartexpensetracker.domain.repository.AuthRepository
import com.example.smartexpensetracker.domain.repository.CategoryRepository
import com.example.smartexpensetracker.domain.usecase.AddTransactionUseCase
import com.example.smartexpensetracker.domain.usecase.DeleteTransactionUseCase
import com.example.smartexpensetracker.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val addTransactionUseCase: AddTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()

    private var currentUserId: Int = 1

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            authRepository.getLoggedInUser().collectLatest { user ->
                val name = user?.name?.ifBlank { "User" } ?: "User"
                val email = user?.email ?: ""
                currentUserId = user?.userId ?: 1
                _uiState.update { it.copy(userName = name, userEmail = email) }
                observeTransactions(currentUserId)
                observeCategories(currentUserId)
                observeAccounts()
            }
        }
    }

    private fun observeTransactions(userId: Int) {
        viewModelScope.launch {
            getTransactionsUseCase(userId).collectLatest { list ->
                _uiState.update { it.copy(transactions = list) }
            }
        }
    }

    private fun observeCategories(userId: Int) {
        viewModelScope.launch {
            categoryRepository.getAllCategories(userId).collectLatest { list ->
                _uiState.update { it.copy(categories = list) }
            }
        }
    }

    private fun observeAccounts() {
        viewModelScope.launch {
            accountRepository.getAllAccounts().collectLatest { accounts ->
                val primaryAccount = accounts.firstOrNull()
                val openingBalance = (primaryAccount?.openingBalanceMinor ?: 100000L) / 100.0
                _uiState.update { it.copy(baseOpeningBalance = openingBalance) }
            }
        }
    }

    fun addTransaction(
        amount: Double,
        transactionType: TransactionType,
        categoryId: Int,
        description: String,
        note: String? = null
    ) {
        if (amount <= 0) {
            _uiState.update { it.copy(userMessage = "Amount must be greater than zero.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val amountInCents = (amount * 100).toLong()
            val newTransaction = Transaction(
                userId = currentUserId,
                categoryId = categoryId,
                accountId = 1,
                amount = amountInCents,
                transactionType = transactionType,
                description = description.ifBlank { if (transactionType == TransactionType.INCOME) "Income" else "Expense" },
                note = note,
                date = System.currentTimeMillis()
            )

            val result = addTransactionUseCase(newTransaction)
            result.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isTransactionAdded = true,
                        userMessage = "Transaction added successfully!"
                    )
                }
            }.onFailure { e ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        userMessage = e.message ?: "Failed to add transaction"
                    )
                }
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
            _uiState.update { it.copy(userMessage = "Transaction deleted.") }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null, isTransactionAdded = false) }
    }
}
