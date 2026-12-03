package com.example.smartparkguarita.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.smartparkguarita.domain.TipoVeiculo

@Entity(tableName = "servidor", indices = [Index(value = ["matricula"], unique = true)])
data class Servidor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val matricula: String,
    /** Cadastro criado pelo porteiro para liberar um servidor que não estava cadastrado. */
    val temporario: Boolean = false
)

@Entity(
    tableName = "veiculo",
    foreignKeys = [
        ForeignKey(
            entity = Servidor::class,
            parentColumns = ["id"],
            childColumns = ["servidorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["placa"], unique = true), Index(value = ["servidorId"])]
)
data class Veiculo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placa: String,
    val tipo: TipoVeiculo = TipoVeiculo.CARRO,
    val modelo: String,
    val cor: String,
    val servidorId: Long
)

/** Autorização para um veículo entrar no dia. Soma-se ao veículo cadastrado, não o substitui. */
@Entity(
    tableName = "troca_temporaria",
    foreignKeys = [
        ForeignKey(
            entity = Servidor::class,
            parentColumns = ["id"],
            childColumns = ["servidorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["servidorId"]), Index(value = ["placa"])]
)
data class TrocaTemporaria(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val servidorId: Long,
    val placa: String,
    val tipo: TipoVeiculo = TipoVeiculo.CARRO,
    val modelo: String,
    val cor: String,
    val motivo: String,
    /** Início da validade, em milissegundos desde 1970. */
    val inicio: Long,
    /** Fim da validade (23h59 do mesmo dia), em milissegundos desde 1970. */
    val fim: Long
)

@Entity(tableName = "registro_acesso", indices = [Index(value = ["placa"])])
data class RegistroAcesso(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placa: String,
    val entrada: Long,
    /** Nula enquanto o veículo está dentro do câmpus. */
    val saida: Long? = null,
    val porteiro: String
)

@Entity(tableName = "porteiro", indices = [Index(value = ["login"], unique = true)])
data class Porteiro(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val login: String,
    val sal: String,
    val senhaHash: String
)

/** Veículo não autorizado que não era de servidor: o porteiro aciona o superior e a ocorrência fica registrada. */
@Entity(tableName = "ocorrencia", indices = [Index(value = ["placa"])])
data class Ocorrencia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placa: String,
    val instante: Long,
    val porteiro: String,
    val descricao: String
)
