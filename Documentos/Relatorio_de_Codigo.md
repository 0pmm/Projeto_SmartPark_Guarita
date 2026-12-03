# Relatório de Código

**SPG - SmartPark Guarita**
Projeto final de Programação de Dispositivos Móveis (PDIM), BCC, IFSP, 2026-2.

Este relatório conta, em etapas, como o aplicativo foi construído. Cada etapa tem o código, um teste sugerido, "O que aconteceu?" e o lugar do print. Os trechos de código são copiados dos arquivos do projeto.

**Repositório:** github.com/0pmm/Projeto_SmartPark_Guarita (pasta `SmartParkGuarita/`)
**Ferramentas:** Android Studio, Kotlin, Jetpack Compose e Room.

**Como o relatório marca o resultado:** onde houve teste automático, "O que aconteceu?" diz o resultado real da execução de 03/12/2026 (78 testes, 0 falhas). Onde o resultado é visual, ele diz o que a tela deve mostrar, e o print do tablet confirma. Os prints ficam em `Documentos/evidencias/`, com o nome do passo do roteiro de `Testes_de_Aceitacao.md` (por exemplo `M03.png`).

## Estrutura do projeto

```
SmartParkGuarita/app/src/main/java/com/example/smartparkguarita
├── domain      enums, placa, validade, senha e resultados
├── data        entidades, DAOs, banco (Room) e repositório
├── viewmodel   estado das telas
└── ui          telas em Jetpack Compose e navegação
```

---

## Etapa 1: criar o projeto e as dependências

Projeto criado no Android Studio com o modelo Empty Activity (Compose), em Kotlin, com SDK mínimo API 26. Depois foram acrescentados o Room (com KSP, que gera o código do banco), a navegação e o ViewModel para Compose.

**Arquivo:** `SmartParkGuarita/gradle/libs.versions.toml` (versões)

```toml
[versions]
agp = "9.5.2"
coreKtx = "1.10.1"
junit = "4.13.2"
junitVersion = "1.1.5"
espressoCore = "3.5.1"
lifecycleRuntimeKtx = "2.11.1"
lifecycleViewmodelCompose = "2.11.1"
activityCompose = "1.8.0"
kotlin = "2.2.10"
composeBom = "2026.02.01"
room = "2.8.5"
ksp = "2.3.14"
navigationCompose = "2.10.2"
robolectric = "4.18.1"
coroutinesTest = "1.10.2"
androidxTestCore = "1.7.0"
```

**Arquivo:** `SmartParkGuarita/app/build.gradle.kts` (dependências)

```kotlin
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.test.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

**Teste sugerido:** abrir o projeto no Android Studio e esperar o Gradle sincronizar; depois rodar o app.

**O que aconteceu?** O Gradle sincronizou sem erro e o app abriu com a tela de exemplo do Compose. O build pelo terminal (`./gradlew :app:assembleDebug`) termina com `BUILD SUCCESSFUL` e sem avisos do compilador.

**Print:** Tela de login do aplicativo no tablet: `Documentos/evidencias/M01.png`.

---

## Etapa 2: o domínio (regras que não dependem de tela nem de banco)

Três objetos pequenos concentram regras que o professor definiu ou que a LGPD pede: a validação da placa, os prazos (troca só para o dia e histórico de 2 anos) e a proteção da senha do porteiro.

**Arquivo:** `domain/Dominio.kt`

```kotlin
/** Validação e normalização de placas (formato antigo ABC1234 e Mercosul ABC1D23). */
object Placa {
    private val padrao = Regex("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$")

    fun normalizar(texto: String): String = texto.uppercase().filter { it.isLetterOrDigit() }

    fun valida(texto: String): Boolean = padrao.matches(normalizar(texto))
}
```

```kotlin
/** Prazos do sistema: a troca temporária vale só para o dia, e o histórico é guardado por 2 anos. */
object Validade {
    fun fimDoDia(agora: Long, zona: ZoneId = ZoneId.systemDefault()): Long =
        Instant.ofEpochMilli(agora).atZone(zona).toLocalDate()
            .atTime(23, 59, 59).atZone(zona).toInstant().toEpochMilli()

    fun limiteDoHistorico(agora: Long, zona: ZoneId = ZoneId.systemDefault()): Long =
        Instant.ofEpochMilli(agora).atZone(zona).minusYears(2).toInstant().toEpochMilli()
}
```

```kotlin
/** Senhas dos usuários: guardadas como hash SHA-256 com um sal aleatório, nunca em texto. */
object Senha {
    private val aleatorio = SecureRandom()

    fun novoSal(): String {
        val bytes = ByteArray(16)
        aleatorio.nextBytes(bytes)
        return bytes.paraHexadecimal()
    }

    fun calcular(senha: String, sal: String): String =
        MessageDigest.getInstance("SHA-256").digest((sal + senha).toByteArray(Charsets.UTF_8)).paraHexadecimal()

    fun confere(senha: String, sal: String, hash: String): Boolean = calcular(senha, sal) == hash

    private fun ByteArray.paraHexadecimal(): String = joinToString("") { "%02x".format(it) }
}
```

**Teste sugerido:** rodar os testes unitários do domínio.

```
./gradlew :app:testDebugUnitTest --tests "*PlacaTest" --tests "*ValidadeTest" --tests "*SenhaTest"
```

**O que aconteceu?** Os 12 testes (placa, validade e senha) passaram. Por exemplo, `BRA2E19` e `abc-1234` são placas válidas, `12` não é; a troca termina às 23h59 do mesmo dia; e a senha `1234` confere com o hash, mas `4321` não, e o hash não contém a senha.

**Print:** O relatório do Gradle fica em `SmartParkGuarita/app/build/reports/tests/testDebugUnitTest/index.html`.

---

## Etapa 3: as entidades do banco (Room)

Cada tabela é uma `data class` anotada com `@Entity`. A placa do veículo e a matrícula do servidor são únicas, e excluir um servidor exclui, em cascata, os veículos e as trocas dele. O veículo tem o tipo carro ou moto, como o professor pediu.

**Arquivo:** `data/entity/Entidades.kt`

```kotlin
@Entity(tableName = "servidor", indices = [Index(value = ["matricula"], unique = true)])
data class Servidor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val matricula: String,
    /** Cadastro criado pelo porteiro para liberar um servidor que não estava cadastrado. */
    val temporario: Boolean = false
)
```

```kotlin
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
```

**Teste sugerido:** rodar os testes de aceitação do cadastro de servidores e veículos.

```
./gradlew :app:testDebugUnitTest --tests "*AceitacaoTest.us05*" --tests "*AceitacaoTest.us06*"
```

**O que aconteceu?** Os testes passaram: matrícula repetida e placa repetida são recusadas, a moto fica com o tipo Moto, e excluir um servidor exclui também os veículos dele.

**Print:** `Documentos/evidencias/M16.png` (Veículos com carro e moto).

---

## Etapa 4: os DAOs e o banco

O DAO diz como ler e gravar. A consulta `validaPara` devolve a troca temporária que vale no instante informado. O `AppDatabase` junta as entidades e os DAOs.

**Arquivo:** `data/dao/Daos.kt`

```kotlin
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
}
```

**Arquivo:** `data/AppDatabase.kt`

```kotlin
@Database(
    entities = [
        Servidor::class, Veiculo::class, TrocaTemporaria::class,
        RegistroAcesso::class, Usuario::class, Ocorrencia::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun servidorDao(): ServidorDao
    abstract fun veiculoDao(): VeiculoDao
    abstract fun trocaTemporariaDao(): TrocaTemporariaDao
    abstract fun registroAcessoDao(): RegistroAcessoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun ocorrenciaDao(): OcorrenciaDao

    companion object {
        /** O app ainda não está em produção: ao mudar o esquema, o banco antigo (só com dados de teste) é recriado. */
        fun criar(contexto: Context): AppDatabase =
            Room.databaseBuilder(contexto.applicationContext, AppDatabase::class.java, "smartpark.db")
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
```

**Teste sugerido:** rodar os testes de aceitação da troca temporária.

```
./gradlew :app:testDebugUnitTest --tests "*AceitacaoTest.us07*"
```

**O que aconteceu?** Os testes passaram: a troca registrada vale até 23h59 do mesmo dia, o motivo é obrigatório, ela expira no dia seguinte e, ao excluir a troca, a placa volta a não autorizada. Os testes usam o banco em memória, com os mesmos DAOs do app.

**Print:** `Documentos/evidencias/E13-trocas.png` (Trocas temporárias do administrador).

---

## Etapa 5: o repositório com as regras do estacionamento

É a camada que decide. A consulta de placa segue a regra do cliente: vale a troca do dia; senão, o veículo cadastrado; senão, não é autorizada. A troca soma-se ao veículo cadastrado, e não o substitui. A entrada só é registrada se a placa está autorizada e o veículo não está dentro.

**Arquivo:** `data/SmartParkRepository.kt`

```kotlin
    /**
     * Regra de autorização: vale a troca temporária do dia; senão, vale o veículo cadastrado;
     * senão, a placa não é autorizada. A troca soma-se ao veículo cadastrado, não o substitui.
     */
    suspend fun consultarPlaca(textoPlaca: String, agora: Long = System.currentTimeMillis()): ResultadoConsulta {
        if (!Placa.valida(textoPlaca)) return ResultadoConsulta.PlacaInvalida
        val placa = Placa.normalizar(textoPlaca)

        val troca = trocaDao.validaPara(placa, agora)
        if (troca != null) {
            val nome = servidorDao.buscar(troca.servidorId)?.nome ?: "Servidor"
            return ResultadoConsulta.AutorizadoTroca(placa, nome, troca.fim)
        }

        val veiculo = veiculoDao.buscarPorPlaca(placa)
        if (veiculo != null) {
            val nome = servidorDao.buscar(veiculo.servidorId)?.nome ?: "Servidor"
            return ResultadoConsulta.Autorizado(placa, nome, veiculo.modelo)
        }

        return ResultadoConsulta.NaoAutorizado(placa)
    }
```

```kotlin
    suspend fun registrarEntrada(
        textoPlaca: String,
        porteiro: String,
        agora: Long = System.currentTimeMillis()
    ): ResultadoOperacao {
        val placa = when (val consulta = consultarPlaca(textoPlaca, agora)) {
            is ResultadoConsulta.Autorizado -> consulta.placa
            is ResultadoConsulta.AutorizadoTroca -> consulta.placa
            is ResultadoConsulta.NaoAutorizado -> return ResultadoOperacao.Erro("Veículo não autorizado: entrada não registrada")
            ResultadoConsulta.PlacaInvalida -> return ResultadoOperacao.Erro("Placa inválida")
        }
        if (registroDao.buscarAberto(placa) != null) {
            return ResultadoOperacao.Erro("O veículo $placa já está dentro do câmpus")
        }
        registroDao.inserir(RegistroAcesso(placa = placa, entrada = agora, porteiro = porteiro))
        return ResultadoOperacao.Sucesso("Entrada registrada: $placa")
    }
```

**Teste sugerido:** rodar os testes de aceitação da consulta, da entrada e da saída.

```
./gradlew :app:testDebugUnitTest --tests "*AceitacaoTest.us01*" --tests "*AceitacaoTest.us02*" --tests "*AceitacaoTest.us03*"
```

**O que aconteceu?** Os 12 testes passaram. Um veículo cadastrado é autorizado com o nome do servidor; a moto também; `AAA0000` não é autorizada; a troca do dia autoriza a placa e o veículo cadastrado continua autorizado; a troca vencida volta a não autorizada; a entrada duplicada e a saída sem entrada são barradas.

**Print:** `Documentos/evidencias/M03.png` (consulta de `ABC1D23` no tablet).

---

## Etapa 6: liberar o servidor e acionar o superior

Resposta do professor à pergunta sobre a placa não autorizada: se é servidor, ele precisa de um cadastro, nem que seja temporário, e é liberado; caso contrário, o porteiro aciona o superior. A liberação roda em uma transação: cria o cadastro temporário (se a matrícula é nova), registra a troca do dia e registra a entrada. Ou tudo acontece, ou nada.

**Arquivo:** `data/SmartParkRepository.kt`

```kotlin
    /**
     * Placa não autorizada de um servidor: o porteiro faz um cadastro temporário dele (se a matrícula
     * ainda não existe), registra a autorização do dia para o veículo e já registra a entrada.
     */
    suspend fun liberarServidor(
        textoPlaca: String, nome: String, matricula: String, tipo: TipoVeiculo,
        modelo: String, cor: String, motivo: String, porteiro: String,
        agora: Long = System.currentTimeMillis()
    ): ResultadoOperacao {
        if (nome.isBlank()) return ResultadoOperacao.Erro("Informe o nome do servidor")
        if (matricula.isBlank()) return ResultadoOperacao.Erro("Informe a matrícula")
        validarVeiculoDaTroca(textoPlaca, modelo, cor, motivo)?.let { return ResultadoOperacao.Erro(it) }
        return db.withTransaction {
            val existente = servidorDao.buscarPorMatricula(matricula.trim())
            val servidorId = existente?.id
                ?: servidorDao.inserir(Servidor(nome = nome.trim(), matricula = matricula.trim(), temporario = true))
            inserirTroca(servidorId, textoPlaca, tipo, modelo, cor, motivo, agora)
            registrarEntrada(textoPlaca, porteiro, agora)
        }
    }
```

```kotlin
    /** Placa não autorizada que não é de servidor: registra a ocorrência e o porteiro aciona o superior. */
    suspend fun acionarSuperior(
        textoPlaca: String,
        porteiro: String,
        agora: Long = System.currentTimeMillis()
    ): ResultadoOperacao {
        if (!Placa.valida(textoPlaca)) return ResultadoOperacao.Erro("Placa inválida")
        val placa = Placa.normalizar(textoPlaca)
        ocorrenciaDao.inserir(
            Ocorrencia(
                placa = placa, instante = agora, porteiro = porteiro,
                descricao = "Veículo não autorizado e sem vínculo com servidor. Superior acionado."
            )
        )
        return ResultadoOperacao.Sucesso("Ocorrência registrada para $placa. Acione o seu superior.")
    }
```

**Teste sugerido:** rodar os testes das histórias US15 e US16.

```
./gradlew :app:testDebugUnitTest --tests "*AceitacaoTest.us15*" --tests "*AceitacaoTest.us16*"
```

**O que aconteceu?** Os 6 testes passaram: liberar um servidor novo registra a entrada e cria um cadastro marcado como temporário; uma matrícula que já existe é reaproveitada; com campo vazio nada é registrado; a autorização vale só hoje; e acionar o superior grava a ocorrência sem registrar entrada.

**Print:** `Documentos/evidencias/M09-formulario.png` (Liberar servidor) e `Documentos/evidencias/M19.png` (Ocorrências).

---

## Etapa 7: o ViewModel do porteiro

O ViewModel guarda o estado da tela do porteiro e chama o repositório. O botão de registrar entrada só fica ativo depois de uma consulta que autorizou o veículo.

**Arquivo:** `viewmodel/PorteiroViewModel.kt`

```kotlin
data class PorteiroUiState(
    val placa: String = "",
    val resultado: ResultadoConsulta? = null,
    val mensagem: String? = null,
    val mensagemEhErro: Boolean = false,
    val erroLiberacao: String? = null
) {
    /** A entrada só pode ser registrada depois de uma consulta que autorizou o veículo. */
    val podeRegistrarEntrada: Boolean
        get() = resultado is ResultadoConsulta.Autorizado || resultado is ResultadoConsulta.AutorizadoTroca

    val naoAutorizado: Boolean
        get() = resultado is ResultadoConsulta.NaoAutorizado

    val podeConsultar: Boolean
        get() = placa.isNotBlank()
}
```

```kotlin
    fun consultar() {
        viewModelScope.launch {
            val resultado = repositorio.consultarPlaca(_estado.value.placa)
            _estado.update { it.copy(resultado = resultado, mensagem = null) }
        }
    }
```

```kotlin
    fun registrarEntrada() {
        viewModelScope.launch {
            aplicar(repositorio.registrarEntrada(_estado.value.placa, nomePorteiro))
        }
    }
```

**Teste sugerido:** no tablet, consultar `AAA0000` e ver que o botão "Registrar entrada" fica desativado; consultar `ABC1D23` e ver que ele ativa.

**O que aconteceu?** Com a placa desconhecida, o cartão fica vermelho, o botão de entrada fica desativado e aparecem as opções de liberar o servidor ou acionar o superior. Com a placa cadastrada, o cartão fica verde e o botão ativa. Conferido no tablet (M03, M04 e M06).

**Print:** `Documentos/evidencias/M04.png` (placa desconhecida) e `Documentos/evidencias/M03.png` (placa cadastrada).

---

## Etapa 8: login e perfis

O professor respondeu que, se o porteiro usa o app, é obrigatório ele se credenciar. A equipe estendeu o login a todos os perfis: o ViewModel confere o login e a senha no repositório (que compara o hash), guarda o usuário na sessão e devolve a conta, e o perfil dela decide a tela que abre. Cada entrada e cada saída registrada leva o nome do porteiro que a registrou.

**Arquivo:** `viewmodel/LoginViewModel.kt`

```kotlin
    fun entrar(aoConcluir: (Usuario) -> Unit) {
        if (!_estado.value.podeEntrar) return
        viewModelScope.launch {
            val usuario = repositorio.entrar(_estado.value.login, _estado.value.senha)
            if (usuario == null) {
                _estado.update { it.copy(senha = "", erro = "Login ou senha incorretos") }
            } else {
                sessao.entrar(usuario)
                _estado.value = LoginUiState()
                aoConcluir(usuario)
            }
        }
    }
```

**Arquivo:** `ui/LoginScreen.kt`

```kotlin
/** US13: tela inicial. Todos entram com login e senha, e o perfil da conta decide o que abre. */
@Composable
fun LoginScreen(
    aoEntrar: (Usuario) -> Unit,
    viewModel: LoginViewModel = viewModel<LoginViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val estado by viewModel.estado.collectAsState()
    var mostrarSenha by remember { mutableStateOf(false) }
    val entrar = { viewModel.entrar(aoEntrar) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, Color(0xFF0B4F4A)))
            )
            .imePadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 460.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.onPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "P",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                "SmartPark Guarita",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                "Controle do estacionamento do câmpus",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Entrar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    CampoTexto(estado.login, viewModel::aoMudarLogin, "Login")
                    CampoSenha(
                        estado.senha, viewModel::aoMudarSenha, "Senha",
                        aoConfirmar = { entrar() }, visivel = mostrarSenha
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { mostrarSenha = !mostrarSenha }) {
                            Text(if (mostrarSenha) "Ocultar senha" else "Mostrar senha")
                        }
                    }
                    estado.erro?.let { AvisoTexto(Aviso(it, erro = true)) }
                    Button(
                        onClick = { entrar() },
                        enabled = estado.podeEntrar,
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("Entrar", fontSize = 18.sp)
                    }
                }
            }
            Text(
                "IFSP · Programação de Dispositivos Móveis · 2026-2",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
```

**Teste sugerido:** rodar os testes da história US13 e, no tablet, entrar com `porteiro`, `professor` e `admin`, e ver que cada um abre o seu perfil; depois, tentar uma senha errada.

```
./gradlew :app:testDebugUnitTest --tests "*AceitacaoTest.us13*"
```

**O que aconteceu?** Os 6 testes passaram: o login correto entra, a senha errada é recusada, maiúsculas no login não atrapalham, o registro leva o nome do porteiro logado, o administrador entra como administrador e o servidor entra vinculado ao seu cadastro. No tablet, a senha errada mostra o aviso vermelho "Login ou senha incorretos". Conferido no tablet (M01 e M02).

**Print:** `Documentos/evidencias/M01.png` (login com erro) e `Documentos/evidencias/M02.png` (porteiro logado).

---

## Etapa 9: a navegação entre as telas

A navegação usa o Navigation Compose e começa na tela de login. Ao entrar, a tela de login sai da pilha e o app abre a tela do perfil da conta: porteiro, administrador ou servidor.

**Arquivo:** `ui/SmartParkNavHost.kt`

```kotlin
        composable(Rotas.LOGIN) {
            LoginScreen(
                aoEntrar = { usuario ->
                    val destino = when (usuario.perfil) {
                        Perfil.PORTEIRO -> Rotas.PORTEIRO
                        Perfil.ADMINISTRADOR -> Rotas.ADMINISTRADOR
                        Perfil.SERVIDOR -> Rotas.servidorHome(usuario.servidorId ?: 0L)
                    }
                    navegacao.navigate(destino) { popUpTo(Rotas.LOGIN) { inclusive = true } }
                }
            )
        }
```

**Teste sugerido:** no tablet, entrar como `porteiro` e tocar em Sair: deve voltar ao login.

**O que aconteceu?** O botão Sair encerra a sessão e volta ao login, e o próximo usuário não herda o perfil anterior. Conferido no tablet (M11 e M14).

**Print:** `Documentos/evidencias/M11.png` (servidor logado depois do Sair).

---

## Etapa 10: as telas do porteiro

O resultado da consulta aparece em um cartão: verde quando o veículo está autorizado (por cadastro ou por troca) e vermelho quando não está ou a placa é inválida.

**Arquivo:** `ui/PorteiroScreen.kt`

```kotlin
@Composable
private fun CartaoResultado(resultado: ResultadoConsulta) {
    val (titulo, detalhe, autorizado) = when (resultado) {
        is ResultadoConsulta.Autorizado ->
            Triple("AUTORIZADO", "${resultado.servidor} - ${resultado.modelo}", true)
        is ResultadoConsulta.AutorizadoTroca ->
            Triple(
                "AUTORIZADO - TROCA TEMPORÁRIA",
                "${resultado.servidor}. Válida até ${formatarDataHora(resultado.validoAte)}",
                true
            )
        is ResultadoConsulta.NaoAutorizado ->
            Triple("NÃO AUTORIZADO", "A placa ${resultado.placa} não consta no cadastro", false)
        ResultadoConsulta.PlacaInvalida ->
            Triple("PLACA INVÁLIDA", "Use o formato ABC1234 ou ABC1D23", false)
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (autorizado) SucessoFundo else ErroFundo,
            contentColor = if (autorizado) SucessoTexto else ErroTexto
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            IconeResultado(autorizado = autorizado, cor = if (autorizado) SucessoTexto else ErroTexto)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(detalhe, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
```

**Teste sugerido:** no tablet, consultar `ABC1D23`, `MTO1A23`, `AAA0000` e `12`.

**O que aconteceu?** `ABC1D23` e `MTO1A23` mostram "AUTORIZADO" em verde; `AAA0000` mostra "NÃO AUTORIZADO" em vermelho; `12` mostra "PLACA INVÁLIDA". Conferido no tablet (M03, M04 e E02).

**Print:** `Documentos/evidencias/M03.png` (autorizado), `Documentos/evidencias/M04.png` (não autorizado) e `Documentos/evidencias/E02.png` (placa inválida).

---

## Etapa 11: as telas do administrador e do servidor

O administrador cadastra servidores, veículos (carros e motos), trocas temporárias e usuários, e vê as ocorrências e o painel. O servidor registra a troca do dia, que vale direto, e acompanha os registros. As telas de cadastro compartilham componentes, como o cartão de troca, que mostra se ela está ativa ou expirada.

**Arquivo:** `ui/TrocasScreen.kt`

```kotlin
/** Dados de uma troca temporária, usado na lista do administrador e na do servidor. */
@Composable
fun CartaoTroca(
    troca: TrocaTemporaria,
    nomeServidor: String?,
    modifier: Modifier = Modifier,
    acoes: (@Composable RowScope.() -> Unit)? = null
) {
    val situacao = SituacaoTroca.de(troca.fim, System.currentTimeMillis())
    CartaoItem(
        avatar = troca.tipo.rotulo,
        titulo = troca.placa,
        modifier = modifier,
        linhas = listOfNotNull(
            "${troca.tipo.rotulo}: ${troca.modelo}, ${troca.cor}",
            nomeServidor?.let { "Servidor: $it" },
            "Motivo: ${troca.motivo}",
            "Válida até ${formatarDataHora(troca.fim)}"
        ),
        destaque = { EtiquetaSituacao(situacao) },
        acoes = acoes
    )
}
```

**Teste sugerido:** no tablet, entrar como `professor`, registrar a placa `BRA2E19` e, depois, entrar como `porteiro` e consultá-la.

**O que aconteceu?** O registro aparece na lista do servidor com a etiqueta "Ativa" e a validade até 23h59; no perfil Porteiro, `BRA2E19` mostra "AUTORIZADO - TROCA TEMPORÁRIA", sem passar por aprovação. Conferido no tablet (M12 e M13).

**Print:** `Documentos/evidencias/M12.png` (lista do servidor) e `Documentos/evidencias/M13.png` (consulta do porteiro).

---

## Etapa 12: o painel de ocupação por turno

O painel mostra quantos veículos estão no estacionamento e as entradas e saídas de cada turno. O agrupamento por turno é feito com coleções (`map` e `count`) sobre os registros.

**Arquivo:** `data/SmartParkRepository.kt`

```kotlin
    fun movimentoPorTurno(): Flow<List<MovimentoTurno>> = registroDao.todos().map { registros ->
        Turno.entries.map { turno ->
            MovimentoTurno(
                turno = turno,
                entradas = registros.count { Turno.deInstante(it.entrada) == turno },
                saidas = registros.count { it.saida != null && Turno.deInstante(it.saida) == turno }
            )
        }
    }
```

**Teste sugerido:** rodar os testes das histórias US11 e US12.

```
./gradlew :app:testDebugUnitTest --tests "*AceitacaoTest.us11*" --tests "*AceitacaoTest.us12*"
```

**O que aconteceu?** Os 4 testes passaram: a ocupação conta só quem não saiu, vale 0 sem registros, e entradas às 8h, 14h e 20h caem uma em cada turno. Os horários dos turnos (manhã 6h a 12h, tarde 12h a 18h, noite 18h a 6h) são uma suposição da equipe.

**Print:** `Documentos/evidencias/M20.png`.

---

## Etapa 13: os testes de aceitação

Cada caso das tabelas de `Historias_de_Usuario.md` virou um teste automático, que roda no computador com o banco Room em memória e os dados fictícios de exemplo. O nome do teste leva o número da história e do caso, por exemplo `us01_n04`.

**Arquivo:** `SmartParkGuarita/app/src/test/java/com/example/smartparkguarita/aceitacao/AceitacaoTest.kt`

```kotlin
    @Before
    fun preparar() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SmartParkRepository(db)
        repo.popularDadosDeExemplo()
    }
```

```kotlin
    @Test
    fun us01_n05_trocaSomaSeAoVeiculoCadastrado() = runBlocking {
        registrarTroca()
        assertTrue(repo.consultarPlaca("BRA2E19", agora) is ResultadoConsulta.AutorizadoTroca)
        assertTrue(repo.consultarPlaca("ABC1D23", agora) is ResultadoConsulta.Autorizado)
    }
```

```kotlin
    @Test
    fun us14_n06_senhaNaoFicaGuardadaEmTexto() = runBlocking {
        val usuario = usuarioPorLogin("porteiro")
        assertNotEquals("1234", usuario.senhaHash)
        assertFalse(usuario.senhaHash.contains("1234"))
    }
```

**Teste sugerido:** rodar todos os testes.

```
./gradlew :app:testDebugUnitTest
```

**O que aconteceu?** Execução de 03/12/2026: **78 testes, 0 falhas** (63 de aceitação e 15 unitários). O relatório completo, caso a caso, está em `Documentos/Testes_de_Aceitacao.md`, e o do Gradle em `SmartParkGuarita/app/build/reports/tests/testDebugUnitTest/index.html`.

**Print:** Resultado: 78 testes, 0 falhas, no relatório do Gradle.

---

## Etapa 14: gerar o executável (.apk) e instalar no tablet

1. No Android Studio, vá em **Build, Build Bundle(s) / APK(s), Build APK(s)**. Ou, pelo terminal, dentro de `SmartParkGuarita/`:

```
./gradlew :app:assembleDebug
```

2. O arquivo fica em `SmartParkGuarita/app/build/outputs/apk/debug/app-debug.apk`.
3. Para instalar no tablet, ligue-o por cabo USB com a depuração USB ativada e rode o app pelo Android Studio, ou copie o `.apk` para o tablet e abra o arquivo, permitindo a instalação de fontes desconhecidas.
4. Para o `.zip` do projeto sem arquivos de build, dentro da pasta do repositório:

```
git archive --format=zip --output=SmartParkGuarita.zip HEAD
```

**O que aconteceu?** O build de debug termina com `BUILD SUCCESSFUL` e gera o `.apk` de cerca de 12 MB. A instalação no tablet (Android 10) funcionou e o aplicativo abriu.

**Print:** `Documentos/evidencias/M02.png` (aplicativo instalado e aberto no tablet).

---

## Conclusão

O aplicativo cobre os quatro perfis (porteiro, administrador, servidor/professor e painel) e segue as respostas do cliente na entrevista. As regras ficam no repositório, separadas das telas, o que permitiu testá-las de forma automática. A conferência visual foi feita no tablet em 03/12/2026, e os prints ficam em `Documentos/evidencias/`.
