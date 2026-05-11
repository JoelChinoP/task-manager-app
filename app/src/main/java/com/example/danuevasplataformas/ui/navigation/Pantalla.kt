package com.example.danuevasplataformas.ui.navigation

sealed class Pantalla(val ruta: String) {
    object Inicio : Pantalla("inicio")
    object Lab4 : Pantalla("lab4")

    object Detalle : Pantalla("detalle/{habitoId}") {
        const val ARG_HABITO_ID = "habitoId"

        fun crearRuta(habitoId: Int): String = "detalle/$habitoId"
    }
}
