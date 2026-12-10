package com.ute.techdash.ui.ajustes

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ute.techdash.utils.PreferenciasRepository
import kotlinx.coroutines.launch

class AjustesViewModel(
    private val repositorio: PreferenciasRepository
) : ViewModel() {

    val modoOscuro    by lazy { repositorio.modoOscuro }
    val nombreUsuario by lazy { repositorio.nombreUsuario }
    val tamanioFuente by lazy { repositorio.tamanioFuente }

    fun toggleModoOscuro(activo: Boolean) {
        viewModelScope.launch { repositorio.setModoOscuro(activo) }
    }

    fun actualizarNombre(nombre: String) {
        viewModelScope.launch { repositorio.setNombreUsuario(nombre) }
    }

    fun actualizarFuente(tamano: Int) {
        viewModelScope.launch { repositorio.setTamanioFuente(tamano) }
    }

    fun cerrarSesion() {
        viewModelScope.launch { repositorio.cerrarSesion() }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AjustesViewModel(PreferenciasRepository(context)) as T
        }
    }
}
