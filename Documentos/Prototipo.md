# Protótipo das telas

**SPG - SmartPark Guarita**
Versão 3.0. Desenho das telas como foram implementadas no app. Os dados são fictícios.

Os desenhos são esquemas simples, feitos para o tablet na horizontal. Os prints do aplicativo rodando no tablet estão em `Documentos/evidencias/`.

## 1. Fluxo de navegação

```mermaid
flowchart TD
    Login[Login] --> Porteiro[Porteiro]
    Login --> Admin[Administrador]
    Login --> ServidorHome[Servidor: registrar troca e meus registros]
    Porteiro --> Presentes[Veículos presentes]
    Admin --> Servidores[Servidores]
    Admin --> Veiculos[Veículos]
    Admin --> Trocas[Trocas temporárias]
    Admin --> Usuarios[Usuários]
    Admin --> Ocorrencias[Ocorrências]
    Admin --> Painel[Painel]
```

Não há tela de escolha de perfil: o login já leva cada pessoa ao perfil da conta dela. O botão Sair, nas telas iniciais de cada perfil, volta ao login.

## 2. Login

```
+--------------------------------------------------+
|  (fundo em degradê verde-azulado)                |
|                      [ P ]                       |
|              SmartPark Guarita                   |
|     Controle do estacionamento do câmpus         |
|                                                  |
|        +--------------------------------+        |
|        | Entrar                         |        |
|        | [ Login                     ]  |        |
|        | [ Senha                     ]  |        |
|        |                Mostrar senha   |        |
|        | [          Entrar            ]  |        |
|        +--------------------------------+        |
|        IFSP · Programação de Dispositivos Móveis |
+--------------------------------------------------+
```

Login ou senha incorretos mostram um aviso vermelho dentro do cartão. O botão Entrar só fica ativo com os dois campos preenchidos, e a tecla de confirmar do teclado também entra. Com o teclado aberto, o cartão sobe e continua visível.

## 3. Porteiro

A tela tem dois painéis lado a lado: a consulta à esquerda e a portaria à direita. Na vertical, os painéis ficam um embaixo do outro.

```
+--------------------------------------------------+
| Sair   Porteiro: Porteiro Exemplo                |
|                                                  |
|  +-----------------------+ +------------------+  |
|  | Consulta de placa     | | Portaria         |  |
|  | [ AAA0000           ] | | [Registrar       |  |
|  | [     Consultar     ] | |  entrada       ] |  |
|  |                       | | [Registrar saída]|  |
|  | (X) NÃO AUTORIZADO    | | ---------------- |  |
|  | A placa AAA0000 não   | | 3 veículos no    |  |
|  | consta no cadastro    | | câmpus           |  |
|  | [É servidor: cadastrar| | Veículos         |  |
|  |  e liberar]           | | presentes (3)    |  |
|  | [Não é servidor:      | +------------------+  |
|  |  acionar o superior]  |                       |
|  +-----------------------+                       |
+--------------------------------------------------+
```

O resultado aparece em um cartão com um ícone: verde com marca de confere para "Autorizado" e "Autorizado - troca temporária", e vermelho para "Não autorizado" e "Placa inválida". O botão de entrada só fica ativo depois de uma consulta que autorizou o veículo. Os dois botões de placa não autorizada só aparecem nesse caso. Depois de registrar uma entrada ou uma saída, o campo de placa é limpo para a próxima consulta.

**Liberar servidor:** um diálogo pede nome, matrícula, tipo (carro ou moto), modelo, cor e motivo, e libera a entrada.

**Acionar o superior:** pede confirmação, registra a ocorrência e mostra o aviso para acionar o superior.

**Veículos presentes:** lista de cartões com a inicial, a placa, a hora de entrada e o porteiro.

## 4. Administrador

Saudação com o nome da pessoa e seis cartões em grade, cada um com a inicial, o nome da área e uma frase curta.

```
+--------------------------------------------------+
| Sair   Administrador                             |
|  +--------------------------------------------+  |
|  | Olá, Administrador Exemplo                 |  |
|  | O que você quer fazer agora?               |  |
|  +--------------------------------------------+  |
|  +-----------+ +-----------+ +-----------+       |
|  | (S)       | | (V)       | | (T)       |       |
|  | Servidores| | Veículos  | | Trocas    |       |
|  | Cadastrar,| | Carros e  | | temporárias|      |
|  | editar... | | motos...  | | ...       |       |
|  +-----------+ +-----------+ +-----------+       |
|  +-----------+ +-----------+ +-----------+       |
|  | Usuários  | | Ocorrências| | Painel   |       |
|  +-----------+ +-----------+ +-----------+       |
+--------------------------------------------------+
```

**Servidores, Veículos, Trocas temporárias e Usuários:** lista de cartões em colunas, cada um com avatar, os dados e as ações Editar e Excluir. O botão flutuante "Novo ..." fica no canto de baixo. O cadastro e a edição abrem em um diálogo, e excluir pede confirmação. Servidores criados pelo porteiro aparecem com a marca "Cadastro temporário feito pelo porteiro".

```
+--------------------------------------+
| Novo veículo                         |
|  Placa   [                        ]  |
|  (Carro)  ( Moto )                   |
|  Modelo  [                        ]  |
|  Cor     [                        ]  |
|  [ Escolher servidor              ]  |
|              [Cancelar]   [Salvar]   |
+--------------------------------------+
```

**Trocas temporárias:** cada cartão traz a placa, o tipo, o servidor, o motivo, a validade e uma etiqueta "Ativa" (verde) ou "Expirada" (cinza). O diálogo de nova troca pede servidor, placa, tipo, modelo, cor e motivo, e avisa que a troca vale só hoje, até 23h59.

**Usuários:** o diálogo pede nome, login, senha e o perfil (Porteiro, Administrador ou Servidor/Professor). Para o perfil Servidor, escolhe-se também o servidor a que a conta pertence. Ao editar, a senha em branco mantém a atual. O sistema não deixa excluir o único administrador.

**Ocorrências:** cartões com a placa, a descrição, a data e hora e o porteiro.

## 5. Servidor/Professor

```
+--------------------------------------------------+
| Sair   Servidor/Professor                        |
|  +--------------------------------------------+  |
|  | Olá, Prof. Exemplo Silva                   |  |
|  | Está vindo com outro veículo hoje?         |  |
|  | Registre aqui. Vale só hoje, até 23h59.    |  |
|  | [      Registrar troca temporária       ]  |  |
|  +--------------------------------------------+  |
|  Meus registros                                  |
|  +----------------+ +----------------+           |
|  | BRA2E19 [Ativa]| | DEF4G56 [Expirada]|        |
|  +----------------+ +----------------+           |
+--------------------------------------------------+
```

O diálogo de registro pede placa, tipo, modelo, cor e motivo. A troca vale direto, sem aprovação.

## 6. Painel

```
+--------------------------------------------------+
| < Voltar   Painel                                |
|  +-------------+ +----------------------------+  |
|  | Ocupação    | | Entradas e saídas por turno|  |
|  | atual       | | Manhã   Entradas  ======  12|  |
|  |    3        | |         Saídas    ===      4|  |
|  | veículos no | | Tarde   Entradas  ====     7|  |
|  | estacionam. | |         Saídas    =====    9|  |
|  +-------------+ | Noite   Entradas  =        1|  |
|                  |         Saídas    ==       3|  |
|                  +----------------------------+  |
+--------------------------------------------------+
```

As barras mostram a proporção de cada número em relação ao maior valor do painel.
## 7. Telas por história

| Tela | Histórias |
|---|---|
| Login | US13 |
| Porteiro (consulta, entrada e saída) | US01, US02, US03 |
| Liberar servidor e acionar o superior | US15, US16 |
| Veículos presentes | US04 |
| Servidores | US05 |
| Veículos | US06 |
| Trocas temporárias | US07 |
| Servidor/Professor (registrar troca e meus registros) | US09, US10 |
| Painel | US11, US12 |
| Usuários | US14 |
| Ocorrências | US17 |
