package org.example

import org.example.app.CarWashClientApp
import org.example.domain.SortField
import org.example.models.CarWashClient
import org.example.ui.CarWashClientFormatter
import org.example.ui.ConsoleUI
import org.example.utils.FileFormat
import java.time.LocalDate

private const val DEFAULT_JSON_PATH = "carwash_clients.json"
private const val DEFAULT_CSV_PATH = "carwash_clients.csv"

fun main() {
    val app = CarWashClientApp()
    app.loadFromFile(DEFAULT_JSON_PATH, FileFormat.JSON)
        .onFailure { println(app.persistenceMessage(it)) }

    var choice: Int?
    do {
        println("\n===== CAR WASH CLIENT MANAGEMENT SYSTEM =====")
        println("1. Input/Output of accounts")
        println("2. Display all clients")
        println("3. Add a new client")
        println("4. Edit a client record")
        println("5. Delete a client record")
        println("6. Search for clients")
        println("7. Sort records")
        println("8. Filter (by service type)")
        println("9. Aggregated indicators (by service cost)")
        println("10. Save data to file")
        println("11. Load data from file")
        println("0. Exit")
        choice = ConsoleUI.readInt("Enter menu item number: ")
        if (choice == null) {
            println("Input unavailable. Shutting down program.")
            break
        }

        when (choice) {
            1 -> ioSubmenu(app)
            2 -> displayAllClients(app)
            3 -> addNewClient(app)
            4 -> editClient(app)
            5 -> deleteClient(app)
            6 -> searchClients(app)
            7 -> sortClients(app)
            8 -> filterClients(app)
            9 -> showStatistics(app)
            10 -> saveData(app)
            11 -> loadData(app)
            0 -> println("Exiting the program.")
            else -> println("Invalid choice. Please enter a number from 0 to 11.")
        }
    } while (choice != 0)
}

private fun ioSubmenu(app: CarWashClientApp) {
    var subChoice: Int?
    do {
        println("\n--- Input/Output of accounts ---")
        println("1. Save data to JSON file")
        println("2. Save data to CSV file")
        println("3. Load data from JSON file")
        println("4. Load data from CSV file")
        println("0. Back")
        subChoice = ConsoleUI.readInt("Select action: ")
        if (subChoice == null) {
            println("Input unavailable. Returning to main menu.")
            return
        }

        when (subChoice) {
            1 -> {
                val path = ConsoleUI.readString(
                    "Enter JSON filename to save (default carwash_clients.json): "
                )
                persistToFile(app, path.ifEmpty { DEFAULT_JSON_PATH }, FileFormat.JSON)
            }
            2 -> {
                val path = ConsoleUI.readString(
                    "Enter CSV filename to save (default carwash_clients.csv): "
                )
                persistToFile(app, path.ifEmpty { DEFAULT_CSV_PATH }, FileFormat.CSV)
            }
            3 -> {
                val path = ConsoleUI.readString(
                    "Enter JSON filename to load (default carwash_clients.json): "
                )
                loadFromFile(app, path.ifEmpty { DEFAULT_JSON_PATH }, FileFormat.JSON)
            }
            4 -> {
                val path = ConsoleUI.readString(
                    "Enter CSV filename to load (default carwash_clients.csv): "
                )
                loadFromFile(app, path.ifEmpty { DEFAULT_CSV_PATH }, FileFormat.CSV)
            }
            0 -> return
            else -> println("Invalid choice.")
        }
    } while (true)
}

private fun displayAllClients(app: CarWashClientApp) {
    val all = app.getAllClients()
    if (all.isEmpty()) {
        println("Client list is empty.")
        return
    }
    println("\nAll car wash clients (${all.size}):")
    all.forEach { println(CarWashClientFormatter.toShortString(it)) }
}

private fun addNewClient(app: CarWashClientApp) {
    println("\n--- Adding a new client ---")
    val clientName = ConsoleUI.readNotEmptyString("Full name of client: ")
    val phone = ConsoleUI.readNotEmptyString("Phone: ")
    val licensePlate = ConsoleUI.readNotEmptyString("License plate: ")
    val carModel = ConsoleUI.readNotEmptyString("Car make/model: ")
    val serviceType = ConsoleUI.readNotEmptyString("Service type: ")
    val visitDate = ConsoleUI.readLocalDate("Visit date (YYYY-MM-DD): ") ?: LocalDate.now()
    val price = ConsoleUI.readDouble("Service cost (rubles): ") ?: 0.0

    val newClient = CarWashClient(
        id = 0,
        clientName = clientName,
        phone = phone,
        licensePlate = licensePlate,
        carModel = carModel,
        serviceType = serviceType,
        visitDate = visitDate,
        price = price
    )
    val added = app.addClient(newClient)
    println("Client successfully added with ID = ${added.id}")
}

private fun editClient(app: CarWashClientApp) {
    val id = ConsoleUI.readInt("Enter record ID to edit: ") ?: return
    val oldClient = app.findById(id)
    if (oldClient == null) {
        println("Record with ID $id not found.")
        return
    }
    println("Current data: ${CarWashClientFormatter.toShortString(oldClient)}")
    println("Enter new values (leave empty to keep old value):")

    val clientName = ConsoleUI.readString("Full name [${oldClient.clientName}]: ").ifEmpty { oldClient.clientName }
    val phone = ConsoleUI.readString("Phone [${oldClient.phone}]: ").ifEmpty { oldClient.phone }
    val licensePlate = ConsoleUI.readString("License plate [${oldClient.licensePlate}]: ")
        .ifEmpty { oldClient.licensePlate }
    val carModel = ConsoleUI.readString("Car make/model [${oldClient.carModel}]: ").ifEmpty { oldClient.carModel }
    val serviceType = ConsoleUI.readString("Service type [${oldClient.serviceType}]: ")
        .ifEmpty { oldClient.serviceType }
    val visitDateStr = ConsoleUI.readString("Visit date [${oldClient.visitDate}]: ")
    val visitDate = if (visitDateStr.isBlank()) {
        oldClient.visitDate
    } else {
        runCatching { LocalDate.parse(visitDateStr) }
            .getOrElse {
                println("Invalid date format. Keeping old value: ${oldClient.visitDate}")
                oldClient.visitDate
            }
    }
    val priceStr = ConsoleUI.readString("Cost [${oldClient.price}]: ")
    val price = priceStr.toDoubleOrNull() ?: oldClient.price

    val updated = oldClient.copy(
        clientName = clientName,
        phone = phone,
        licensePlate = licensePlate,
        carModel = carModel,
        serviceType = serviceType,
        visitDate = visitDate,
        price = price
    )
    if (app.updateClient(id, updated)) {
        println("Record successfully updated.")
    } else {
        println("Update error.")
    }
}

private fun deleteClient(app: CarWashClientApp) {
    val id = ConsoleUI.readInt("Enter record ID to delete: ") ?: return
    if (app.deleteClient(id)) {
        println("Record with ID $id deleted.")
    } else {
        println("Record with ID $id not found.")
    }
}

private fun searchClients(app: CarWashClientApp) {
    val query = ConsoleUI.readString("Enter search text (name, phone, license plate, service type): ")
    val results = app.search(query)
    if (results.isEmpty()) {
        println("Nothing found.")
    } else {
        println("Found ${results.size}:")
        results.forEach { println(CarWashClientFormatter.toShortString(it)) }
    }
}

private fun sortClients(app: CarWashClientApp) {
    println("Select field to sort by:")
    println("1. ID")
    println("2. Client full name")
    println("3. License plate")
    println("4. Visit date")
    println("5. Service cost")
    val fieldChoice = ConsoleUI.readInt("Your choice: ")
    val field = when (fieldChoice) {
        1 -> SortField.ID
        2 -> SortField.CLIENT_NAME
        3 -> SortField.LICENSE_PLATE
        4 -> SortField.VISIT_DATE
        5 -> SortField.PRICE
        else -> {
            println("Invalid choice, sorting by ID by default.")
            SortField.ID
        }
    }
    val ascending = ConsoleUI.readString("Ascending? (y/n, default y): ").lowercase() != "n"
    val sorted = app.sortBy(field, ascending)
    println("Sorted list:")
    sorted.forEach { println(CarWashClientFormatter.toShortString(it)) }
}

private fun filterClients(app: CarWashClientApp) {
    val type = ConsoleUI.readString("Enter service type to filter by: ")
    val filtered = app.filterByServiceType(type)
    if (filtered.isEmpty()) {
        println("No records with this service type.")
    } else {
        println("Found ${filtered.size}:")
        filtered.forEach { println(CarWashClientFormatter.toShortString(it)) }
    }
}

private fun showStatistics(app: CarWashClientApp) {
    val stats = app.getPriceStatistics()
    println("Service cost statistics:")
    println("Average: %.2f rubles".format(stats.average))
    println("Sum: %.2f rubles".format(stats.sum))
    println("Minimum: %.2f rubles".format(stats.min))
    println("Maximum: %.2f rubles".format(stats.max))
}

private fun saveData(app: CarWashClientApp) {
    val path = ConsoleUI.readString("Enter filename (with .json or .csv extension): ")
    val format = detectFileFormat(path) ?: run {
        println("Unknown extension, use .json or .csv")
        return
    }
    persistToFile(app, path, format)
}

private fun loadData(app: CarWashClientApp) {
    val path = ConsoleUI.readString("Enter filename (with .json or .csv extension): ")
    val format = detectFileFormat(path) ?: run {
        println("Unknown extension, use .json or .csv")
        return
    }
    loadFromFile(app, path, format)
}

private fun loadFromFile(app: CarWashClientApp, path: String, format: FileFormat) {
    app.loadFromFile(path, format)
        .onSuccess { println("Data successfully loaded from file $path (format $format)") }
        .onFailure { println(app.persistenceMessage(it)) }
}

private fun persistToFile(app: CarWashClientApp, path: String, format: FileFormat) {
    app.saveToFile(path, format)
        .onSuccess { println("Data successfully saved to file $path") }
        .onFailure { println(app.persistenceMessage(it)) }
}

private fun detectFileFormat(path: String): FileFormat? = when {
    path.endsWith(".json", ignoreCase = true) -> FileFormat.JSON
    path.endsWith(".csv", ignoreCase = true) -> FileFormat.CSV
    else -> null
}