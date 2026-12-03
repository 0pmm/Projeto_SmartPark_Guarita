# Issues, labels e milestones para criar no GitHub

Textos prontos para a equipe criar as issues (aba **Issues**, botão **New issue**) e organizar o quadro (aba **Projects**). Os testes de aceitação de cada história estão em `Historias_de_Usuario.md`, e as tarefas de cada sprint em `Quadro_de_Tarefas.md`.

## 1. Labels

Crie em Issues, **Labels**, **New label**.

| Label | Uso |
|---|---|
| `história` | História de usuário |
| `tarefa` | Tarefa técnica ou de processo |
| `documentação` | Documento do SpinOff |
| `bug` | Defeito encontrado |
| `prioridade: alta`, `prioridade: média`, `prioridade: baixa` | Ordem de entrega |
| `perfil: porteiro`, `perfil: administrador`, `perfil: servidor` | Quem usa a funcionalidade |

## 2. Milestones

Crie em Issues, **Milestones**, **New milestone**.

| Milestone | Data |
|---|---|
| Sprint 2 (Etapa 2) | 20/11/2026 |
| Sprint 3 (Etapa 3) | 27/11/2026 |
| Apresentação | 04/12/2026 |

## 3. Quadro (Projects)

Em **Projects**, **New project**, escolha o modelo **Board** e deixe as colunas **A fazer**, **Fazendo** e **Feito**, como no Quadro de Tarefas do SpinOff. Adicione as issues ao quadro.

## 4. Issues

Cada história tem o título, as labels, o milestone e o texto para colar. Os testes de aceitação estão na seção da história em `Documentos/Historias_de_Usuario.md`. A US08 não tem issue: foi removida porque a troca temporária vale direto.

| História | Título | Labels | Milestone | Texto |
|---|---|---|---|---|
| US01 | Consultar placa | `história`, `perfil: porteiro`, `prioridade: alta` | Sprint 2 | Como porteiro, eu quero digitar uma placa e ver na hora se o veículo está autorizado, de modo que eu não precise abrir planilha nem lista impressa |
| US02 | Registrar entrada | `história`, `perfil: porteiro`, `prioridade: alta` | Sprint 2 | Como porteiro, eu quero registrar a entrada de um veículo autorizado, de modo que fique guardado quem entrou, quando e por qual porteiro |
| US03 | Registrar saída | `história`, `perfil: porteiro`, `prioridade: alta` | Sprint 2 | Como porteiro, eu quero registrar a saída de um veículo, de modo que a lista de presentes e a ocupação fiquem corretas |
| US04 | Ver veículos presentes | `história`, `perfil: porteiro`, `prioridade: média` | Sprint 3 | Como porteiro, eu quero ver a lista de veículos que estão dentro do câmpus agora, de modo que eu saiba quem ainda não saiu |
| US05 | Gerenciar servidores | `história`, `perfil: administrador`, `prioridade: alta` | Sprint 2 | Como administrador, eu quero cadastrar, editar e excluir servidores, de modo que o cadastro fique sempre atualizado |
| US06 | Gerenciar veículos (carros e motos) | `história`, `perfil: administrador`, `prioridade: alta` | Sprint 2 | Como administrador, eu quero cadastrar, editar e excluir os veículos de um servidor, informando se é carro ou moto, de modo que a portaria consulte placas confiáveis |
| US07 | Cadastrar troca temporária | `história`, `perfil: administrador`, `prioridade: alta` | Sprint 3 | Como administrador, eu quero cadastrar uma troca temporária de veículo para o dia, de modo que a placa seja autorizada hoje, além do veículo cadastrado |
| US09 | Registrar troca temporária | `história`, `perfil: servidor`, `prioridade: média` | Sprint 3 | Como servidor, eu quero registrar uma troca temporária informando placa, tipo, modelo, cor e motivo, de modo que eu entre com outro veículo hoje sem mexer no cadastro |
| US10 | Acompanhar os registros | `história`, `perfil: servidor`, `prioridade: baixa` | Sprint 3 | Como servidor, eu quero ver as trocas que já registrei e se ainda estão valendo, de modo que eu saiba até quando o veículo está autorizado |
| US11 | Ver ocupação atual | `história`, `perfil: administrador`, `prioridade: média` | Sprint 3 | Como administrador, eu quero ver quantos veículos estão no estacionamento agora, de modo que eu acompanhe a lotação |
| US12 | Ver entradas e saídas por turno | `história`, `perfil: administrador`, `prioridade: baixa` | Sprint 3 | Como administrador, eu quero ver as entradas e saídas por turno (manhã, tarde e noite), de modo que eu saiba em quais períodos o estacionamento lota |
| US13 | Entrar no aplicativo com login | `história`, `prioridade: alta` | Sprint 3 | Como usuário, eu quero entrar com o meu login e senha, de modo que o app abra só o que o meu perfil pode usar e cada entrada e saída fique registrada em nome do porteiro |
| US14 | Gerenciar usuários | `história`, `perfil: administrador`, `prioridade: alta` | Sprint 3 | Como administrador, eu quero cadastrar, editar e excluir usuários e definir o perfil de cada um, de modo que só quem está cadastrado use o aplicativo |
| US15 | Liberar servidor não cadastrado | `história`, `perfil: porteiro`, `prioridade: alta` | Sprint 3 | Como porteiro, eu quero fazer um cadastro temporário de um servidor cuja placa não está autorizada e liberar a entrada, de modo que ele entre sem esperar o administrador |
| US16 | Acionar o superior | `história`, `perfil: porteiro`, `prioridade: média` | Sprint 3 | Como porteiro, eu quero registrar uma ocorrência quando a placa não autorizada não é de servidor, de modo que o superior seja acionado e fique um registro |
| US17 | Consultar ocorrências | `história`, `perfil: administrador`, `prioridade: baixa` | Sprint 3 | Como administrador, eu quero ver as ocorrências registradas na portaria, de modo que eu saiba quais veículos não autorizados apareceram |
| US18 | Guardar o histórico por 2 anos | `história`, `prioridade: média` | Sprint 3 | O histórico de entradas, saídas e ocorrências é guardado por 2 anos e depois apagado, como o cliente pediu |

### Tarefas de processo

| Título | Labels | Milestone | Texto |
|---|---|---|---|
| Criar o projeto Android e definir a arquitetura | `tarefa`, `prioridade: alta` | Sprint 2 | Projeto no Android Studio (Kotlin, Compose e Room), pacotes em camadas, navegação e banco inicial com dados fictícios. Ver `Documentos/Modelo_Arquitetura.md` |
| Testes de sistema e correção de defeitos | `tarefa`, `prioridade: alta` | Sprint 3 | Executar os testes de sistema no emulador e no tablet, corrigir os defeitos e registrar as evidências (prints) |
| Relatório de código, .apk e documentos finais | `tarefa`, `documentação`, `prioridade: alta` | Sprint 3 | Gerar o `.apk` e o `.zip`, o relatório de código, o Checklist de Projeto, a Ata da revisão final e o Backlog do Produto atualizado |
| Apresentação final | `tarefa`, `documentação`, `prioridade: alta` | Apresentação | Preparar e ensaiar a apresentação (a duração será confirmada com o professor), com demonstração no emulador ou no celular |
