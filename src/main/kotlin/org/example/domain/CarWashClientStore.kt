package org.example.domain

import org.example.models.CarWashClient

class CarWashClientStore(initialClients: List<CarWashClient> = emptyList()) {
    private val clients = initialClients.toMutableList()
    private var nextId = (initialClients.maxOfOrNull { it.id } ?: 0) + 1

    fun getAllClients(): List<CarWashClient> = clients.toList()

    fun findById(id: Int): CarWashClient? = clients.find { it.id == id }

    fun addClient(client: CarWashClient): CarWashClient {
        val newClient = client.copy(id = nextId++)
        clients.add(newClient)
        return newClient
    }

    fun updateClient(id: Int, newData: CarWashClient): Boolean {
        val index = clients.indexOfFirst { it.id == id }
        if (index == -1) return false
        clients[index] = newData.copy(id = id)
        return true
    }

    fun deleteClient(id: Int): Boolean = clients.removeIf { it.id == id }

    fun replaceAll(loadedClients: List<CarWashClient>) {
        clients.clear()
        clients.addAll(loadedClients)
        nextId = (clients.maxOfOrNull { it.id } ?: 0) + 1
    }

    fun search(query: String): List<CarWashClient> {
        val lowerQuery = query.lowercase()
        return clients.filter {
            it.clientName.lowercase().contains(lowerQuery) ||
                it.phone.lowercase().contains(lowerQuery) ||
                it.licensePlate.lowercase().contains(lowerQuery) ||
                it.serviceType.lowercase().contains(lowerQuery)
        }
    }

    fun sortBy(field: SortField, ascending: Boolean = true): List<CarWashClient> {
        val comparator: Comparator<CarWashClient> = when (field) {
            SortField.ID -> compareBy { it.id }
            SortField.CLIENT_NAME -> compareBy { it.clientName }
            SortField.LICENSE_PLATE -> compareBy { it.licensePlate }
            SortField.VISIT_DATE -> compareBy { it.visitDate }
            SortField.PRICE -> compareBy { it.price }
        }
        val finalComparator = if (ascending) comparator else comparator.reversed()
        return clients.sortedWith(finalComparator)
    }

    fun filterByServiceType(serviceType: String): List<CarWashClient> {
        val lowerType = serviceType.lowercase()
        return clients.filter { it.serviceType.lowercase().contains(lowerType) }
    }

    fun getPriceStatistics(): PriceStats {
        if (clients.isEmpty()) return PriceStats(0.0, 0.0, 0.0, 0.0)
        val prices = clients.map { it.price }
        return PriceStats(
            average = prices.average(),
            sum = prices.sum(),
            min = prices.minOrNull()!!,
            max = prices.maxOrNull()!!
        )
    }
}
