package com.example.palmapay

data class GananciaP(
val empleadoID: String = "",
val nombreEmpleado: String = "",
val viajeID: String = "",
//Datos del viaje
val proveedor: String="",
val kilos: Double= 0.0,
val valorKilo: Double=0.0,
val totalViaje: Double=0.0,

val monto: Double=0.0,
val fecha: String = "",
val jefeID: String = ""
)
