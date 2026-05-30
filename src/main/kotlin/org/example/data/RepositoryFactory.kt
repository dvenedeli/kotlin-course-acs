package org.example.data

import org.example.utils.FileFormat

object RepositoryFactory {
    fun create(filePath: String, format: FileFormat): CarWashClientRepository = when (format) {
        FileFormat.JSON -> JsonCarWashClientRepository(filePath)
        FileFormat.CSV -> CsvCarWashClientRepository(filePath)
    }
}
