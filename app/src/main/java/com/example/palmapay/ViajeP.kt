package com.example.palmapay

data class ViajeP(
val proveedor: String = "",
val kilos: Double = 0.0,
val valorKilo: Double = 0.0,
val total: Double = 0.0,
val totalCadaUno : Double = 0.0,
val fecha: String = "",
val jefeID: String = "",
    val empleados: List<EmpleadoViajeP> = emptyList()


)
