package org.example.data

import org.example.models.CarWashClient
import java.io.File

class CsvCarWashClientRepository(
    private val filePath: String
) : CarWashClientRepository {

    override fun load(): Result<List<CarWashClient>> {
        val file = File(filePath)
        if (!file.exists()) {
            return Result.failure(PersistenceError.FileNotFound(filePath))
        }

        return try {
            CsvCarWashClientCodec.decode(file.readText())
        } catch (e: java.io.IOException) {
            Result.failure(PersistenceError.IoError("Ошибка чтения файла: ${e.message}"))
        }
    }

    override fun save(clients: List<CarWashClient>): Result<Unit> {
        return try {
            File(filePath).writeText(CsvCarWashClientCodec.encode(clients))
            Result.success(Unit)
        } catch (e: java.io.IOException) {
            Result.failure(PersistenceError.IoError("Ошибка записи файла: ${e.message}"))
        }
    }
}
