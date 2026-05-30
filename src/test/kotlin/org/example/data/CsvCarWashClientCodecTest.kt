package org.example.data

import org.example.models.CarWashClient
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CsvCarWashClientCodecTest {

    private fun sampleClient(id: Int = 1) = CarWashClient(
        id = id,
        clientName = "Иванов И.И.",
        phone = "+7-999-111-22-33",
        licensePlate = "А123ВС777",
        carModel = "Toyota Camry",
        serviceType = "Стандарт",
        visitDate = LocalDate.of(2025, 5, 1),
        price = 1500.5
    )

    @Test
    fun encodeAndDecodeRoundTrip() {
        val clients = listOf(sampleClient(1), sampleClient(2).copy(clientName = "Петров", price = 900.0))
        val encoded = CsvCarWashClientCodec.encode(clients)
        val decoded = CsvCarWashClientCodec.decode(encoded).getOrThrow()

        assertEquals(clients, decoded)
    }

    @Test
    fun decodeSkipsHeaderWhenPresent() {
        val line = CsvCarWashClientCodec.encodeLine(sampleClient())
        val content = "id,clientName,phone,licensePlate,carModel,serviceType,visitDate,price\n$line"
        val decoded = CsvCarWashClientCodec.decode(content).getOrThrow()

        assertEquals(1, decoded.size)
        assertEquals(sampleClient(), decoded.first())
    }

    @Test
    fun decodeLineFailsForInvalidFieldCount() {
        val result = CsvCarWashClientCodec.decodeLine("1,2,3")
        assertTrue(result.isFailure)
    }

    @Test
    fun decodeEmptyContentReturnsEmptyList() {
        val decoded = CsvCarWashClientCodec.decode("").getOrThrow()
        assertTrue(decoded.isEmpty())
    }
}
