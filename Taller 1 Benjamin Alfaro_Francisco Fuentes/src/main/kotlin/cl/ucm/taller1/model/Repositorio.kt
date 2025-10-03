
package cl.ucm.taller1.model

object Repositorio {
    val afps: MutableList<AFP> = mutableListOf(
        AFP("Habitat", 0.11),
        AFP("Modelo", 0.105),
        AFP("Uno", 0.01)
    )

    // 3 empleados de ejemplo CARGADOS desde el inicio (aparecen en la lista)
    val empleados: MutableList<Empleado> = mutableListOf(
        Empleado("11111111-1", "Ana", "García", Direccion("Los Pinos", "1234", "Talca"), afps[0], 900_000.0),
        Empleado("22222222-2", "Bruno", "Pérez", Direccion("Las Rosas", "456", "Curicó"), afps[1], 1_200_000.0),
        Empleado("33333333-3", "Carla", "Soto", Direccion("Prat", "789", "Linares"), afps[2], 750_000.0)
    )
    val liquidaciones: MutableList<LiquidacionSueldo> = mutableListOf()

    fun buscarEmpleadoPorRut(rut: String): Empleado? {
        for (e in empleados) {
            if (e.rut == rut) return e
        }
        return null
    }

    fun eliminarEmpleadoPorRut(rut: String): Boolean {
        var index = -1
        for (i in 0 until empleados.size) {
            if (empleados[i].rut == rut) {
                index = i
                break
            }
        }
        if (index != -1) {
            empleados.removeAt(index)
            // quitar liquidaciones del empleado
            val nuevas = mutableListOf<LiquidacionSueldo>()
            for (l in liquidaciones) {
                if (l.empleado.rut != rut) nuevas.add(l)
            }
            liquidaciones.clear()
            liquidaciones.addAll(nuevas)
            return true
        }
        return false
    }
}
