package org.example.app

import org.example.data.PersistenceError
import org.example.data.RepositoryFactory
import org.example.domain.CarWashClientStore
import org.example.domain.PriceStats
import org.example.domain.SortField
import org.example.models.CarWashClient
import org.example.utils.FileFormat

class CarWashClientApp(
    private val store: CarWashClientStore = CarWashClientStore()
) {
    fun getAllClients(): List<CarWashClient> = store.getAllClients()

    fun findById(id: Int): CarWashClient? = store.findById(id)

    fun addClient(client: CarWashClient): CarWashClient = store.addClient(client)

    fun updateClient(id: Int, newData: CarWashClient): Boolean = store.updateClient(id, newData)

    fun deleteClient(id: Int): Boolean = store.deleteClient(id)

    fun search(query: String): List<CarWashClient> = store.search(query)

    fun sortBy(field: SortField, ascending: Boolean = true): List<CarWashClient> =
        store.sortBy(field, ascending)

    fun filterByServiceType(serviceType: String): List<CarWashClient> =
        store.filterByServiceType(serviceType)

    fun getPriceStatistics(): PriceStats = store.getPriceStatistics()

    fun loadFromFile(filePath: String, format: FileFormat): Result<Unit> {
        val repository = RepositoryFactory.create(filePath, format)
        return repository.load().map { clients ->
            store.replaceAll(clients)
        }
    }

    fun saveToFile(filePath: String, format: FileFormat): Result<Unit> {
        val repository = RepositoryFactory.create(filePath, format)
        return repository.save(store.getAllClients())
    }

    fun persistenceMessage(error: Throwable): String = when (error) {
        is PersistenceError -> error.message ?: "Ошибка сохранения данных"
        else -> "Неизвестная ошибка: ${error.message}"
    }
}
