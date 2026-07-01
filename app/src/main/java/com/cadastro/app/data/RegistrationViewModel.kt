package com.cadastro.app.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.cadastro.app.data.db.AppDatabase
import com.cadastro.app.data.db.RegistrationDao
import com.cadastro.app.data.db.toDomain
import com.cadastro.app.data.db.toEntity
import com.cadastro.app.util.isValidCpf
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.util.UUID

// Definição dos eventos que o ViewModel pode emitir
sealed class RegistrationEvent {
    data class Success(val message: String) : RegistrationEvent()
    data class Error(val message: String) : RegistrationEvent()
}

class RegistrationViewModel(application: Application) : AndroidViewModel(application) {

    private val registrationDao: RegistrationDao =
        AppDatabase.getInstance(application).registrationDao()

    private val _allRegistrations = MutableLiveData<List<RegistrationData>>()
    val allRegistrations: LiveData<List<RegistrationData>> = _allRegistrations

    // Usamos um Channel para eventos únicos
    private val _eventChannel = Channel<RegistrationEvent>()
    val eventFlow = _eventChannel.receiveAsFlow() // Exposto como Flow para a UI observar

    init {
        loadRegistrations()
    }

    fun addRegistration(registration: RegistrationData) {
        if (!isValidCpf(registration.documentscpf)) {
            sendEvent(RegistrationEvent.Error("Erro: CPF inválido."))
            return
        }

        val newRegistrationWithId = registration.copy(id = UUID.randomUUID().toString())

        if (isCpfRegistered(newRegistrationWithId.documentscpf)) {
            sendEvent(RegistrationEvent.Error("Erro: CPF já cadastrado."))
            return
        }
        if (isEmailRegistered(newRegistrationWithId.email)) {
            sendEvent(RegistrationEvent.Error("Erro: Email já cadastrado."))
            return
        }

        viewModelScope.launch {
            registrationDao.insert(newRegistrationWithId.toEntity())
            val currentList = _allRegistrations.value.orEmpty() + newRegistrationWithId
            _allRegistrations.value = currentList
            _eventChannel.send(RegistrationEvent.Success("Cadastro salvo com sucesso!"))
        }
    }

    fun deleteRegistration(id: String) {
        viewModelScope.launch {
            registrationDao.deleteById(id)
            val updatedList = _allRegistrations.value.orEmpty().filter { it.id != id }
            _allRegistrations.value = updatedList
            _eventChannel.send(RegistrationEvent.Success("Cadastro excluído com sucesso!"))
        }
    }

    fun getRegistrationById(id: String): RegistrationData? {
        return _allRegistrations.value?.find { it.id == id }
    }

    fun updateRegistration(updatedRegistration: RegistrationData) {
        if (!isValidCpf(updatedRegistration.documentscpf)) {
            sendEvent(RegistrationEvent.Error("Erro: CPF inválido."))
            return
        }

        val currentList = _allRegistrations.value.orEmpty()
        val oldRegistration = currentList.find { it.id == updatedRegistration.id } ?: return

        if (oldRegistration.documentscpf != updatedRegistration.documentscpf &&
            isCpfRegistered(updatedRegistration.documentscpf, excludeId = updatedRegistration.id)) {
            sendEvent(RegistrationEvent.Error("Erro: O novo CPF já está cadastrado em outro registro."))
            return
        }

        if (oldRegistration.email != updatedRegistration.email &&
            isEmailRegistered(updatedRegistration.email, excludeId = updatedRegistration.id)) {
            sendEvent(RegistrationEvent.Error("Erro: O novo Email já está cadastrado em outro registro."))
            return
        }

        viewModelScope.launch {
            registrationDao.update(updatedRegistration.toEntity())
            val updatedList = currentList.map { if (it.id == updatedRegistration.id) updatedRegistration else it }
            _allRegistrations.value = updatedList
            _eventChannel.send(RegistrationEvent.Success("Cadastro atualizado com sucesso!"))
        }
    }

    private fun loadRegistrations() {
        viewModelScope.launch {
            val loadedList = registrationDao.getAll().map { it.toDomain() }
            _allRegistrations.value = loadedList
        }
    }

    private fun sendEvent(event: RegistrationEvent) {
        viewModelScope.launch { _eventChannel.send(event) }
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
