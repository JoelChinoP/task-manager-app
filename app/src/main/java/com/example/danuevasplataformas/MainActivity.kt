package com.example.danuevasplataformas

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.danuevasplataformas.ui.AppTareas
import com.example.danuevasplataformas.ui.TareaViewModel
import com.example.danuevasplataformas.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: TareaViewModel = viewModel()
            val temaOscuro by viewModel.temaOscuro.collectAsStateWithLifecycle()
            val systemBarColor = if (temaOscuro) Color.BLACK else Color.WHITE

            SideEffect {
                window.statusBarColor = systemBarColor
                window.navigationBarColor = systemBarColor
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !temaOscuro
                    isAppearanceLightNavigationBars = !temaOscuro
                }
            }

            AppTheme(darkTheme = temaOscuro) {
                AppTareas(
                    viewModel = viewModel,
                    temaOscuro = temaOscuro,
                    onAlternarTema = viewModel::alternarTema
                )
            }
        }
    }
}
