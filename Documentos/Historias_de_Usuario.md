# Histórias de Usuário: SmartPark Guarita (SPG)

Versão 1.0, com as respostas da entrevista. Formato do template SpinOff: descrição, testes de aceitação e protótipo. Todos os dados abaixo são fictícios.

## Resumo

| Nº | Perfil | História | Prioridade | Situação |
|---|---|---|---|---|
| US01 | Porteiro | Consultar placa | Alta | Implementada |
| US02 | Porteiro | Registrar entrada | Alta | Implementada |
| US03 | Porteiro | Registrar saída | Alta | Implementada |
| US04 | Porteiro | Ver veículos presentes | Média | Implementada |
| US05 | Administrador | Gerenciar servidores | Alta | Implementada |
| US06 | Administrador | Gerenciar veículos (carros e motos) | Alta | Implementada |
| US07 | Administrador | Cadastrar troca temporária | Alta | Implementada |
| US08 | Administrador | Aprovar ou recusar solicitação | Média | Removida: a troca vale direto |
| US09 | Servidor | Registrar troca temporária | Média | Implementada |
| US10 | Servidor | Acompanhar os registros | Baixa | Implementada |
| US11 | Administrador | Ver ocupação atual | Média | Implementada |
| US12 | Administrador | Ver entradas e saídas por turno | Baixa | Implementada |
| US13 | Todos | Entrar no aplicativo com login | Alta | Implementada |
| US14 | Administrador | Gerenciar usuários | Alta | Implementada |
| US15 | Porteiro | Liberar servidor não cadastrado | Alta | Implementada |
| US16 | Porteiro | Acionar o superior | Média | Implementada |
| US17 | Administrador | Consultar ocorrências | Baixa | Implementada |
| US18 | Sistema | Guardar o histórico por 2 anos | Média | Implementada |

"Implementada" quer dizer que a funcionalidade existe no app e que os testes automáticos de aceitação dela passaram. O resultado de cada caso está em [Testes_de_Aceitacao.md](Testes_de_Aceitacao.md), junto com o roteiro dos testes de tela no tablet.

---

## US01 - Consultar placa

**Descrição:** Como porteiro, eu quero digitar uma placa e ver na hora se o veículo está autorizado, de modo que eu não precise abrir planilha nem lista impressa.

Pré-condição: porteiro logado.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Veículo cadastrado | `ABC1D23` | "Autorizado" com o nome do servidor |
| 02 | Moto cadastrada | `MTO1A23` | "Autorizado" |
| 03 | Placa desconhecida | `AAA0000` | "Não autorizado", com as opções de liberar o servidor ou acionar o superior |
| 04 | Troca do dia | placa com troca registrada hoje | "Autorizado - troca temporária", com a validade |
| 05 | Troca soma-se ao veículo cadastrado | `ABC1D23` com troca de outra placa do mesmo servidor | As duas placas aparecem como autorizadas |
| 06 | Troca vencida | placa com troca de ontem | "Não autorizado" |
| 07 | Placa inválida | `12` | "Placa inválida" |

## US02 - Registrar entrada

**Descrição:** Como porteiro, eu quero registrar a entrada de um veículo autorizado, de modo que fique guardado quem entrou, quando e por qual porteiro.

Pré-condição: placa consultada e autorizada.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Entrada de veículo autorizado | placa autorizada | Registro com data, hora e o nome do porteiro logado |
| 02 | Entrada de veículo não autorizado | placa não autorizada | O botão de entrada fica desativado |
| 03 | Entrada duplicada | placa que já está dentro | "O veículo já está dentro do câmpus" |

## US03 - Registrar saída

**Descrição:** Como porteiro, eu quero registrar a saída de um veículo, de modo que a lista de presentes e a ocupação fiquem corretas.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Saída de veículo presente | placa que está dentro | Saída registrada com data e hora |
| 02 | Saída de veículo que não entrou | placa sem entrada aberta | "Não há entrada registrada" |
| 03 | Porteiro da saída | saída registrada por outro porteiro | O registro guarda quem registrou a entrada e quem registrou a saída |

## US04 - Ver veículos presentes

**Descrição:** Como porteiro, eu quero ver a lista de veículos que estão dentro do câmpus agora, de modo que eu saiba quem ainda não saiu.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Lista com veículos dentro | 2 entradas e 1 saída | Só o veículo sem saída |
| 02 | Lista vazia | nenhuma entrada em aberto | "Não há veículos no câmpus no momento" |

## US05 - Gerenciar servidores

**Descrição:** Como administrador, eu quero cadastrar, editar e excluir servidores, de modo que o cadastro fique sempre atualizado.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Cadastrar servidor | nome e matrícula | Servidor na lista |
| 02 | Campo obrigatório vazio | nome em branco | Mensagem de campo obrigatório |
| 03 | Matrícula repetida | matrícula já cadastrada | "Já existe um servidor com essa matrícula" |
| 04 | Editar servidor | novo nome | Dado atualizado |
| 05 | Excluir servidor | servidor com veículos | Pede confirmação e exclui também os veículos e as trocas dele |

## US06 - Gerenciar veículos (carros e motos)

**Descrição:** Como administrador, eu quero cadastrar, editar e excluir os veículos de um servidor, informando se é carro ou moto, de modo que a portaria consulte placas confiáveis.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Cadastrar carro | placa, tipo Carro, modelo, cor, servidor | Veículo na lista |
| 02 | Cadastrar moto | placa, tipo Moto, modelo, cor, servidor | Veículo na lista, com o tipo Moto |
| 03 | Placa inválida | `AB-1` | "Placa inválida" |
| 04 | Placa repetida | placa já cadastrada | "Já existe um veículo com essa placa" |
| 05 | Sem servidor | nenhum servidor escolhido | "Escolha o servidor dono do veículo" |

## US07 - Cadastrar troca temporária

**Descrição:** Como administrador, eu quero cadastrar uma troca temporária de veículo para o dia, de modo que a placa seja autorizada hoje, além do veículo cadastrado.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Cadastrar troca | servidor, placa, tipo, modelo, cor, motivo | Troca "Ativa", válida até 23h59 de hoje |
| 02 | Campo obrigatório vazio | motivo em branco | "Informe o motivo" |
| 03 | Expiração | consulta no dia seguinte | A placa volta a aparecer como não autorizada e a troca como "Expirada" |
| 04 | Excluir troca | troca existente | Pede confirmação e remove a autorização |

## US08 - Aprovar ou recusar solicitação (removida)

O professor respondeu que a solicitação do servidor "vale direto". Por isso não existe mais aprovação pelo administrador, e esta história foi removida.

## US09 - Registrar troca temporária

**Descrição:** Como servidor, eu quero registrar uma troca temporária informando placa, tipo, modelo, cor e motivo, de modo que eu entre com outro veículo hoje sem mexer no cadastro.

Pré-condição: o servidor entrou com a sua conta (perfil Servidor).

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Registro completo | `BRA2E19`, Carro, Onix, prata, "carro da esposa" | Troca "Ativa" na lista do servidor, valendo até 23h59 de hoje |
| 02 | Campo obrigatório vazio | motivo em branco | Mensagem de campo obrigatório |
| 03 | Vale direto | consulta da placa no perfil Porteiro | "Autorizado - troca temporária", sem passar pelo administrador |

## US10 - Acompanhar os registros

**Descrição:** Como servidor, eu quero ver as trocas que já registrei e se ainda estão valendo, de modo que eu saiba até quando o veículo está autorizado.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Ver os registros | trocas de hoje e de dias anteriores | Cada troca mostra "Ativa" ou "Expirada" e a validade |
| 02 | Sem registros | servidor sem trocas | "Você ainda não registrou nenhuma troca" |

## US11 - Ver ocupação atual

**Descrição:** Como administrador, eu quero ver quantos veículos estão no estacionamento agora, de modo que eu acompanhe a lotação.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Contagem atual | 5 entradas e 2 saídas | 3 veículos |
| 02 | Sem registros | nenhuma entrada | 0 veículos |

## US12 - Ver entradas e saídas por turno

**Descrição:** Como administrador, eu quero ver as entradas e saídas por turno (manhã, tarde e noite), de modo que eu saiba em quais períodos o estacionamento lota.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Agrupar por turno | entradas às 8h, 14h e 20h | Uma entrada em cada turno |
| 02 | Turno sem movimento | nenhum registro à noite | Noite com 0 |

## US13 - Entrar no aplicativo com login

**Descrição:** Como usuário do aplicativo (porteiro, administrador ou servidor), eu quero entrar com o meu login e senha, de modo que o app já abra só o que o meu perfil pode usar, e cada entrada e saída fique registrada em nome do porteiro.

Dados de exemplo: `admin` e `admin` (administrador), `porteiro` e `1234` (porteiro), `professor` e `1234` (servidor).

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Login do porteiro | `porteiro` e `1234` | Abre a tela do porteiro, com o nome dele no título |
| 02 | Senha errada | `porteiro` e `0000` | "Login ou senha incorretos" |
| 03 | Login sem diferenciar maiúsculas | ` PORTEIRO ` e `1234` | Entra normalmente |
| 04 | Nome no registro | entrada registrada depois do login do porteiro | O registro e a lista de presentes mostram o nome do porteiro logado |
| 05 | Login do administrador | `admin` e `admin` | Abre o menu do administrador |
| 06 | Login do servidor | `professor` e `1234` | Abre direto a tela do servidor, com o nome dele |
| 07 | Campos vazios | login ou senha em branco | O botão Entrar fica desativado |
| 08 | Sair | tocar em Sair | Volta ao login, e o próximo usuário não herda o perfil anterior |

## US14 - Gerenciar usuários

**Descrição:** Como administrador, eu quero cadastrar, editar e excluir usuários e definir o perfil de cada um, de modo que só quem está cadastrado use o aplicativo e cada um veja só o que o perfil permite.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Cadastrar porteiro | nome, login e senha de 4 ou mais caracteres, perfil Porteiro | Usuário na lista, que já consegue entrar |
| 02 | Login repetido | login já usado | "Já existe um usuário com esse login" |
| 03 | Senha curta | senha de 2 caracteres | "A senha precisa ter pelo menos 4 caracteres" |
| 04 | Editar sem trocar a senha | nome novo, senha vazia | Nome atualizado, a senha antiga continua valendo |
| 05 | Excluir usuário | usuário existente | Ele não consegue mais entrar |
| 06 | Senha protegida | usuário cadastrado | A senha não fica guardada em texto, só o hash |
| 07 | Conta de servidor | perfil Servidor sem escolher o servidor | "Escolha o servidor a que esta conta pertence" |
| 08 | Único administrador | excluir o único administrador | "O sistema precisa de pelo menos um administrador" |
| 09 | Excluir servidor | servidor que tem conta | A conta dele também é excluída |
## US15 - Liberar servidor não cadastrado

**Descrição:** Como porteiro, eu quero fazer um cadastro temporário de um servidor cuja placa não está autorizada e liberar a entrada, de modo que ele entre sem esperar o administrador.

Pré-condição: consulta de uma placa que resultou em "Não autorizado".

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Liberar servidor novo | nome, matrícula nova, tipo, modelo, cor e motivo | Entrada registrada e o servidor aparece na lista como "Cadastro temporário" |
| 02 | Servidor que já existe | matrícula já cadastrada | Reaproveita o servidor, sem duplicar, e registra a entrada |
| 03 | Campo obrigatório vazio | matrícula em branco | "Informe a matrícula" e nada é registrado |
| 04 | Valida só hoje | consulta da mesma placa no dia seguinte | "Não autorizado" |
| 05 | Administrador efetiva o cadastro | toque em "Efetivar" no servidor temporário | O servidor deixa de ser "Cadastro temporário" |

## US16 - Acionar o superior

**Descrição:** Como porteiro, eu quero registrar uma ocorrência quando a placa não autorizada não é de servidor, de modo que o superior seja acionado e fique um registro.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Acionar o superior | placa não autorizada, confirmar | "Ocorrência registrada", com o aviso para acionar o superior |
| 02 | Sem entrada | depois de acionar o superior | O veículo não entra na lista de presentes |

## US17 - Consultar ocorrências

**Descrição:** Como administrador, eu quero ver as ocorrências registradas na portaria, de modo que eu saiba quais veículos não autorizados apareceram.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Ver ocorrências | ocorrência registrada na US16 | Aparece com placa, data, hora e porteiro |
| 02 | Sem ocorrências | nenhuma registrada | "Nenhuma ocorrência registrada" |

## US18 - Guardar o histórico por 2 anos

**Descrição:** Como cliente, eu quero que o histórico de entradas, saídas e ocorrências seja guardado por 2 anos, de modo que o app cumpra a regra da LGPD sobre o prazo de guarda.

| Nr. | Funcionalidade/Comportamento | Entradas | Resultado esperado |
|---|---|---|---|
| 01 | Limite de 2 anos | data de hoje | O limite do histórico é a mesma data, 2 anos antes (teste automático `ValidadeTest`) |
| 02 | Limpeza | registros com mais de 2 anos | São apagados ao abrir o aplicativo |
| 03 | Limpeza das trocas | trocas temporárias com mais de 2 anos | São apagadas junto com o histórico |
