package org.example.ui

import org.example.models.CarWashClient

object CarWashClientFormatter {
    fun toShortString(client: CarWashClient): String =
        "ID: ${client.id} | ${client.clientName} | ${client.phone} | ${client.licensePlate} | " +
            "${client.carModel} | ${client.serviceType} | ${client.visitDate} | ${client.price} руб."
}
