# Modelo de Arquitetura

**SPG - SmartPark Guarita**
Versão 3.0. Descreve o que está implementado em `SmartParkGuarita/`.

## 1. Visão geral

Aplicativo Android nativo, em Kotlin, com interface em Jetpack Compose e persistência local em Room (SQLite). Não há servidor: todos os dados e os perfis ficam no mesmo aparelho, o tablet da portaria. Todos entram com login e senha, e o perfil da conta (porteiro, administrador ou servidor) decide o que o aplicativo abre.

```mermaid
flowchart TD
    UI[Telas em Jetpack Compose] --> VM[ViewModel]
    VM --> Repo[Repositório]
    Repo --> DAO[DAOs do Room]
    DAO --> DB[(Banco SQLite)]
```

| Camada | Responsabilidade |
|---|---|
| Tela (Compose) | Mostra os dados e valida o que o usuário digita |
| ViewModel | Guarda o estado da tela, chama o repositório e devolve avisos de sucesso ou erro |
| Repositório | Aplica as regras de negócio e fala com os DAOs |
| DAO e banco (Room) | Consultas, inserções, atualizações e exclusões |

## 2. Tecnologias

| Item | Versão |
|---|---|
| Kotlin | 2.2.10 |
| Android Gradle Plugin | 9.5.2 |
| Jetpack Compose (BOM) | 2026.02.01, com Material 3 |
| Room, com KSP | 2.8.5, KSP 2.3.14 |
| Navigation Compose | 2.10.2 |
| Lifecycle (ViewModel) | 2.11.1 |
| SDK mínimo | API 26 (Android 8.0) |

## 3. Estrutura do código

```
app/src/main/java/com/example/smartparkguarita
├── MainActivity.kt
├── SmartParkApplication.kt      cria o banco, o repositório e a sessão do usuário
├── domain
│   └── Dominio.kt               enums, placa, validade, senha, resultados
├── data
│   ├── AppDatabase.kt
│   ├── SmartParkRepository.kt   regras de negócio
│   ├── dao/Daos.kt
│   └── entity/Entidades.kt
├── viewmodel
│   ├── LoginViewModel.kt, Sessao.kt
│   ├── PorteiroViewModel.kt, AdminViewModel.kt
│   ├── ServidorViewModel.kt, PainelViewModel.kt
│   └── AppViewModelProvider.kt, Aviso.kt
└── ui
    ├── SmartParkNavHost.kt      navegação
    ├── TelaBase.kt, Componentes.kt
    ├── LoginScreen.kt
    ├── PorteiroScreen.kt, PresentesScreen.kt
    ├── AdminHomeScreen.kt, ServidoresScreen.kt, VeiculosScreen.kt
    ├── TrocasScreen.kt, UsuariosScreen.kt, OcorrenciasScreen.kt
    ├── ServidorScreens.kt, PainelScreen.kt
    └── theme
```

## 4. Modelo de dados

```mermaid
erDiagram
    SERVIDOR ||--o{ VEICULO : possui
    SERVIDOR ||--o{ TROCA_TEMPORARIA : registra
    SERVIDOR ||--o| USUARIO : tem conta

    SERVIDOR {
        long id PK
        string nome
        string matricula UK
        boolean temporario
    }
    VEICULO {
        long id PK
        string placa UK
        string tipo
        string modelo
        string cor
        long servidorId FK
    }
    TROCA_TEMPORARIA {
        long id PK
        long servidorId FK
        string placa
        string tipo
        string modelo
        string cor
        string motivo
        long inicio
        long fim
    }
    REGISTRO_ACESSO {
        long id PK
        string placa
        long entrada
        long saida
        string porteiro
        string porteiroSaida
    }
    USUARIO {
        long id PK
        string nome
        string login UK
        string sal
        string senhaHash
        string perfil
        long servidorId FK
    }
    OCORRENCIA {
        long id PK
        string placa
        long instante
        string porteiro
        string descricao
    }
```

| Entidade | Observações |
|---|---|
| Servidor | A matrícula é única. `temporario` marca o cadastro feito pelo porteiro, até o administrador efetivá-lo. Excluir um servidor exclui seus veículos e suas trocas (cascata) |
| Veículo | A placa é única. `tipo` é CARRO ou MOTO |
| TrocaTemporaria | Autorização do dia, sem status de aprovação. `inicio` e `fim` são instantes em milissegundos, e `fim` é sempre 23h59 do mesmo dia |
| RegistroAcesso | Guarda a placa, não o veículo, para registrar também os que entram por troca. `saida` e `porteiroSaida` são nulas enquanto o veículo está dentro. `porteiro` é quem registrou a entrada e `porteiroSaida`, quem registrou a saída |
| Usuario | Quem entra no app. `perfil` é PORTEIRO, ADMINISTRADOR ou SERVIDOR, e só o servidor tem `servidorId`. A senha nunca é guardada: só o hash SHA-256 com um sal aleatório |
| Ocorrencia | Registro do veículo não autorizado que não era de servidor |

O banco está na versão 3. Como o app ainda não está em produção, ao mudar o esquema o banco antigo, com dados de teste, é recriado.

## 5. Regras de negócio

**Login** (`entrar`): procura o usuário pelo login e confere a senha pelo hash. A sessão guarda o usuário, o perfil dele decide a tela que abre, e o nome do porteiro vai em cada entrada. O sistema não deixa excluir nem rebaixar o único administrador.

**Consulta de placa** (`consultarPlaca`):

1. Placa fora do formato ABC1234 ou ABC1D23: PLACA INVÁLIDA.
2. Existe troca com a hora atual entre `inicio` e `fim`: AUTORIZADO por troca temporária, com a validade.
3. Senão, existe veículo cadastrado com a placa: AUTORIZADO.
4. Senão: NÃO AUTORIZADO. A troca soma-se ao veículo cadastrado, então os dois continuam valendo.

**Entrada:** só se a placa está autorizada e não há registro em aberto (`saida` nula).

**Saída:** só se há registro em aberto para a placa.

**Liberar servidor** (`liberarServidor`, em uma transação): usa o servidor com a matrícula informada ou cria um cadastro temporário, registra a troca do dia e registra a entrada.

**Acionar o superior** (`acionarSuperior`): grava uma ocorrência com a placa, a hora e o porteiro.

**Troca temporária** (`registrarTrocaDoDia`): usada pelo administrador e pelo servidor. Vale direto, de agora até 23h59.

**Histórico** (`apagarHistoricoAntigo`): ao abrir o app, apaga entradas, saídas, ocorrências e trocas temporárias com mais de 2 anos.

**Ocupação e movimento por turno:** contagem de registros com `saida` nula, e entradas e saídas agrupadas pelo turno da hora do registro. Os horários dos turnos (manhã 6h a 12h, tarde 12h a 18h, noite 18h a 6h) são uma suposição da equipe.

Na primeira execução o app cria dados fictícios: dois servidores, três veículos (dois carros e uma moto) e quatro usuários de exemplo: `admin` e `admin` (administrador), `porteiro` e `1234` (porteiro), `professor` e `1234` e `servidor` e `1234` (servidores).

## 6. Conceitos da disciplina e onde aparecem

| Conceito | Onde |
|---|---|
| Strings | Validação e normalização da placa (`Placa`) |
| Coleções | Listas de veículos, trocas e presentes; agrupamento por turno em `movimentoPorTurno` |
| Funções | Regras do repositório e funções de validação |
| Orientação a objetos | Entidades, enums, interfaces seladas de resultado, ViewModels |
| Tratamento de exceções | Placa, matrícula ou login repetidos (`SQLiteConstraintException`) e resultados de erro nas operações |
| Validação de formulários | Cadastros, login e registros, com mensagens de erro nos diálogos |
| Persistência | Room, com DAOs, transação e `AppDatabase` |
| Segurança | Senha do porteiro guardada com hash e sal (`Senha`) |

## 7. Testes

Testes unitários em `app/src/test`: validação de placa, validade das trocas e do histórico, senha com hash e turnos (15 testes), além dos testes de aceitação (63 testes). Para rodar, use `./gradlew :app:testDebugUnitTest` dentro de `SmartParkGuarita/`. Os testes de aceitação de cada história estão em `Historias_de_Usuario.md`.
