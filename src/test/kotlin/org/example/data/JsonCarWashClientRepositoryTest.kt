package org.example.data

import org.example.models.CarWashClient
import java.nio.file.Files
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JsonCarWashClientRepositoryTest {

    private fun sampleClients() = listOf(
        CarWashClient(
            id = 1,
            clientName = "Иванов",
            phone = "+7-999-111-22-33",
            licensePlate = "А123ВС777",
            carModel = "Toyota Camry",
            serviceType = "Стандарт",
            visitDate = LocalDate.of(2025, 5, 1),
            price = 800.0
        ),
        CarWashClient(
            id = 2,
            clientName = "Петров",
            phone = "+7-916-555-44-22",
            licensePlate = "К456МН199",
            carModel = "Kia Rio",
            serviceType = "Премиум",
            visitDate = LocalDate.of(2025, 5, 2),
            price = 1500.0
        )
    )

    @Test
    fun saveAndLoadRoundTrip() {
        val tempFile = Files.createTempFile("carwash-clients", ".json")
        tempFile.toFile().deleteOnExit()
        val repository = JsonCarWashClientRepository(tempFile.toString())
        val clients = sampleClients()

        repository.save(clients).getOrThrow()
        val loaded = repository.load().getOrThrow()

        assertEquals(clients, loaded)
    }

    @Test
    fun loadFailsWhenFileMissing() {
        val repository = JsonCarWashClientRepository("missing-file-${System.nanoTime()}.json")
        val result = repository.load()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is PersistenceError.FileNotFound)
    }
}
