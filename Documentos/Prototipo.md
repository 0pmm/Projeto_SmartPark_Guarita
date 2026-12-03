# Protótipo das telas

**SPG - SmartPark Guarita**
Versão 2.0. Desenho das telas como foram implementadas no app. Os dados são fictícios.

Os desenhos são esquemas simples. Para a versão refinada do relatório, use prints do app rodando no tablet.

## 1. Fluxo de navegação

```mermaid
flowchart TD
    Inicio[Seleção de perfil] --> Login[Login do porteiro]
    Login --> Porteiro[Porteiro]
    Inicio --> Admin[Administrador]
    Inicio --> Quem[Quem é você?]
    Porteiro --> Presentes[Veículos presentes]
    Admin --> Servidores[Servidores]
    Admin --> Veiculos[Veículos]
    Admin --> Trocas[Trocas temporárias]
    Admin --> Porteiros[Porteiros]
    Admin --> Ocorrencias[Ocorrências]
    Admin --> Painel[Painel]
    Quem --> ServidorHome[Registrar troca e meus registros]
```

## 2. Seleção de perfil

```
+--------------------------------------+
| SmartPark Guarita                    |
|                                      |
|  Controle do estacionamento do       |
|  câmpus                              |
|                                      |
|  Escolha o seu perfil                |
|  +--------------------------------+  |
|  | Porteiro                       |  |
|  | Entrar com o seu login, ...    |  |
|  +--------------------------------+  |
|  | Administrador                  |  |
|  +--------------------------------+  |
|  | Servidor/Professor             |  |
|  +--------------------------------+  |
+--------------------------------------+
```

## 3. Login do porteiro

```
+--------------------------------------+
| < Voltar   Entrar como porteiro      |
|                                      |
|  Identifique-se para registrar       |
|  entradas e saídas.                  |
|                                      |
|  Login  [ porteiro                ]  |
|  Senha  [ ****                    ]  |
|                                      |
|  [            Entrar              ]  |
+--------------------------------------+
```

Login ou senha incorretos mostram um aviso vermelho. O botão Entrar só fica ativo com os dois campos preenchidos.

## 4. Porteiro

```
+--------------------------------------+
| < Voltar   Porteiro: Porteiro Exemplo|
|                                      |
|  Placa                               |
|  [ AAA0000                        ]  |
|  [          Consultar             ]  |
|                                      |
|  +--------------------------------+  |
|  | NÃO AUTORIZADO                 |  |
|  | A placa AAA0000 não consta no  |  |
|  | cadastro                       |  |
|  +--------------------------------+  |
|                                      |
|  [  É servidor: cadastrar e liberar] |
|  [  Não é servidor: acionar o      ] |
|  [  superior                       ] |
|                                      |
|  [      Registrar entrada         ]  |
|  [      Registrar saída           ]  |
|  [  Veículos presentes (3)        ]  |
+--------------------------------------+
```

O cartão de resultado é verde para "Autorizado" e "Autorizado por troca temporária", e vermelho para "Não autorizado" e "Placa inválida". O botão de entrada só fica ativo depois de uma consulta que autorizou o veículo. Os dois botões de placa não autorizada só aparecem nesse caso.

**Liberar servidor:** um diálogo pede nome, matrícula, tipo (carro ou moto), modelo, cor e motivo, e libera a entrada.

**Acionar o superior:** pede confirmação, registra a ocorrência e mostra o aviso para acionar o superior.

**Veículos presentes:** lista de cartões com a placa, a hora de entrada e o porteiro.

## 5. Administrador

```
+--------------------------------------+
| < Voltar   Administrador             |
|                                      |
|  +--------------------------------+  |
|  | Servidores                     |  |
|  +--------------------------------+  |
|  | Veículos                       |  |
|  +--------------------------------+  |
|  | Trocas temporárias             |  |
|  +--------------------------------+  |
|  | Porteiros                      |  |
|  +--------------------------------+  |
|  | Ocorrências                    |  |
|  +--------------------------------+  |
|  | Painel                         |  |
|  +--------------------------------+  |
+--------------------------------------+
```

**Servidores, Veículos e Porteiros:** botão "Novo" no topo e uma lista de cartões com Editar e Excluir. O cadastro e a edição abrem em um diálogo; excluir pede confirmação. Servidores criados pelo porteiro aparecem com a marca "Cadastro temporário".

```
+--------------------------------------+
| Novo veículo                         |
|  Placa   [                        ]  |
|  (Carro)  ( Moto )                   |
|  Modelo  [                        ]  |
|  Cor     [                        ]  |
|  [ Servidor: Prof. Exemplo Silva  ]  |
|              [Cancelar]   [Salvar]   |
+--------------------------------------+
```

**Trocas temporárias:** lista com a placa, o tipo, o servidor, o motivo, a validade e uma etiqueta "Ativa" (verde) ou "Expirada" (cinza). O diálogo de nova troca pede servidor, placa, tipo, modelo, cor e motivo, e avisa que a troca vale só hoje, até 23h59.

**Porteiros:** o diálogo pede nome, login e senha. Ao editar, a senha em branco mantém a atual.

**Ocorrências:** lista com a placa, a descrição, a data e hora e o porteiro.

## 6. Servidor/Professor

```
+--------------------------------------+       +--------------------------------------+
| < Voltar   Quem é você?              |       | < Voltar   Servidor/Professor        |
|                                      |       |                                      |
|  +--------------------------------+  |       |  Olá, Prof. Exemplo Silva            |
|  | Prof. Exemplo Silva            |  |       |  Está vindo com outro veículo hoje?  |
|  | Matrícula 2020001              |  |       |  [ Registrar troca temporária ]      |
|  +--------------------------------+  |       |                                      |
|  | Servidor Teste Souza           |  |       |  Meus registros                      |
|  +--------------------------------+  |       |  BRA2E19   [ATIVA]                   |
+--------------------------------------+       |  DEF4G56   [EXPIRADA]                |
                                               +--------------------------------------+
```

O diálogo de registro pede placa, tipo, modelo, cor e motivo. A troca vale direto, sem aprovação.

## 7. Painel

```
+--------------------------------------+
| < Voltar   Painel                    |
|                                      |
|  Ocupação atual                      |
|  3 veículos no estacionamento        |
|                                      |
|  Entradas e saídas por turno         |
|  Manhã   Entradas: 12   Saídas: 4    |
|  Tarde   Entradas: 7    Saídas: 9    |
|  Noite   Entradas: 1    Saídas: 3    |
+--------------------------------------+
```

## 8. Telas por história

| Tela | Histórias |
|---|---|
| Seleção de perfil | todas |
| Login do porteiro | US13 |
| Porteiro (consulta, entrada e saída) | US01, US02, US03 |
| Liberar servidor e acionar o superior | US15, US16 |
| Veículos presentes | US04 |
| Servidores | US05 |
| Veículos | US06 |
| Trocas temporárias | US07 |
| Servidor/Professor (registrar troca e meus registros) | US09, US10 |
| Painel | US11, US12 |
| Porteiros | US14 |
| Ocorrências | US17 |
