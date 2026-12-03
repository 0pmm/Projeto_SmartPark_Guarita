package com.example.smartparkguarita.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.smartparkguarita.data.entity.Ocorrencia
import com.example.smartparkguarita.data.entity.RegistroAcesso
import com.example.smartparkguarita.data.entity.Servidor
import com.example.smartparkguarita.data.entity.TrocaTemporaria
import com.example.smartparkguarita.data.entity.Usuario
import com.example.smartparkguarita.data.entity.Veiculo
import kotlinx.coroutines.flow.Flow

@Dao
interface ServidorDao {
    @Insert
    suspend fun inserir(servidor: Servidor): Long

    @Update
    suspend fun atualizar(servidor: Servidor)

    @Delete
    suspend fun excluir(servidor: Servidor)

    @Query("SELECT * FROM servidor ORDER BY nome")
    fun todos(): Flow<List<Servidor>>

    @Query("SELECT * FROM servidor WHERE id = :id")
    suspend fun buscar(id: Long): Servidor?

    @Query("SELECT * FROM servidor WHERE matricula = :matricula LIMIT 1")
    suspend fun buscarPorMatricula(matricula: String): Servidor?
}

@Dao
interface VeiculoDao {
    @Insert
    suspend fun inserir(veiculo: Veiculo): Long

    @Update
    suspend fun atualizar(veiculo: Veiculo)

    @Delete
    suspend fun excluir(veiculo: Veiculo)

    @Query("SELECT * FROM veiculo ORDER BY placa")
    fun todos(): Flow<List<Veiculo>>

    @Query("SELECT * FROM veiculo WHERE placa = :placa LIMIT 1")
    suspend fun buscarPorPlaca(placa: String): Veiculo?
}

@Dao
interface TrocaTemporariaDao {
    @Insert
    suspend fun inserir(troca: TrocaTemporaria): Long

    @Delete
    suspend fun excluir(troca: TrocaTemporaria)

    @Query("SELECT * FROM troca_temporaria ORDER BY inicio DESC")
    fun todas(): Flow<List<TrocaTemporaria>>

    @Query("SELECT * FROM troca_temporaria WHERE servidorId = :servidorId ORDER BY inicio DESC")
    fun porServidor(servidorId: Long): Flow<List<TrocaTemporaria>>

    /** Troca cuja validade inclui o instante [agora]. */
    @Query(
        "SELECT * FROM troca_temporaria " +
            "WHERE placa = :placa AND inicio <= :agora AND fim >= :agora " +
            "ORDER BY fim DESC LIMIT 1"
    )
    suspend fun validaPara(placa: String, agora: Long): TrocaTemporaria?

    @Query("DELETE FROM troca_temporaria WHERE fim < :limite")
    suspend fun excluirAnterioresA(limite: Long)
}

@Dao
interface RegistroAcessoDao {
    @Insert
    suspend fun inserir(registro: RegistroAcesso): Long

    @Update
    suspend fun atualizar(registro: RegistroAcesso)

    @Query("SELECT * FROM registro_acesso WHERE placa = :placa AND saida IS NULL LIMIT 1")
    suspend fun buscarAberto(placa: String): RegistroAcesso?

    @Query("SELECT * FROM registro_acesso WHERE saida IS NULL ORDER BY entrada DESC")
    fun presentes(): Flow<List<RegistroAcesso>>

    @Query("SELECT * FROM registro_acesso ORDER BY entrada DESC")
    fun todos(): Flow<List<RegistroAcesso>>

    @Query("DELETE FROM registro_acesso WHERE entrada < :limite")
    suspend fun excluirAnterioresA(limite: Long)
}

@Dao
interface UsuarioDao {
    @Insert
    suspend fun inserir(usuario: Usuario): Long

    @Update
    suspend fun atualizar(usuario: Usuario)

    @Delete
    suspend fun excluir(usuario: Usuario)

    @Query("SELECT * FROM usuario ORDER BY nome")
    fun todos(): Flow<List<Usuario>>

    @Query("SELECT * FROM usuario WHERE id = :id")
    suspend fun buscar(id: Long): Usuario?

    @Query("SELECT * FROM usuario WHERE login = :login LIMIT 1")
    suspend fun buscarPorLogin(login: String): Usuario?

    @Query("SELECT COUNT(*) FROM usuario")
    suspend fun quantidade(): Int

    @Query("SELECT COUNT(*) FROM usuario WHERE perfil = 'ADMINISTRADOR'")
    suspend fun quantidadeDeAdministradores(): Int
}

@Dao
interface OcorrenciaDao {
    @Insert
    suspend fun inserir(ocorrencia: Ocorrencia): Long

    @Query("SELECT * FROM ocorrencia ORDER BY instante DESC")
    fun todas(): Flow<List<Ocorrencia>>

    @Query("DELETE FROM ocorrencia WHERE instante < :limite")
    suspend fun excluirAnterioresA(limite: Long)
}
