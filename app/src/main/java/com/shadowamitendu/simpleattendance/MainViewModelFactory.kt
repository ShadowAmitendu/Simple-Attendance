package com.shadowamitendu.simpleattendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.shadowamitendu.simpleattendance.data.StudentRepository

class MainViewModelFactory(private val repository: StudentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
