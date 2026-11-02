package com.example.cenit.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cenit.presentation.iniciodia.InicioDiaScreen
import com.example.cenit.presentation.login.LoginScreen
import com.example.cenit.presentation.midia.MiDiaScreen
import com.example.cenit.presentation.perfil.PerfilSelectionScreen
import com.example.cenit.presentation.progreso.ProgresoScreen
import com.example.cenit.presentation.recomendacion.RecomendacionScreen
import com.example.cenit.presentation.register.RegisterScreen
import com.example.cenit.presentation.registrarevento.RegistrarEventoScreen
import com.example.cenit.presentation.resumendia.ResumenDiaScreen
import com.example.cenit.presentation.rutinas.RutinaFormScreen
import com.example.cenit.presentation.rutinas.RutinasScreen

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val SELECCION_PERFIL = "seleccion_perfil/{usuarioId}"
    const val MI_DIA = "mi_dia/{perfilId}"
    const val INICIO_DIA = "inicio_dia/{perfilId}"
    const val REGISTRAR_EVENTO = "registrar_evento/{perfilId}"
    const val RECOMENDACION = "recomendacion/{situacionId}"
    const val RESUMEN_DIA = "resumen_dia/{perfilId}"
    const val PROGRESO = "progreso/{perfilId}"
    const val RUTINAS = "rutinas/{perfilId}"
    const val RUTINA_FORM = "rutina_form/{perfilId}/{rutinaId}"

    fun seleccionPerfil(usuarioId: Long) = "seleccion_perfil/$usuarioId"
    fun miDia(perfilId: Long) = "mi_dia/$perfilId"
    fun inicioDia(perfilId: Long) = "inicio_dia/$perfilId"
    fun registrarEvento(perfilId: Long) = "registrar_evento/$perfilId"
    fun recomendacion(situacionId: Long) = "recomendacion/$situacionId"
    fun resumenDia(perfilId: Long) = "resumen_dia/$perfilId"
    fun progreso(perfilId: Long) = "progreso/$perfilId"
    fun rutinas(perfilId: Long) = "rutinas/$perfilId"
    fun rutinaForm(perfilId: Long, rutinaId: Long) = "rutina_form/$perfilId/$rutinaId"
}

@Composable
fun CenitNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN
    ) {
        composable(Rutas.LOGIN) {
            LoginScreen(
                onLoginExitoso = { usuarioId ->
                    navController.navigate(Rutas.seleccionPerfil(usuarioId)) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onIrACrearCuenta = {
                    navController.navigate(Rutas.REGISTRO)
                }
            )
        }

        composable(Rutas.REGISTRO) {
            RegisterScreen(
                onRegistroExitoso = { usuarioId ->
                    navController.navigate(Rutas.seleccionPerfil(usuarioId)) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onVolverALogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Rutas.SELECCION_PERFIL,
            arguments = listOf(navArgument("usuarioId") { type = NavType.LongType })
        ) {
            PerfilSelectionScreen(
                onPerfilSeleccionado = { perfilId ->
                    navController.navigate(Rutas.miDia(perfilId)) {
                        popUpTo(Rutas.SELECCION_PERFIL) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Rutas.MI_DIA,
            arguments = listOf(navArgument("perfilId") { type = NavType.LongType })
        ) { backStackEntry ->
            val perfilId = backStackEntry.arguments?.getLong("perfilId") ?: 0L
            MiDiaScreen(
                onComenzarSeguimiento = {
                    navController.navigate(Rutas.inicioDia(perfilId))
                },
                onRegistrarEvento = {
                    navController.navigate(Rutas.registrarEvento(perfilId))
                },
                onVerResumenDia = {
                    navController.navigate(Rutas.resumenDia(perfilId))
                },
                onVerProgreso = {
                    navController.navigate(Rutas.progreso(perfilId))
                },
                onVerRutinas = {
                    navController.navigate(Rutas.rutinas(perfilId))
                }
            )
        }

        composable(
            route = Rutas.INICIO_DIA,
            arguments = listOf(navArgument("perfilId") { type = NavType.LongType })
        ) {
            InicioDiaScreen(
                onGuardadoExitoso = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Rutas.REGISTRAR_EVENTO,
            arguments = listOf(navArgument("perfilId") { type = NavType.LongType })
        ) {
            RegistrarEventoScreen(
                onEventoGuardado = { situacionId ->
                    navController.navigate(Rutas.recomendacion(situacionId)) {
                        popUpTo(Rutas.REGISTRAR_EVENTO) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Rutas.RECOMENDACION,
            arguments = listOf(navArgument("situacionId") { type = NavType.LongType })
        ) {
            RecomendacionScreen(
                onContinuar = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Rutas.RESUMEN_DIA,
            arguments = listOf(navArgument("perfilId") { type = NavType.LongType })
        ) { backStackEntry ->
            val perfilId = backStackEntry.arguments?.getLong("perfilId") ?: 0L
            ResumenDiaScreen(
                onFinalizado = {
                    navController.popBackStack()
                },
                onRegistrarEvento = {
                    navController.navigate(Rutas.registrarEvento(perfilId))
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Rutas.PROGRESO,
            arguments = listOf(navArgument("perfilId") { type = NavType.LongType })
        ) {
            ProgresoScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Rutas.RUTINAS,
            arguments = listOf(navArgument("perfilId") { type = NavType.LongType })
        ) { backStackEntry ->
            val perfilId = backStackEntry.arguments?.getLong("perfilId") ?: 0L
            RutinasScreen(
                onVolver = {
                    navController.popBackStack()
                },
                onNuevaRutina = {
                    navController.navigate(Rutas.rutinaForm(perfilId, 0L))
                },
                onEditarRutina = { rutinaId ->
                    navController.navigate(Rutas.rutinaForm(perfilId, rutinaId))
                },
                onIrARecomendacion = { situacionId ->
                    navController.navigate(Rutas.recomendacion(situacionId))
                }
            )
        }

        composable(
            route = Rutas.RUTINA_FORM,
            arguments = listOf(
                navArgument("perfilId") { type = NavType.LongType },
                navArgument("rutinaId") { type = NavType.LongType }
            )
        ) {
            RutinaFormScreen(
                onTerminado = {
                    navController.popBackStack()
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}
