package com.cadastro.app.data

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.util.UUID

const val KEY_REGISTRATIONS_COUNT = "registrations_count"

// Definição dos eventos que o ViewModel pode emitir
sealed class RegistrationEvent {
    data class Success(val message: String) : RegistrationEvent()
    data class Error(val message: String) : RegistrationEvent()
}

class RegistrationViewModel(application: Application) : AndroidViewModel(application) {

    private val PREFS_NAME = "RegistrationPrefs"
    private val sharedPreferences: SharedPreferences =
        application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _allRegistrations = MutableLiveData<List<RegistrationData>>()
    val allRegistrations: LiveData<List<RegistrationData>> = _allRegistrations

    // Usamos um Channel para eventos únicos
    private val _eventChannel = Channel<RegistrationEvent>()
    val eventFlow = _eventChannel.receiveAsFlow() // Exposto como Flow para a UI observar

    init {
        loadRegistrations()
    }

    fun addRegistration(registration: RegistrationData) {
        val newRegistrationWithId = registration.copy(id = UUID.randomUUID().toString())

        if (isCpfRegistered(newRegistrationWithId.documentscpf)) {
            viewModelScope.launch {
                _eventChannel.send(RegistrationEvent.Error("Erro: CPF já cadastrado."))
            }
            return
        }
        if (isEmailRegistered(newRegistrationWithId.email)) {
            viewModelScope.launch {
                _eventChannel.send(RegistrationEvent.Error("Erro: Email já cadastrado."))
            }
            return
        }

        val currentList = _allRegistrations.value.orEmpty().toMutableList()
        currentList.add(newRegistrationWithId)
        _allRegistrations.value = currentList
        saveRegistrations(currentList)
        viewModelScope.launch {
            _eventChannel.send(RegistrationEvent.Success("Cadastro salvo com sucesso!"))
        }
    }

    fun deleteRegistration(id: String) {
        val currentList = _allRegistrations.value.orEmpty().toMutableList()
        val updatedList = currentList.filter { it.id != id }
        _allRegistrations.value = updatedList
        saveRegistrations(updatedList)
        viewModelScope.launch {
            _eventChannel.send(RegistrationEvent.Success("Cadastro excluído com sucesso!"))
        }
    }

    fun getRegistrationById(id: String): RegistrationData? {
        return _allRegistrations.value?.find { it.id == id }
    }

    fun updateRegistration(updatedRegistration: RegistrationData) {
        val currentList = _allRegistrations.value.orEmpty().toMutableList()
        val index = currentList.indexOfFirst { it.id == updatedRegistration.id }
        if (index != -1) {
            val oldRegistration = currentList[index]

            if (oldRegistration.documentscpf != updatedRegistration.documentscpf &&
                isCpfRegistered(updatedRegistration.documentscpf, excludeId = updatedRegistration.id)) {
                viewModelScope.launch {
                    _eventChannel.send(RegistrationEvent.Error("Erro: O novo CPF já está cadastrado em outro registro."))
                }
                return
            }

            if (oldRegistration.email != updatedRegistration.email &&
                isEmailRegistered(updatedRegistration.email, excludeId = updatedRegistration.id)) {
                viewModelScope.launch {
                    _eventChannel.send(RegistrationEvent.Error("Erro: O novo Email já está cadastrado em outro registro."))
                }
                return
            }

            currentList[index] = updatedRegistration
            _allRegistrations.value = currentList
            saveRegistrations(currentList)
            viewModelScope.launch {
                _eventChannel.send(RegistrationEvent.Success("Cadastro atualizado com sucesso!"))
            }
        }
    }


    private fun saveRegistrations(registrations: List<RegistrationData>) {
        val editor = sharedPreferences.edit()

        val oldCount = sharedPreferences.getInt(KEY_REGISTRATIONS_COUNT, 0)
        for (i in 0 until oldCount) {
            editor.remove("reg_${i}_id")
            editor.remove("reg_${i}_name")
            editor.remove("reg_${i}_email")
            editor.remove("reg_${i}_phone")
            editor.remove("reg_${i}_address")
            editor.remove("reg_${i}_cpf")
            editor.remove("reg_${i}_rg")
        }

        registrations.forEachIndexed { index, reg ->
            editor.putString("reg_${index}_id", reg.id)
            editor.putString("reg_${index}_name", reg.name)
            editor.putString("reg_${index}_email", reg.email)
            editor.putString("reg_${index}_phone", reg.phone)
            editor.putString("reg_${index}_address", reg.address)
            editor.putString("reg_${index}_cpf", reg.documentscpf)
            editor.putString("reg_${index}_rg", reg.documentsrg)
        }
        editor.putInt(KEY_REGISTRATIONS_COUNT, registrations.size)
        editor.apply()
    }

    private fun loadRegistrations() {
        val loadedList = mutableListOf<RegistrationData>()
        val count = sharedPreferences.getInt(KEY_REGISTRATIONS_COUNT, 0)

        for (i in 0 until count) {
            val id = sharedPreferences.getString("reg_${i}_id", null) ?: continue
            val name = sharedPreferences.getString("reg_${i}_name", null)
            val email = sharedPreferences.getString("reg_${i}_email", null)
            val phone = sharedPreferences.getString("reg_${i}_phone", null)
            val address = sharedPreferences.getString("reg_${i}_address", null)
            val cpf = sharedPreferences.getString("reg_${i}_cpf", null)
            val rg = sharedPreferences.getString("reg_${i}_rg", null)

            if (name == null || email == null || phone == null || cpf == null) {
                continue
            }

            loadedList.add(
                RegistrationData(
                    id = id,
                    name = name,
                    email = email,
                    phone = phone,
                    address = address ?: "",
                    documentscpf = cpf,
                    documentsrg = rg
                )
            )
        }
        _allRegistrations.value = loadedList
    }

    fun isCpfRegistered(cpf: String, excludeId: String? = null): Boolean {
        val cleanCpf = cpf.filter { it.isDigit() }
        return _allRegistrations.value.orEmpty().any { registration ->
            (excludeId == null || registration.id != excludeId) &&
                    (registration.documentscpf.filter { char -> char.isDigit() } == cleanCpf)
        }
    }

    fun isEmailRegistered(email: String, excludeId: String? = null): Boolean {
        return _allRegistrations.value.orEmpty().any { registration ->
            (excludeId == null || registration.id != excludeId) &&
                    (registration.email.equals(email, ignoreCase = true))
        }
    }
}