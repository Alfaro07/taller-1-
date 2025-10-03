
package cl.ucm.taller1.model

data class Empleado(
    val rut: String,
    var nombre: String,
    var apellido: String,
    var direccion: Direccion,
    var afp: AFP,
    var sueldoBase: Double
) {
    init {
        require(rut.isNotBlank()) { "El RUT no puede estar vacío" }
        require(nombre.isNotBlank()) { "El nombre no puede estar vacío" }
        require(apellido.isNotBlank()) { "El apellido no puede estar vacío" }
        require(sueldoBase >= 0.0) { "El sueldo base debe ser >= 0" }
    }

    override fun toString(): String =
        "Empleado(rut='$rut', nombre='$nombre $apellido', afp='${afp.nombre}', sueldoBase=${"%.2f".format(sueldoBase)}, direccion='$direccion')"
}
