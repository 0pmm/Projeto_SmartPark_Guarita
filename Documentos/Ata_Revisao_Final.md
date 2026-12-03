# Ata de Reunião: revisão final (Sprint 3)

**SPG - SmartPark Guarita**

> **Rascunho.** Antes de entregar, a equipe confirma a data, quem esteve presente e preenche a coluna "O que fez" de cada integrante. Depois, apague este aviso.

Registro da revisão final do produto (Etapa 3: produto final) e preparação da apresentação de 04/12/2026.

## Identificação

| Campo | Valor |
|---|---|
| Fase | Transição, revisão final |
| Data | a preencher |
| Local | a preencher (presencial no câmpus ou on-line) |
| Redator | a preencher |
| Projeto | SPG - SmartPark Guarita |

## Participantes e o que cada um fez no sprint

| Participante | Papel | Presente | O que fez no Sprint 3 |
|---|---|---|---|
| Pedro Henrique Modesto Marchiotto | Scrum Master e desenvolvedor | a confirmar | a preencher |
| Lucas Verissimo Carvalho | Requisitos e testes | a confirmar | a preencher |
| Gustavo Carvalho | Interface (Compose) e protótipo | a confirmar | a preencher |
| Vitor Saviolli Gonsalez | Persistência (Room) e regras de negócio | a confirmar | a preencher |
| Gustavo Silva Guimarães de Brito | Documentação, ViewModel e repositório, Painel, testes | a confirmar | a preencher |

## Objetivo da reunião

Revisar o produto final contra as respostas do cliente na entrevista, conferir as entregas da Etapa 3 e atualizar o Backlog do Produto.

## O que foi entregue

| Item | Resultado |
|---|---|
| US04, US07, US09 a US18 | Feitas (ver [Backlog do Produto](Backlog_do_Produto.md)) |
| US08 | Removida: a troca temporária vale direto, sem aprovação |
| Testes automáticos | 63 de 63 testes de aceitação e 15 de 15 unitários passaram em 03/12/2026, já com os 3 casos novos (ver abaixo) |
| Testes de tela no tablet | 20 de 20 passos do roteiro ([Testes_de_Aceitacao.md](Testes_de_Aceitacao.md)) |
| Relatório de código | [Relatorio_de_Codigo.md](Relatorio_de_Codigo.md) |
| Checklist de Projeto | [Checklist_de_Projeto.md](Checklist_de_Projeto.md) |
| `.apk` e `.zip` do projeto | Gerados em 03/12/2026 (T3.61): `SmartParkGuarita.apk` e `SmartParkGuarita_projeto.zip` |

## Conferência com as respostas do cliente

| Resposta do professor | Como o app atende |
|---|---|
| O porteiro precisa se credenciar | Login com senha (hash e sal); a entrada e a saída guardam, cada uma, o porteiro que a registrou |
| Motos entram; dados mínimos | Veículo com tipo carro ou moto; só nome, matrícula, placa, modelo e cor |
| Servidor não cadastrado: cadastro temporário e liberação; senão, acionar o superior | Porteiro libera com cadastro temporário ou registra a ocorrência; o administrador pode efetivar o cadastro temporário |
| A troca vale direto | Sem aprovação do administrador |
| A troca vale para o dia | Vale até 23h59 do dia do registro |
| A troca soma-se ao veículo ("posso ter 2 carros") | O veículo cadastrado continua autorizado; o servidor pode ter mais de um veículo |
| Histórico por 2 anos | Entradas, saídas, ocorrências e trocas com mais de 2 anos são apagadas ao abrir o app |

## Ajustes feitos na revisão

A revisão encontrou três pontos, já corrigidos no código e nos documentos:

1. A saída não guardava o porteiro que a registrou, embora a Ata da entrevista dissesse que sim. Agora o registro tem o campo `porteiroSaida` (teste `us03_n03`).
2. O cadastro temporário feito pelo porteiro não tinha como virar definitivo. O administrador agora tem o botão "Efetivar" na lista de servidores (teste `us15_n05`).
3. As trocas temporárias, que guardam placa e motivo, não entravam na limpeza de 2 anos. Agora entram (teste `us18_n03`).

## Revisão do processo

| Pergunta | Resposta da equipe |
|---|---|
| O que funcionou bem? | a preencher |
| O que atrapalhou? | a preencher |
| O que faríamos diferente? | a preencher |

## Backlog do Produto atualizado

| Id | Item | Status |
|---|---|---|
| P07 | Testes de sistema e correção de defeitos | Testes automáticos passando (78 de 78); falta o teste de sistema no tablet com a versão final (T3.58) |
| P08 | Relatório de código, `.apk`, Checklist de Projeto e Ata final | Relatório, Checklist e `.apk` feitos; falta concluir esta Ata |
| P09 | Apresentação final com demonstração | 04/12/2026 |

## Pendências

| Nº | Pendência | Responsável | Data |
|---|---|---|---|
| 1 | Instalar o `.apk` final no tablet, repetir o roteiro de tela (T3.58) e enviar o `.apk` e o `.zip` no Moodle | a definir | antes de 04/12/2026 |
| 2 | Ensaiar a apresentação (até 10 minutos) | todos | antes de 04/12/2026 |

## Próxima reunião

Apresentação final ao cliente, em 04/12/2026.
