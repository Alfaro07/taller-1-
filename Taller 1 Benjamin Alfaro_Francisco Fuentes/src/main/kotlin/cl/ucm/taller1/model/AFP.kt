
package cl.ucm.taller1.model

data class AFP(
    val nombre: String,
    val tasa: Double
) {
    init {
        require(nombre.isNotBlank()) { "El nombre de la AFP no puede estar vacío" }
        require(tasa in 0.0..1.0) { "La tasa AFP debe estar entre 0.0 y 1.0" }
    }
    override fun toString(): String = "$nombre (tasa: ${"%.2f".format(tasa * 100)}%)"
}
