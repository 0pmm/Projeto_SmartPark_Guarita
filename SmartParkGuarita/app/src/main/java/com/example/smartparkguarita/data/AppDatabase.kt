package com.example.smartparkguarita.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.smartparkguarita.data.dao.OcorrenciaDao
import com.example.smartparkguarita.data.dao.PorteiroDao
import com.example.smartparkguarita.data.dao.RegistroAcessoDao
import com.example.smartparkguarita.data.dao.ServidorDao
import com.example.smartparkguarita.data.dao.TrocaTemporariaDao
import com.example.smartparkguarita.data.dao.VeiculoDao
import com.example.smartparkguarita.data.entity.Ocorrencia
import com.example.smartparkguarita.data.entity.Porteiro
import com.example.smartparkguarita.data.entity.RegistroAcesso
import com.example.smartparkguarita.data.entity.Servidor
import com.example.smartparkguarita.data.entity.TrocaTemporaria
import com.example.smartparkguarita.data.entity.Veiculo

@Database(
    entities = [
        Servidor::class, Veiculo::class, TrocaTemporaria::class,
        RegistroAcesso::class, Porteiro::class, Ocorrencia::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun servidorDao(): ServidorDao
    abstract fun veiculoDao(): VeiculoDao
    abstract fun trocaTemporariaDao(): TrocaTemporariaDao
    abstract fun registroAcessoDao(): RegistroAcessoDao
    abstract fun porteiroDao(): PorteiroDao
    abstract fun ocorrenciaDao(): OcorrenciaDao

    companion object {
        /** O app ainda não está em produção: ao mudar o esquema, o banco antigo (só com dados de teste) é recriado. */
        fun criar(contexto: Context): AppDatabase =
            Room.databaseBuilder(contexto.applicationContext, AppDatabase::class.java, "smartpark.db")
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
