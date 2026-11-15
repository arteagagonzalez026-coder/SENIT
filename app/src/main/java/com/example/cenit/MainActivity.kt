package com.example.cenit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.cenit.presentation.navigation.CenitNavGraph
import com.example.cenit.ui.theme.CENITTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CENITTheme {
                val destinoInicial by mainViewModel.destinoInicial.collectAsState()
                CenitNavGraph(
                    destinoInicial = destinoInicial,
                    onSesionIniciada = mainViewModel::onSesionIniciada,
                    onPerfilElegido = mainViewModel::onPerfilElegido,
                    onCambiarPerfil = mainViewModel::onCambiarPerfil,
                    onCerrarSesion = mainViewModel::onCerrarSesion
                )
            }
        }
    }
}
