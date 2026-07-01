package com.cadastro.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.cadastro.app.data.RegistrationData

/**
 * Representação de um cadastro na tabela "registrations" do Room.
 * Mantida separada de [RegistrationData] (modelo usado pela UI/ViewModel)
 * para não acoplar a camada de persistência à camada de apresentação.
 */
@Entity(tableName = "registrations")
data class RegistrationEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val address: String,
    val documentscpf: String,
    val documentsrg: String?
)

fun RegistrationEntity.toDomain(): RegistrationData = RegistrationData(
    id = id,
    name = name,
    email = email,
    phone = phone,
    address = address,
    documentscpf = documentscpf,
    documentsrg = documentsrg
)

fun RegistrationData.toEntity(): RegistrationEntity = RegistrationEntity(
    id = id,
    name = name,
    email = email,
    phone = phone,
    address = address,
    documentscpf = documentscpf,
    documentsrg = documentsrg
)
