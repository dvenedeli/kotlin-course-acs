package org.example.data

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.example.models.CarWashClient
import java.io.File

class JsonCarWashClientRepository(
    private val filePath: String,
    private val json: Json = JsonConfig.json
) : CarWashClientRepository {

    override fun load(): Result<List<CarWashClient>> {
        val file = File(filePath)
        if (!file.exists()) {
            return Result.failure(PersistenceError.FileNotFound(filePath))
        }

        return try {
            val loadedClients: List<CarWashClient> = json.decodeFromString(file.readText())
            Result.success(loadedClients)
        } catch (e: kotlinx.serialization.SerializationException) {
            Result.failure(PersistenceError.ParseError("Ошибка парсинга JSON: ${e.message}"))
        } catch (e: java.io.IOException) {
            Result.failure(PersistenceError.IoError("Ошибка чтения файла: ${e.message}"))
        }
    }

    override fun save(clients: List<CarWashClient>): Result<Unit> {
        return try {
            File(filePath).writeText(json.encodeToString(clients))
            Result.success(Unit)
        } catch (e: java.io.IOException) {
            Result.failure(PersistenceError.IoError("Ошибка записи файла: ${e.message}"))
        }
    }
}
