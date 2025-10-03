
package cl.ucm.taller1.model

data class Direccion(
    val calle: String,
    val numero: String,
    val comuna: String
) {
    init {
        require(calle.isNotBlank()) { "La calle no puede estar vacía" }
        require(numero.isNotBlank()) { "El número no puede estar vacío" }
        require(comuna.isNotBlank()) { "La comuna no puede estar vacía" }
    }
    override fun toString(): String = "$calle #$numero, $comuna"
}
