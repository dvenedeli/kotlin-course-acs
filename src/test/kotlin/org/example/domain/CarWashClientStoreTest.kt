package org.example.domain

import org.example.models.CarWashClient
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CarWashClientStoreTest {

    private fun sampleClient(
        id: Int = 0,
        clientName: String = "Иванов И.И.",
        phone: String = "+7-999-111-22-33",
        licensePlate: String = "А123ВС777",
        carModel: String = "Toyota Camry",
        serviceType: String = "Стандарт",
        price: Double = 800.0
    ) = CarWashClient(
        id = id,
        clientName = clientName,
        phone = phone,
        licensePlate = licensePlate,
        carModel = carModel,
        serviceType = serviceType,
        visitDate = LocalDate.of(2025, 5, 20),
        price = price
    )

    @Test
    fun addClientAssignsIncrementalIds() {
        val store = CarWashClientStore()
        val first = store.addClient(sampleClient(clientName = "Иванов"))
        val second = store.addClient(sampleClient(clientName = "Петров"))

        assertEquals(1, first.id)
        assertEquals(2, second.id)
        assertEquals(2, store.getAllClients().size)
    }

    @Test
    fun replaceAllResetsNextId() {
        val store = CarWashClientStore()
        store.addClient(sampleClient())
        store.replaceAll(
            listOf(
                sampleClient(id = 5, clientName = "A"),
                sampleClient(id = 10, clientName = "B")
            )
        )

        val added = store.addClient(sampleClient(clientName = "C"))
        assertEquals(11, added.id)
        assertEquals(3, store.getAllClients().size)
    }

    @Test
    fun updateAndDeleteClient() {
        val store = CarWashClientStore()
        val added = store.addClient(sampleClient(clientName = "Петров"))

        assertTrue(store.updateClient(added.id, added.copy(clientName = "Сидоров")))
        assertEquals("Сидоров", store.findById(added.id)?.clientName)

        assertTrue(store.deleteClient(added.id))
        assertNull(store.findById(added.id))
        assertFalse(store.updateClient(added.id, added))
    }

    @Test
    fun searchIsCaseInsensitive() {
        val store = CarWashClientStore(
            listOf(
                sampleClient(id = 1, clientName = "Иванов", licensePlate = "А111АА"),
                sampleClient(id = 2, clientName = "Петров", phone = "+7-916-555", serviceType = "Премиум")
            )
        )

        assertEquals(1, store.search("иван").size)
        assertEquals(1, store.search("916").size)
        assertEquals(1, store.search("ПРЕМ").size)
    }

    @Test
    fun sortByPriceAscendingAndDescending() {
        val store = CarWashClientStore(
            listOf(
                sampleClient(id = 1, price = 300.0),
                sampleClient(id = 2, price = 100.0),
                sampleClient(id = 3, price = 200.0)
            )
        )

        assertEquals(listOf(100.0, 200.0, 300.0), store.sortBy(SortField.PRICE).map { it.price })
        assertEquals(listOf(300.0, 200.0, 100.0), store.sortBy(SortField.PRICE, ascending = false).map { it.price })
    }

    @Test
    fun filterByServiceTypeMatchesPartialCaseInsensitive() {
        val store = CarWashClientStore(
            listOf(
                sampleClient(id = 1, serviceType = "Стандарт"),
                sampleClient(id = 2, serviceType = "Премиум")
            )
        )

        assertEquals(1, store.filterByServiceType("стан").size)
        assertEquals(0, store.filterByServiceType("салон").size)
    }

    @Test
    fun priceStatisticsForEmptyAndNonEmptyLists() {
        val emptyStore = CarWashClientStore()
        assertEquals(PriceStats(0.0, 0.0, 0.0, 0.0), emptyStore.getPriceStatistics())

        val store = CarWashClientStore(
            listOf(
                sampleClient(id = 1, price = 100.0),
                sampleClient(id = 2, price = 300.0)
            )
        )
        val stats = store.getPriceStatistics()
        assertEquals(200.0, stats.average)
        assertEquals(400.0, stats.sum)
        assertEquals(100.0, stats.min)
        assertEquals(300.0, stats.max)
    }
}
