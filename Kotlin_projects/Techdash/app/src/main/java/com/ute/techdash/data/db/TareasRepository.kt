package com.ute.techdash.data.db

import kotlinx.coroutines.flow.Flow

class TareasRepository(private val dao: TareasDao) {

    // Flows públicos
    val todasLasTareas: Flow<List<TareaEntity>>  = dao.obtenerTodas()
    val tareasPendientes: Flow<List<TareaEntity>> = dao.obtenerPorEstado(false)
    val contadorPendientes: Flow<Int>             = dao.contarPendientes()

    fun buscar(query: String): Flow<List<TareaEntity>> = dao.buscar(query)

    // Operaciones suspendidas
    suspend fun agregar(titulo: String, descripcion: String = "", prioridad: Int = 1): Long =
        dao.insertar(TareaEntity(titulo = titulo, descripcion = descripcion, prioridad = prioridad))

    suspend fun toggleCompletada(tarea: TareaEntity) =
        dao.toggleCompletada(tarea.id, !tarea.completada)

    suspend fun actualizar(tarea: TareaEntity) = dao.actualizar(tarea)

    suspend fun eliminar(tarea: TareaEntity) = dao.eliminar(tarea)

    suspend fun eliminarCompletadas() = dao.eliminarCompletadas()
}
