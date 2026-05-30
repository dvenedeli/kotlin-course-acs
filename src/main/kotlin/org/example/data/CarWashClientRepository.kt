package org.example.data

import org.example.models.CarWashClient

interface CarWashClientRepository {
    fun load(): Result<List<CarWashClient>>
    fun save(clients: List<CarWashClient>): Result<Unit>
}
