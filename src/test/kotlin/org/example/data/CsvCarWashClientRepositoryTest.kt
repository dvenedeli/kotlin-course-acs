package org.example.data

import org.example.models.CarWashClient
import java.nio.file.Files
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CsvCarWashClientRepositoryTest {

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
        )
    )

    @Test
    fun saveAndLoadRoundTrip() {
        val tempFile = Files.createTempFile("carwash-clients", ".csv")
        tempFile.toFile().deleteOnExit()
        val repository = CsvCarWashClientRepository(tempFile.toString())
        val clients = sampleClients()

        repository.save(clients).getOrThrow()
        val loaded = repository.load().getOrThrow()

        assertEquals(clients, loaded)
    }

    @Test
    fun loadFailsWhenFileMissing() {
        val repository = CsvCarWashClientRepository("missing-file-${System.nanoTime()}.csv")
        val result = repository.load()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is PersistenceError.FileNotFound)
    }
}
