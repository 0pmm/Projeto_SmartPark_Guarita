# Modelo de Casos de Uso

**SPG - SmartPark Guarita**
Versão 1.0, com as respostas da entrevista.

## 1. Atores

| Ator | Descrição |
|---|---|
| Porteiro | Trabalha na guarita. Consulta placas e registra entradas, saídas e ocorrências |
| Administrador | Mantém os cadastros, as trocas temporárias e os usuários; acompanha as ocorrências e o painel |
| Servidor/Professor | Registra trocas temporárias de veículo para o dia e acompanha os próprios registros |

Os três atores entram no aplicativo com login e senha (UC13), e o perfil da conta decide o que o app abre.

## 2. Diagrama

```mermaid
flowchart LR
    P([Porteiro])
    A([Administrador])
    S([Servidor/Professor])

    subgraph SPG["SmartPark Guarita"]
        UC13(UC13 Entrar com login)
        UC01(UC01 Consultar placa)
        UC02(UC02 Registrar entrada)
        UC03(UC03 Registrar saída)
        UC04(UC04 Listar veículos presentes)
        UC15(UC15 Liberar servidor)
        UC16(UC16 Acionar o superior)
        UC05(UC05 Gerenciar servidores)
        UC06(UC06 Gerenciar veículos)
        UC07(UC07 Cadastrar troca temporária)
        UC14(UC14 Gerenciar usuários)
        UC17(UC17 Consultar ocorrências)
        UC11(UC11 Consultar ocupação)
        UC12(UC12 Consultar movimento por turno)
        UC09(UC09 Registrar troca temporária)
        UC10(UC10 Acompanhar registros)
    end

    P --- UC13
    A --- UC13
    S --- UC13
    P --- UC01
    P --- UC02
    P --- UC03
    P --- UC04
    P --- UC15
    P --- UC16
    A --- UC05
    A --- UC06
    A --- UC07
    A --- UC14
    A --- UC17
    A --- UC11
    A --- UC12
    S --- UC09
    S --- UC10
    UC02 -. inclui .-> UC01
    UC15 -. estende .-> UC01
    UC16 -. estende .-> UC01
```

## 3. Lista de casos de uso

| Caso de uso | Ator | História | Resumo |
|---|---|---|---|
| UC01 Consultar placa | Porteiro | US01 | Digita a placa e vê se o veículo está autorizado |
| UC02 Registrar entrada | Porteiro | US02 | Registra a entrada de um veículo autorizado |
| UC03 Registrar saída | Porteiro | US03 | Registra a saída de um veículo que está dentro |
| UC04 Listar veículos presentes | Porteiro | US04 | Mostra os veículos que entraram e ainda não saíram |
| UC05 Gerenciar servidores | Administrador | US05 | Cadastra, edita e exclui servidores |
| UC06 Gerenciar veículos | Administrador | US06 | Cadastra, edita e exclui carros e motos de um servidor |
| UC07 Cadastrar troca temporária | Administrador | US07 | Autoriza uma placa para o dia |
| UC09 Registrar troca temporária | Servidor | US09 | Registra o outro veículo do dia, que vale direto |
| UC10 Acompanhar registros | Servidor | US10 | Vê as trocas que registrou e se ainda valem |
| UC11 Consultar ocupação | Administrador | US11 | Vê quantos veículos estão no estacionamento agora |
| UC12 Consultar movimento por turno | Administrador | US12 | Vê entradas e saídas por turno |
| UC13 Entrar com login | Porteiro, Administrador e Servidor | US13 | Identifica-se com login e senha, e o app abre o perfil dele |
| UC14 Gerenciar usuários | Administrador | US14 | Cadastra, edita e exclui usuários e define o perfil de cada um |
| UC15 Liberar servidor | Porteiro | US15 | Cadastra temporariamente o servidor da placa não autorizada e libera a entrada |
| UC16 Acionar o superior | Porteiro | US16 | Registra a ocorrência da placa não autorizada que não é de servidor |
| UC17 Consultar ocorrências | Administrador | US17 | Vê as ocorrências registradas na portaria |

O caso de uso UC08 (aprovar solicitações) foi removido: a troca temporária vale direto. A limpeza do histórico com mais de 2 anos (US18) é automática e não tem ator.

## 4. Descrição dos casos de uso principais

### UC13 Entrar com login

- **Ator:** Porteiro, Administrador ou Servidor
- **Fluxo principal:**
  1. O usuário abre o aplicativo e vê a tela de login.
  2. Informa o login e a senha e confirma.
  3. O sistema confere a senha e abre a tela do perfil da conta: porteiro, administrador ou servidor.
- **Fluxos alternativos:**
  - 3a. Login ou senha incorretos: o sistema avisa e limpa a senha.
- **Pós-condição:** o usuário só vê o que o perfil dele permite. Para o porteiro, todas as entradas e saídas seguintes levam o nome dele.
### UC01 Consultar placa

- **Ator:** Porteiro
- **Pré-condição:** porteiro logado.
- **Fluxo principal:**
  1. O porteiro digita a placa.
  2. O sistema valida o formato da placa.
  3. O sistema procura uma troca temporária válida hoje para a placa.
  4. Se não houver, procura a placa entre os veículos cadastrados.
  5. O sistema mostra o resultado: "Autorizado" (com o servidor), "Autorizado por troca temporária, válida até 23h59" ou "Não autorizado".
- **Fluxos alternativos:**
  - 2a. Placa em formato inválido: o sistema avisa e pede nova digitação.
  - 5a. "Não autorizado": o porteiro segue para o UC15 (se for servidor) ou para o UC16.

### UC02 Registrar entrada

- **Ator:** Porteiro
- **Pré-condição:** a placa foi consultada e está autorizada (UC01).
- **Fluxo principal:** o porteiro confirma a entrada, e o sistema registra a placa, a data, a hora e o nome do porteiro.
- **Fluxos alternativos:** se o veículo já está dentro, o sistema avisa e não registra de novo.

### UC15 Liberar servidor

- **Ator:** Porteiro
- **Pré-condição:** a consulta da placa resultou em "Não autorizado".
- **Fluxo principal:**
  1. O porteiro escolhe "É servidor: cadastrar e liberar".
  2. Informa nome, matrícula, tipo, modelo, cor e motivo.
  3. O sistema usa o servidor com aquela matrícula ou cria um cadastro temporário.
  4. O sistema registra a troca temporária do dia para a placa e registra a entrada.
- **Fluxos alternativos:**
  - 3a. Campo obrigatório vazio: o sistema avisa e não registra nada.
- **Pós-condição:** o veículo entra; a autorização vale só até 23h59 de hoje.

### UC16 Acionar o superior

- **Ator:** Porteiro
- **Pré-condição:** a consulta da placa resultou em "Não autorizado" e a pessoa não é servidor.
- **Fluxo principal:** o porteiro escolhe "Não é servidor: acionar o superior" e confirma. O sistema registra a ocorrência, com a placa, a hora e o porteiro, e avisa para acionar o superior.
- **Pós-condição:** o veículo não entra, e a ocorrência fica visível para o administrador (UC17).

### UC09 Registrar troca temporária

- **Ator:** Servidor/Professor
- **Fluxo principal:**
  1. O servidor entra com a sua conta.
  2. Informa placa, tipo, modelo, cor e motivo.
  3. O sistema valida o formulário e registra a troca, de agora até 23h59.
- **Fluxos alternativos:**
  - 3a. Campo obrigatório vazio ou placa inválida: o sistema avisa.
- **Pós-condição:** a placa passa a ser autorizada hoje, além dos veículos já cadastrados do servidor.

### UC07 Cadastrar troca temporária

O administrador escolhe o servidor e informa os mesmos dados do UC09. O resultado é o mesmo: a troca vale hoje, até 23h59.

### UC11 e UC12 Consultar ocupação e movimento por turno

- **Ator:** Administrador
- **Fluxo principal:** o administrador abre o painel e vê a ocupação atual e as entradas e saídas agrupadas por turno (manhã, tarde e noite).

## 5. Regras de negócio

| Nº | Regra |
|---|---|
| RN1 | Uma placa está autorizada se houver uma troca temporária válida hoje, ou se pertencer a um veículo cadastrado |
| RN2 | A troca temporária vale só para o dia, até 23h59, e expira sozinha |
| RN3 | A troca soma-se ao veículo cadastrado, não o substitui |
| RN4 | A troca temporária vale direto, sem aprovação |
| RN5 | Só é possível registrar entrada de veículo autorizado e que não esteja dentro |
| RN6 | Só é possível registrar saída de veículo com entrada em aberto. A entrada e a saída guardam, cada uma, o porteiro que a registrou |
| RN7 | A placa é única entre os veículos cadastrados, e a matrícula é única entre os servidores |
| RN8 | Todos entram com login e senha; o perfil da conta decide o que o aplicativo abre |
| RN9 | Placa não autorizada de servidor: cadastro temporário e liberação pelo porteiro. De outra pessoa: ocorrência e superior acionado. O administrador pode efetivar o cadastro temporário depois |
| RN10 | Entradas, saídas, ocorrências e trocas temporárias com mais de 2 anos são apagadas |
