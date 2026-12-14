package com.ute.techdash.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TareasDao {

    // Flow — la UI se actualiza sola cuando cambian los datos
    @Query("SELECT * FROM tareas ORDER BY prioridad DESC, creadaEn DESC")
    fun obtenerTodas(): Flow<List<TareaEntity>>

    @Query("SELECT * FROM tareas WHERE completada = :completada ORDER BY prioridad DESC")
    fun obtenerPorEstado(completada: Boolean): Flow<List<TareaEntity>>

    @Query("SELECT * FROM tareas WHERE titulo LIKE '%' || :busqueda || '%'")
    fun buscar(busqueda: String): Flow<List<TareaEntity>>

    @Query("SELECT COUNT(*) FROM tareas WHERE completada = 0")
    fun contarPendientes(): Flow<Int>

    // Suspend — operación puntual
    @Query("SELECT * FROM tareas WHERE id = :id")
    suspend fun obtenerPorId(id: Int): TareaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(tarea: TareaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(tareas: List<TareaEntity>)

    @Update
    suspend fun actualizar(tarea: TareaEntity)

    @Query("UPDATE tareas SET completada = :completada WHERE id = :id")
    suspend fun toggleCompletada(id: Int, completada: Boolean)

    @Delete
    suspend fun eliminar(tarea: TareaEntity)

    @Query("DELETE FROM tareas WHERE completada = 1")
    suspend fun eliminarCompletadas()

    @Query("DELETE FROM tareas")
    suspend fun eliminarTodas()
}
