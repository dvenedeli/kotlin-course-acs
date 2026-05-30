package org.example.models

import kotlinx.serialization.Serializable
import org.example.serialization.LocalDateSerializer
import java.time.LocalDate

@Serializable
data class CarWashClient(
    val id: Int,
    val clientName: String,
    val phone: String,
    val licensePlate: String,
    val carModel: String,
    val serviceType: String,
    @Serializable(with = LocalDateSerializer::class)
    val visitDate: LocalDate,
    val price: Double
)
