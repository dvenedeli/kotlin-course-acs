package org.example.app

import org.example.models.CarWashClient
import org.example.utils.FileFormat
import java.nio.file.Files
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CarWashClientAppTest {

    @Test
    fun loadAndSaveThroughAppUpdatesStore() {
        val tempFile = Files.createTempFile("carwash-app", ".json")
        tempFile.toFile().deleteOnExit()
        val app = CarWashClientApp()

        app.addClient(
            CarWashClient(
                id = 0,
                clientName = "Иванов",
                phone = "+7-999-111-22-33",
                licensePlate = "А123ВС777",
                carModel = "Toyota Camry",
                serviceType = "Стандарт",
                visitDate = LocalDate.of(2025, 5, 1),
                price = 800.0
            )
        )

        app.saveToFile(tempFile.toString(), FileFormat.JSON).getOrThrow()

        val reloadedApp = CarWashClientApp()
        reloadedApp.loadFromFile(tempFile.toString(), FileFormat.JSON).getOrThrow()

        assertEquals(1, reloadedApp.getAllClients().size)
        assertEquals("Иванов", reloadedApp.getAllClients().first().clientName)
    }

    @Test
    fun loadMissingFileReturnsFailure() {
        val app = CarWashClientApp()
        val result = app.loadFromFile("missing-${System.nanoTime()}.json", FileFormat.JSON)

        assertTrue(result.isFailure)
    }
}
