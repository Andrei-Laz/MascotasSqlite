package org.example

import java.sql.SQLException
import java.util.Scanner

object MascotasDAO {

    private val scanner = Scanner(System.`in`)

    fun listarMascotas() {
        val sql = """
            SELECT id_mascota, nombre, m.id_tipo, tipo, raza, peso_kg 
            FROM Mascotas m JOIN Tipos t ON m.id_tipo = t.id_tipo
        """

        conectarBD()?.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery(sql).use { rs ->
                    while (rs.next()) {
                        println(
                            "ID: ${rs.getInt("id_mascota")} - " +
                                    "${rs.getString("nombre")} - " +
                                    "Tipo: ${rs.getInt("id_tipo")} (${rs.getString("tipo")}) - " +
                                    "Raza: ${rs.getString("raza")} - " +
                                    "Peso: ${rs.getDouble("peso_kg")} kg"
                        )
                    }
                }
            }
        } ?: println("No se pudo establecer conexión.")
    }

    fun insertarMascota() {
        print("Introduce el nombre de la mascota: ")
        val nombre = scanner.nextLine()

        print("Introduce el tipo de animal: ")
        val tipo = scanner.nextLine()

        print("Introduce la raza de la mascota: ")
        val raza = scanner.nextLine()

        var peso: Double?
        do {
            print("Peso en kg. (double): ")
            peso = scanner.nextLine().toDoubleOrNull()
        } while (peso == null)

        conectarBD()?.use { conn ->
            try {
                conn.autoCommit = false

                var idTipo: Int? = null
                val selectTipo = "SELECT id_tipo FROM Tipos WHERE LOWER(tipo)=LOWER(?)"

                conn.prepareStatement(selectTipo).use { pstmt ->
                    pstmt.setString(1, tipo)
                    pstmt.executeQuery().use { rs ->
                        if (rs.next()) {
                            idTipo = rs.getInt("id_tipo")
                        }
                    }
                }

                if (idTipo == null) {
                    println("El tipo no existe, creando nuevo tipo...")
                    val insertTipo = "INSERT INTO Tipos (tipo) VALUES (?)"

                    conn.prepareStatement(insertTipo).use { pstmt ->
                        pstmt.setString(1, tipo)
                        pstmt.executeUpdate()
                    }

                    conn.prepareStatement(selectTipo).use { pstmt ->
                        pstmt.setString(1, tipo)
                        pstmt.executeQuery().use { rs ->
                            if (rs.next()) {
                                idTipo = rs.getInt("id_tipo")
                            }
                        }
                    }
                }

                val insertMascota = """
                    INSERT INTO Mascotas (nombre, id_tipo, raza, peso_kg)
                    VALUES (?, ?, ?, ?)
                """

                conn.prepareStatement(insertMascota).use { pstmt ->
                    pstmt.setString(1, nombre)
                    pstmt.setInt(2, idTipo!!)
                    pstmt.setString(3, raza)
                    pstmt.setDouble(4, peso)
                    pstmt.executeUpdate()
                }

                conn.commit()
                println("Mascota insertada correctamente")

            } catch (e: SQLException) {
                println("Error en la inserción. Deshaciendo cambios...")
                conn.rollback()
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun actualizarPeso() {
        var id: Int?
        do {
            print("Indica el ID de la mascota a modificar: ")
            id = scanner.nextLine().toIntOrNull()
        } while (id == null)

        conectarBD()?.use { conn ->
            val select = "SELECT nombre, peso_kg FROM Mascotas WHERE id_mascota = ?"

            conn.prepareStatement(select).use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        val nombre = rs.getString("nombre")
                        val pesoActual = rs.getDouble("peso_kg")

                        println("La mascota con ID $id es $nombre y pesa $pesoActual kg")

                        var nuevoPeso: Double?
                        do {
                            print("Nuevo peso en kg. (double): ")
                            nuevoPeso = scanner.nextLine().toDoubleOrNull()
                        } while (nuevoPeso == null)

                        val update = "UPDATE Mascotas SET peso_kg = ? WHERE id_mascota = ?"
                        conn.prepareStatement(update).use { updateStmt ->
                            updateStmt.setDouble(1, nuevoPeso)
                            updateStmt.setInt(2, id)
                            updateStmt.executeUpdate()
                            println("Peso actualizado correctamente")
                        }

                    } else {
                        println("No existe ninguna mascota con ese ID")
                    }
                }
            }
        }
    }

    fun eliminarMascota() {
        var id: Int?
        do {
            print("Indica el ID de la mascota a eliminar: ")
            id = scanner.nextLine().toIntOrNull()
        } while (id == null)

        conectarBD()?.use { conn ->
            val select = "SELECT nombre FROM Mascotas WHERE id_mascota = ?"

            conn.prepareStatement(select).use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        val nombre = rs.getString("nombre")
                        print("El nombre de la mascota con ID: $id es: $nombre ¿Quieres eliminarla? (s/n): ")
                        val confirmacion = scanner.nextLine()

                        if (confirmacion.lowercase() == "s") {
                            val delete = "DELETE FROM Mascotas WHERE id_mascota = ?"
                            conn.prepareStatement(delete).use { deleteStmt ->
                                deleteStmt.setInt(1, id)
                                deleteStmt.executeUpdate()
                                println("Mascota eliminada correctamente")
                            }
                        } else {
                            println("Eliminación cancelada")
                        }
                    } else {
                        println("No existe ninguna mascota con ese ID")
                    }
                }
            }
        }
    }
}