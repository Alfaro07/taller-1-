
package cl.ucm.taller1.model

data class LiquidacionSueldo(
    val empleado: Empleado,
    val descuentoAfp: Double,
    val descuentoSalud: Double,
    val seguroCesantia: Double,
    val sueldoLiquido: Double
) {
    override fun toString(): String {
        return "Liquidación de ${empleado.nombre} ${empleado.apellido} (${empleado.rut})\n" +
               "  Sueldo base       : " + fmt(empleado.sueldoBase) + "\n" +
               "  AFP (" + empleado.afp.nombre + ") : -" + fmt(descuentoAfp) + "\n" +
               "  Salud (7%)        : -" + fmt(descuentoSalud) + "\n" +
               "  Cesantía (0,6%)   : -" + fmt(seguroCesantia) + "\n" +
               "  ------------------------------\n" +
               "  Sueldo líquido    :  " + fmt(sueldoLiquido)
    }

    companion object {
        private fun fmt(x: Double) = "$" + "%,.0f".format(x)

        fun desdeEmpleado(empleado: Empleado): LiquidacionSueldo {
            val base = empleado.sueldoBase
            val afp = base * empleado.afp.tasa
            val salud = base * 0.07
            val cesantia = base * 0.006
            val liquido = base - (afp + salud + cesantia)
            return LiquidacionSueldo(empleado, afp, salud, cesantia, liquido)
        }
    }
}
