package org.example.data

import org.example.models.CarWashClient
import java.time.LocalDate
import java.time.format.DateTimeParseException

object CsvCarWashClientCodec {
    private const val HEADER = "id,clientName,phone,licensePlate,carModel,serviceType,visitDate,price"

    fun encode(clients: List<CarWashClient>): String = buildString {
        appendLine(HEADER)
        clients.forEach { appendLine(encodeLine(it)) }
    }

    fun encodeLine(client: CarWashClient): String =
        "${client.id},${client.clientName},${client.phone},${client.licensePlate}," +
            "${client.carModel},${client.serviceType},${client.visitDate},${client.price}"

    fun decode(content: String): Result<List<CarWashClient>> {
        val lines = content.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return Result.success(emptyList())

        val dataLines = if (lines.first().startsWith("id,")) lines.drop(1) else lines
        val clients = mutableListOf<CarWashClient>()
        val errors = mutableListOf<String>()

        dataLines.forEach { line ->
            decodeLine(line)
                .onSuccess { clients.add(it) }
                .onFailure { errors.add(it.message ?: "Ошибка парсинга строки CSV: $line") }
        }

        return if (errors.isNotEmpty()) {
            Result.failure(PersistenceError.ParseError(errors.joinToString("; ")))
        } else {
            Result.success(clients)
        }
    }

    fun decodeLine(line: String): Result<CarWashClient> {
        val parts = line.split(',')
        if (parts.size != 8) {
            return Result.failure(PersistenceError.ParseError("Неверное количество полей в строке CSV: $line"))
        }

        return try {
            val id = parts[0].toInt()
            val clientName = parts[1]
            val phone = parts[2]
            val licensePlate = parts[3]
            val carModel = parts[4]
            val serviceType = parts[5]
            val visitDate = LocalDate.parse(parts[6])
            val price = parts[7].toDouble()
            Result.success(
                CarWashClient(id, clientName, phone, licensePlate, carModel, serviceType, visitDate, price)
            )
        } catch (e: NumberFormatException) {
            Result.failure(PersistenceError.ParseError("Неверный числовой формат в строке CSV: $line"))
        } catch (e: DateTimeParseException) {
            Result.failure(PersistenceError.ParseError("Неверный формат даты в строке CSV: $line"))
        }
    }
}
