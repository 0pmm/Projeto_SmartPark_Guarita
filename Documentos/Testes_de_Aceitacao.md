# Testes de Aceitação

**SPG - SmartPark Guarita**

Relatório da execução dos testes automáticos de aceitação das histórias de usuário, mais o roteiro dos testes de tela feitos no tablet.

## Resumo

| Item | Valor |
|---|---|
| Data da execução | 03/12/2026 |
| Testes de aceitação (regras das histórias) | 55 de 55 passaram |
| Testes unitários (placa, validade, senha e turnos) | 15 de 15 passaram |
| Ambiente | Computador, com Robolectric (Android 15 simulado), banco Room em memória e os dados fictícios de exemplo |
| Código dos testes | `SmartParkGuarita/app/src/test/java/com/example/smartparkguarita/aceitacao/AceitacaoTest.kt` |

Para rodar de novo, dentro da pasta `SmartParkGuarita/`:

```
./gradlew :app:testDebugUnitTest
```

O relatório completo do Gradle fica em `SmartParkGuarita/app/build/reports/tests/testDebugUnitTest/index.html`.

## 1. Testes automáticos de aceitação

Cada linha é um caso das tabelas de `Historias_de_Usuario.md`. O número do caso é o nome do teste no código (por exemplo `us01_n03`). A US08 foi removida (a troca vale direto), e o limite de 2 anos da US18 também é coberto pelo teste unitário `ValidadeTest`.

### US01 - Consultar placa

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us01_n01 | Veículo cadastrado é autorizado, com o nome do servidor | Passou |
| us01_n02 | Moto cadastrada é autorizada | Passou |
| us01_n03 | Placa desconhecida não é autorizada | Passou |
| us01_n04 | Troca registrada hoje autoriza a placa, com a validade | Passou |
| us01_n05 | A troca soma-se ao veículo cadastrado: as duas placas ficam autorizadas | Passou |
| us01_n06 | Troca vencida: a placa volta a não autorizada | Passou |
| us01_n07 | Placa inválida é recusada | Passou |

### US02 - Registrar entrada

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us02_n01 | Entrada de veículo autorizado guarda data, hora e o porteiro | Passou |
| us02_n02 | Entrada de veículo não autorizado não é registrada | Passou |
| us02_n03 | Entrada duplicada é barrada | Passou |

### US03 - Registrar saída

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us03_n01 | Saída de veículo presente é registrada | Passou |
| us03_n02 | Saída sem entrada é barrada | Passou |

### US04 - Ver veículos presentes

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us04_n01 | A lista só tem quem ainda não saiu | Passou |
| us04_n02 | Lista vazia quando ninguém está dentro | Passou |

### US05 - Gerenciar servidores

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us05_n01 | Cadastrar servidor | Passou |
| us05_n02 | Campo obrigatório vazio é recusado | Passou |
| us05_n03 | Matrícula repetida é recusada | Passou |
| us05_n04 | Editar servidor | Passou |
| us05_n05 | Excluir servidor exclui também os veículos e as trocas dele | Passou |

### US06 - Gerenciar veículos (carros e motos)

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us06_n01 | Cadastrar carro | Passou |
| us06_n02 | Cadastrar moto, com o tipo Moto | Passou |
| us06_n03 | Placa inválida é recusada | Passou |
| us06_n04 | Placa repetida é recusada | Passou |

### US07 - Cadastrar troca temporária

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us07_n01 | A troca cadastrada vale até 23h59 do mesmo dia | Passou |
| us07_n02 | O motivo é obrigatório | Passou |
| us07_n03 | A troca fica ativa no dia e expira no dia seguinte | Passou |
| us07_n04 | Excluir a troca remove a autorização | Passou |

### US09 - Registrar troca temporária

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us09_n01 | O registro completo fica na lista do servidor | Passou |
| us09_n02 | Campo obrigatório vazio é recusado | Passou |
| us09_n03 | A troca vale direto, sem aprovação | Passou |

### US10 - Acompanhar os registros

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us10_n01 | Cada registro mostra se ainda vale (ativa ou expirada) | Passou |
| us10_n02 | Servidor sem registros | Passou |

### US11 - Ver ocupação atual

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us11_n01 | Contagem de veículos no estacionamento | Passou |
| us11_n02 | Sem registros, a ocupação é 0 | Passou |

### US12 - Ver entradas e saídas por turno

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us12_n01 | Entradas agrupadas por turno | Passou |
| us12_n02 | Turno sem movimento fica com 0 | Passou |

### US13 - Entrar no aplicativo com login

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us13_n01 | Login correto | Passou |
| us13_n02 | Senha errada é recusada | Passou |
| us13_n03 | O login não diferencia maiúsculas de minúsculas | Passou |
| us13_n04 | O registro leva o nome do porteiro logado | Passou |

### US14 - Gerenciar porteiros

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us14_n01 | Cadastrar porteiro, que já consegue entrar | Passou |
| us14_n02 | Login repetido é recusado | Passou |
| us14_n03 | Senha curta é recusada | Passou |
| us14_n04 | Editar sem trocar a senha mantém a senha antiga | Passou |
| us14_n05 | Excluir o porteiro impede o login | Passou |
| us14_n06 | A senha não fica guardada em texto | Passou |

### US15 - Liberar servidor não cadastrado

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us15_n01 | Liberar servidor novo registra a entrada e um cadastro temporário | Passou |
| us15_n02 | Matrícula existente reaproveita o servidor | Passou |
| us15_n03 | Campo obrigatório vazio não registra nada | Passou |
| us15_n04 | A autorização vale só hoje | Passou |

### US16 - Acionar o superior

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us16_n01 | Acionar o superior registra a ocorrência | Passou |
| us16_n02 | O veículo não entra | Passou |

### US17 - Consultar ocorrências

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us17_n01 | A ocorrência guarda placa, hora e porteiro | Passou |
| us17_n02 | Sem ocorrências | Passou |

### US18 - Guardar o histórico por 2 anos

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us18_n02 | Registros e ocorrências com mais de 2 anos são apagados | Passou |

## 2. Testes unitários

| Grupo | Testes | Passaram |
|---|---|---|
| Validação e normalização da placa | 5 | 5 |
| Senha do porteiro com hash e sal | 4 | 4 |
| Turnos do painel | 3 | 3 |
| Validade da troca e histórico de 2 anos | 3 | 3 |

## 3. Testes de tela no tablet (manuais)

Os testes automáticos cobrem as regras, mas não o que aparece na tela. Estes passos conferem a interface no tablet ou no emulador. Para cada passo, marque o resultado e guarde um print em `Documentos/evidencias/`, com o nome do passo (por exemplo `M03.png`).

Dados de exemplo: login `porteiro` e senha `1234`; placas `ABC1D23` (carro), `MTO1A23` (moto) e `AAA0000` (desconhecida).

| Passo | História | O que fazer | Resultado esperado | Passou? | Print |
|---|---|---|---|---|---|
| M01 | US13 | Entrar como Porteiro e digitar a senha errada | Aviso vermelho "Login ou senha incorretos" |  |  |
| M02 | US13 | Entrar com `porteiro` e `1234` | Abre a tela do porteiro com o nome dele no título |  |  |
| M03 | US01 | Consultar `ABC1D23` | Cartão verde "Autorizado" com o nome do servidor |  |  |
| M04 | US01 | Consultar `AAA0000` | Cartão vermelho "Não autorizado" e as duas opções de liberar ou acionar o superior |  |  |
| M05 | US02 | Registrar a entrada de `ABC1D23` | Mensagem de sucesso e o contador de presentes aumenta |  |  |
| M06 | US02 | Consultar `AAA0000` e olhar o botão de entrada | Botão "Registrar entrada" desativado |  |  |
| M07 | US04 | Abrir Veículos presentes | A lista mostra a placa, a hora e o porteiro |  |  |
| M08 | US03 | Registrar a saída de `ABC1D23` | Mensagem de sucesso e a lista de presentes fica sem ela |  |  |
| M09 | US15 | Consultar `AAA0000` e escolher "É servidor: cadastrar e liberar" | Formulário completo; ao salvar, a entrada é registrada |  |  |
| M10 | US16 | Consultar outra placa desconhecida e escolher "Não é servidor: acionar o superior" | Pede confirmação e mostra a mensagem de ocorrência registrada |  |  |
| M11 | US09 | Perfil Servidor: registrar a placa `BRA2E19` como troca temporária | A troca aparece como "Ativa", válida até 23h59 |  |  |
| M12 | US09 | Perfil Porteiro: consultar `BRA2E19` | Cartão verde "Autorizado - troca temporária" |  |  |
| M13 | US05 | Perfil Administrador: cadastrar, editar e excluir um servidor | Cada ação aparece na lista; excluir pede confirmação |  |  |
| M14 | US06 | Cadastrar uma moto | A lista mostra o tipo Moto |  |  |
| M15 | US06 | Cadastrar um veículo sem escolher o servidor | Mensagem "Escolha o servidor dono do veículo" |  |  |
| M16 | US14 | Cadastrar um porteiro novo e entrar com ele | O login funciona |  |  |
| M17 | US17 | Abrir Ocorrências | A ocorrência do passo M10 aparece com placa, hora e porteiro |  |  |
| M18 | US11 | Abrir o Painel | Mostra a ocupação atual e as entradas e saídas por turno |  |  |
