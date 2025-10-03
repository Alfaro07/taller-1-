package cl.ucm.taller1

import cl.ucm.taller1.model.*

// ------------------- PROGRAMA PRINCIPAL -------------------

fun main() {
    banner()       // Muestra el título del sistema
    loopMenu()     // Ejecuta el menú principal en bucle
}

// Muestra el encabezado del programa en consola
private fun banner() {
    println("=========================================")
    println("       SISTEMA DE LIQUIDACIONES     ")
    println("=========================================")
}

// Bucle del menú principal: muestra opciones y llama a la función correspondiente
private fun loopMenu() {
    while (true) {
        println()
        println("Menú")
        println("1) Listar empleados")
        println("2) Agregar empleado")
        println("3) Generar liquidación por RUT")
        println("4) Lista liquidaciones")
        println("5) Filtrar empleados por AFP ")
        println("6) Eliminar empleado por RUT")
        println("7) Prueba completa ")
        println("0) Salir")

        when (readLinePrompt("Opción")) {
            "1" -> listarEmpleados()
            "2" -> agregarEmpleado()
            "3" -> generarLiquidacionPorRut()
            "4" -> listarLiquidaciones()
            "5" -> filtrarPorAfpYOrdenar()
            "6" -> eliminarEmpleado()
            "7" -> pruebaCompleta()
            "0" -> return   // Sale del programa
            else -> println("Opción no válida")
        }
    }
}

// Lista todos los empleados registrados en el repositorio
private fun listarEmpleados() {
    if (Repositorio.empleados.isEmpty()) {
        println("No hay empleados registrados.")
        return
    }
    println("Empleados:")
    var i = 1
    for (e in Repositorio.empleados) {
        println("${i}. $e")
        i++
    }
}

// Permite crear un nuevo empleado
private fun agregarEmpleado() {
    val rut = readNonEmpty("RUT (sin puntos y con guion, ej: 12345678-9)")
    val nombre = readNonEmpty("Nombre")
    val apellido = readNonEmpty("Apellido")
    val calle = readNonEmpty("Calle")
    val numero = readNonEmpty("Número")
    val comuna = readNonEmpty("Comuna")

    println("AFPs disponibles:")
    for (i in Repositorio.afps.indices) {
        val afp = Repositorio.afps[i]
        println("${i + 1}) ${afp.nombre} (tasa ${(afp.tasa * 100)}%)")
    }

    // Selección de AFP
    val afpElegida = elegirAfp() ?: run {
        println("No se pudo determinar la AFP. Cancelando.")
        return
    }

    val sueldoBase = readDouble("Sueldo base", minimo = 0.0) ?: return

    // Validar que no exista empleado con ese RUT
    if (Repositorio.buscarEmpleadoPorRut(rut) != null) {
        println("Ya existe un empleado con ese RUT.")
        return
    }

    // Crear objeto empleado y guardarlo en la lista
    val empleado = Empleado(
        rut = rut,
        nombre = nombre,
        apellido = apellido,
        direccion = Direccion(calle, numero, comuna),
        afp = afpElegida,
        sueldoBase = sueldoBase
    )
    Repositorio.empleados.add(empleado)
    println("Empleado agregado correctamente.")
}

// Genera la liquidación de sueldo de un empleado buscado por su RUT
private fun generarLiquidacionPorRut() {
    val rut = readNonEmpty("Ingrese RUT del empleado")
    val empleado = Repositorio.buscarEmpleadoPorRut(rut)
    if (empleado == null) {
        println("No existe empleado con RUT $rut")
        return
    }
    val liq = LiquidacionSueldo.desdeEmpleado(empleado)
    Repositorio.liquidaciones.add(liq)
    println(liq)
}

// Lista todas las liquidaciones registradas
private fun listarLiquidaciones() {
    if (Repositorio.liquidaciones.isEmpty()) {
        println("No hay liquidaciones generadas.")
        return
    }
    val ordenadas = Repositorio.liquidaciones.sortedBy { it.empleado.apellido }
    for (l in ordenadas) println(l)
}

// Filtra empleados por una AFP
private fun filtrarPorAfpYOrdenar() {
    val afp = elegirAfp() ?: return

    val empleadosFiltrados = Repositorio.empleados.filter { it.afp.nombre == afp.nombre }
    if (empleadosFiltrados.isEmpty()) {
        println("No hay empleados asociados a " + afp.nombre + ".")
        return
    }

    val pares = empleadosFiltrados.map { it to LiquidacionSueldo.desdeEmpleado(it) }
    val ordenados = pares.sortedByDescending { it.second.sueldoLiquido }

    println("Empleados en " + afp.nombre + ", ordenados por sueldo líquido desc:")
    for (p in ordenados) {
        val emp = p.first
        val liq = p.second
        println("- " + emp.nombre + " " + emp.apellido + ": líquido " + "%,.0f".format(liq.sueldoLiquido) + " (base " + "%,.0f".format(emp.sueldoBase) + ")")
    }
}

// Elimina un empleado del repositorio
private fun eliminarEmpleado() {
    val rut = readNonEmpty("RUT a eliminar")
    val ok = Repositorio.eliminarEmpleadoPorRut(rut)
    if (ok) {
        println("Empleado eliminado.")
    } else {
        println("No existe empleado con ese RUT.")
    }
}

// Genera liquidaciones para todos los empleados actuales y calcula el total de descuentos
private fun pruebaCompleta() {
    println("Generando liquidaciones para empleados de ejemplo...")
    val liqs = mutableListOf<LiquidacionSueldo>()

    // Generar liquidaciones de TODOS los empleados actuales
    for (e in Repositorio.empleados) {
        liqs.add(LiquidacionSueldo.desdeEmpleado(e))
    }
    Repositorio.liquidaciones.addAll(liqs)

    var totalDescuentos = 0.0
    for (l in liqs) totalDescuentos += (l.descuentoAfp + l.descuentoSalud + l.seguroCesantia)
    println("Se generaron " + liqs.size + " liquidaciones.")
    for (l in liqs) println(l)
    println("TOTAL DESCUENTOS NÓMINA: $" + "%,.0f".format(totalDescuentos))
}

// ------------------ FUNCIONES DE APOYO PARA ENTRADA DE DATOS ------------------

// Muestra un mensaje en consola
private fun readLinePrompt(label: String): String {
    print(label + ": ")
    val line = readLine()
    return if (line != null) line else ""
}

// Solicita un texto no vacío al usuario
private fun readNonEmpty(label: String): String {
    while (true) {
        val v = readLinePrompt(label)
        if (v.isNotEmpty()) return v
        println("El valor no puede estar vacío.")
    }
}

// Solicita un número Double, validando que sea correcto
private fun readDouble(label: String, minimo: Double? = null, maximo: Double? = null): Double? {
    while (true) {
        val s = readLinePrompt(label + " (usa punto para decimales)")
        val num: Double
        try {
            num = s.toDouble()
        } catch (e: Exception) {
            println("Número inválido, intenta de nuevo.")
            continue
        }
        if (minimo != null && num < minimo) {
            println("Debe ser >= " + minimo)
            continue
        }
        if (maximo != null && num > maximo) {
            println("Debe ser <= " + maximo)
            continue
        }
        return num
    }
}

// Permite elegir una AFP de la lista disponible
private fun elegirAfp(): AFP? {
    val entrada = readNonEmpty("Elige AFP por número (1.." + Repositorio.afps.size + ")")
    val numero: Int
    try {
        numero = entrada.toInt()
    } catch (e: Exception) {
        println("Debes ingresar un número.")
        return null
    }
    val idx = numero - 1
    if (idx >= 0 && idx < Repositorio.afps.size) {
        return Repositorio.afps[idx]
    }
    println("Índice fuera de rango.")
    return null
}

