package com.cadastro.app.data

import java.util.UUID

data class RegistrationData(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String,
    val phone: String,
    val address: String,
    val documentscpf: String,
    val documentsrg: String? = null
)