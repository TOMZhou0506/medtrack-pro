package com.xiaoyu.s35484632.medtrack.data.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoyu.s35484632.medtrack.data.remote.model.DrugResult
import com.xiaoyu.s35484632.medtrack.data.repository.DrugRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DrugInfoViewModel(
    private val repository: DrugRepository = DrugRepository()
) : ViewModel() {

    private val _drugResult = MutableStateFlow<DrugResult?>(null)
    val drugResult: StateFlow<DrugResult?> = _drugResult

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage


    fun searchDrug(drugName: String) {
        if (drugName.isBlank()) {
            _errorMessage.value = "Please enter a medication name."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _drugResult.value = null
            try {
                val response = repository.searchDrug(drugName.trim())
                val firstResult = response.results?.firstOrNull()

                if (firstResult != null) {
                    _drugResult.value = firstResult
                } else {
                    _errorMessage.value = "No drug information found."
                }

            } catch (e: retrofit2.HttpException) {
                if (e.code() == 404) {
                    _errorMessage.value = "No drug information found. Please check the medication name."
                } else {
                    _errorMessage.value = "Server error. Please try again later."
                }
            } catch (e: java.io.IOException) {
                _errorMessage.value = "Network error. Please check your internet connection."
            } catch (e: Exception) {
                _errorMessage.value = "Something went wrong. Please try again."
            }
            finally {
                _isLoading.value = false
            }
        }
    }
}