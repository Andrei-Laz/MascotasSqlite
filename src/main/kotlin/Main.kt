package org.example

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.Scanner

// Constante global con la ruta a la BD (debe estar en resources)
const val URL_BD = "jdbc:sqlite:src/main/resources/Mascotas.sqlite"

fun conectarBD(): Connection? {
    return try {
        DriverManager.getConnection(URL_BD)
    } catch (e: SQLException) {
        println("Error al conectar con la base de datos.")
        e.printStackTrace()
        null
    }
}

fun main() {
    val scanner = Scanner(System.`in`)
    var opcion: Int

    do {
        println(
            """
            
            === Menú ===
            1) Listar mascotas
            2) Insertar mascota
            3) Actualizar el peso de una mascota (por ID)
            4) Eliminar una mascota (por ID)
            0) Salir
            Selecciona una opción:
            """.trimIndent()
        )

        print("> ")
        opcion = scanner.nextLine().toIntOrNull() ?: -1

        when (opcion) {
            1 -> MascotasDAO.listarMascotas()
            2 -> MascotasDAO.insertarMascota()
            3 -> MascotasDAO.actualizarPeso()
            4 -> MascotasDAO.eliminarMascota()
            0 -> println("Hasta pronto!!!!")
            else -> println("Opción inválida.")
        }

    } while (opcion != 0)
}