# Testes de Aceitação

**SPG - SmartPark Guarita**

Relatório da execução dos testes automáticos de aceitação das histórias de usuário, mais o roteiro dos testes de tela feitos no tablet.

## Resumo

| Item | Valor |
|---|---|
| Data da execução | 03/12/2026 |
| Testes de aceitação (regras das histórias) | 63 de 63 passaram |
| Testes unitários (placa, validade, senha e turnos) | 15 de 15 passaram |
| Testes de tela no tablet (Android 10) | 20 de 20 passos do roteiro passaram, e 15 testes exploratórios sem falhas |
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
| us03_n03 | A saída guarda o porteiro que a registrou | Passou |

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
| us13_n01 | Login correto do porteiro | Passou |
| us13_n02 | Senha errada é recusada | Passou |
| us13_n03 | O login não diferencia maiúsculas de minúsculas | Passou |
| us13_n04 | O registro leva o nome do porteiro logado | Passou |
| us13_n05 | O administrador entra com o perfil de administrador | Passou |
| us13_n06 | O servidor entra vinculado ao seu cadastro | Passou |

### US14 - Gerenciar usuários

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us14_n01 | Cadastrar porteiro, que já consegue entrar | Passou |
| us14_n02 | Login repetido é recusado | Passou |
| us14_n03 | Senha curta é recusada | Passou |
| us14_n04 | Editar sem trocar a senha mantém a senha antiga | Passou |
| us14_n05 | Excluir o usuário impede o login | Passou |
| us14_n06 | A senha não fica guardada em texto | Passou |
| us14_n07 | A conta de servidor precisa de um servidor | Passou |
| us14_n08 | Não exclui o único administrador | Passou |
| us14_n09 | Excluir o servidor exclui a conta dele | Passou |

### US15 - Liberar servidor não cadastrado

| Caso | O que foi verificado | Resultado |
|---|---|---|
| us15_n01 | Liberar servidor novo registra a entrada e um cadastro temporário | Passou |
| us15_n02 | Matrícula existente reaproveita o servidor | Passou |
| us15_n03 | Campo obrigatório vazio não registra nada | Passou |
| us15_n04 | A autorização vale só hoje | Passou |
| us15_n05 | O administrador efetiva o cadastro temporário | Passou |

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
| us18_n03 | Trocas temporárias com mais de 2 anos são apagadas | Passou |

## 2. Testes unitários

| Grupo | Testes | Passaram |
|---|---|---|
| Validação e normalização da placa | 5 | 5 |
| Senha do porteiro com hash e sal | 4 | 4 |
| Turnos do painel | 3 | 3 |
| Validade da troca e histórico de 2 anos | 3 | 3 |

## 3. Testes de tela no tablet (manuais)

Os testes automáticos cobrem as regras, mas não o que aparece na tela. Estes passos conferem a interface no tablet. Foram executados em 03/12/2026 num tablet com Android 10 (LineageOS), com o aplicativo recém-instalado e os dados de exemplo. Os prints estão em `Documentos/evidencias/`, com o nome do passo (por exemplo `M03.png`).

Contas de exemplo: `admin` e `admin` (administrador), `porteiro` e `1234` (porteiro), `professor` e `1234` (servidor). Placas: `ABC1D23` (carro), `MTO1A23` (moto) e `AAA0000` (desconhecida).

| Passo | História | O que fazer | Resultado esperado | Passou? | Print |
|---|---|---|---|---|---|
| M01 | US13 | Na tela de login, digitar `porteiro` com a senha errada | Aviso vermelho "Login ou senha incorretos" | Sim | `M01.png` |
| M02 | US13 | Entrar com `porteiro` e `1234` | Abre direto a tela do porteiro, com o nome dele no título, sem tela de escolha de perfil | Sim | `M02.png` |
| M03 | US01 | Consultar `ABC1D23` | Cartão verde "Autorizado" com o nome do servidor | Sim | `M03.png` |
| M04 | US01 | Consultar `AAA0000` | Cartão vermelho "Não autorizado" e as duas opções de liberar ou acionar o superior | Sim | `M04.png` |
| M05 | US02 | Registrar a entrada de `ABC1D23` | Mensagem de sucesso e o contador de presentes aumenta | Sim | `M05.png` |
| M06 | US02 | Consultar `AAA0000` e olhar o botão de entrada | Botão "Registrar entrada" desativado | Sim | `M06.png` |
| M07 | US04 | Abrir Veículos presentes | A lista mostra a placa, a hora e o porteiro | Sim | `M07.png` |
| M08 | US03 | Registrar a saída de `ABC1D23` | Mensagem de sucesso e a lista de presentes fica sem ela | Sim | `M08.png` |
| M09 | US15 | Consultar `AAA0000` e escolher "É servidor: cadastrar e liberar" | Formulário completo; ao salvar, a entrada é registrada | Sim | `M09.png` |
| M10 | US16 | Consultar outra placa desconhecida e escolher "Não é servidor: acionar o superior" | Pede confirmação e mostra a mensagem de ocorrência registrada | Sim | `M10.png` |
| M11 | US13 | Tocar em Sair e entrar com `professor` e `1234` | Volta ao login e abre direto a tela do servidor | Sim | `M11.png` |
| M12 | US09 | Registrar a placa `BRA2E19` como troca temporária | A troca aparece como "Ativa", válida até 23h59 | Sim | `M12.png` |
| M13 | US09 | Sair, entrar como `porteiro` e consultar `BRA2E19` | Cartão verde "Autorizado - troca temporária" | Sim | `M13.png` |
| M14 | US13 | Sair e entrar com `admin` e `admin` | Abre direto o menu do administrador | Sim | `M14.png` |
| M15 | US05 | Cadastrar, editar e excluir um servidor | Cada ação aparece na lista; excluir pede confirmação | Sim | `M15.png` |
| M16 | US06 | Cadastrar uma moto | A lista mostra o tipo Moto | Sim | `M16.png` |
| M17 | US06 | Cadastrar um veículo sem escolher o servidor | Mensagem "Escolha o servidor dono do veículo" | Sim | `M17.png` |
| M18 | US14 | Em Usuários, cadastrar uma conta nova (perfil Servidor pede o servidor) e entrar com ela | O login funciona e abre o perfil escolhido | Sim | `M18.png` |
| M19 | US17 | Abrir Ocorrências | A ocorrência do passo M10 aparece com placa, hora e porteiro | Sim | `M19.png` |
| M20 | US11 | Abrir o Painel | Mostra a ocupação atual e as entradas e saídas por turno | Sim | `M20.png` |

## 4. Testes exploratórios no tablet

Além do roteiro, o aplicativo foi percorrido tentando entradas erradas e situações incomuns. Nenhuma falha foi encontrada. Observação: depois de registrar uma entrada ou uma saída, o campo de placa é limpo para a próxima consulta, o que é proposital.

| Caso | O que foi feito | Esperado | O que aconteceu | Resultado | Print |
|---|---|---|---|---|---|
| E01 | Consultar `abc-1d23` (minúsculas e hífen) | A placa é normalizada e reconhecida | Mostrou `ABC1D23` e AUTORIZADO | Passou |  |
| E02 | Consultar `12` | Aviso de placa inválida | Cartão PLACA INVÁLIDA, com o formato esperado | Passou | `E02.png` |
| E03 | Registrar a entrada de `ABC1D23` duas vezes | Segunda entrada recusada | Mensagem "O veículo ABC1D23 já está dentro do câmpus" | Passou | `E03.png` |
| E04 | Registrar a saída de `MTO1A23`, que não entrou | Saída recusada | Mensagem "Não há entrada registrada para MTO1A23" | Passou |  |
| E05 | Fechar o aplicativo e abrir de novo | Dados mantidos e sessão encerrada | Voltou ao login; depois de entrar, os 2 veículos no câmpus continuavam | Passou |  |
| E06 | Sair e tocar em Voltar do sistema | Não volta a uma tela protegida | O aplicativo fechou, sem mostrar a tela do porteiro | Passou |  |
| E07 | Excluir o único administrador | Exclusão recusada | Mensagem "O sistema precisa de pelo menos um administrador" | Passou | `E08.png` |
| E08 | Cadastrar usuário com login `admin`, que já existe | Cadastro recusado | Mensagem "Já existe um usuário com esse login" | Passou | `E09.png` |
| E09 | Salvar o formulário de usuário vazio | Pede o nome | Mensagem "Informe o nome" | Passou |  |
| E10 | Cadastrar veículo com placa `ABC1D23`, já cadastrada | Cadastro recusado | Mensagem "Já existe um veículo com essa placa" | Passou | `E11.png` |
| E11 | Cadastrar veículo com placa `123` | Placa recusada | Mensagem "Placa inválida" | Passou |  |
| E12 | Cadastrar troca temporária sem escolher o servidor | Cadastro recusado | Mensagem "Escolha o servidor" | Passou |  |
| E13 | Liberar placa desconhecida com o formulário incompleto | Pede os dados que faltam | Mensagem "Informe modelo e cor", sem registrar a entrada | Passou |  |
| E14 | Consultar `AAA0000` depois de liberada | Passa a valer como troca temporária do dia | Cartão AUTORIZADO - TROCA TEMPORÁRIA, e a entrada repetida é recusada | Passou |  |
| E15 | Girar o tablet para a vertical | Telas se ajustam sem cortar conteúdo | Login, administrador, veículos e porteiro se reorganizam em uma coluna | Passou | `E15-porteiro-vertical.png` |
