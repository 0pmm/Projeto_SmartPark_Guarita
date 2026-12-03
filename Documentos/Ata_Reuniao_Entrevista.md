# Ata de Reunião: entrevista com o cliente

**SPG - SmartPark Guarita**

Registro da entrevista com o cliente, feita por e-mail.

## Identificação

| Campo | Valor |
|---|---|
| Fase da entrevista | Rodada 1, execução (por e-mail) |
| Data | 03/12/2026 (resposta do professor às 09h54) |
| Local | por e-mail |
| Redator | Gustavo Silva Guimarães de Brito |
| Projeto | SPG - SmartPark Guarita |

## Participantes

| Participante | Presente | Área / Empresa |
|---|---|---|
| Prof. Fabio Santos (Product Owner) | Sim, respondeu por e-mail | IFSP, disciplina PDIM |
| Pedro Henrique Modesto Marchiotto | Sim, em cópia | Equipe SPG |
| Lucas Verissimo Carvalho | Sim, em cópia | Equipe SPG |
| Gustavo Carvalho | Sim, em cópia | Equipe SPG |
| Vitor Saviolli Gonsalez | Sim, em cópia | Equipe SPG |
| Gustavo Silva Guimarães de Brito | Sim, em cópia | Equipe SPG |

## Objetivo da reunião

Levantar os requisitos iniciais do aplicativo SmartPark Guarita: quem usa, o que é cadastrado, as regras da portaria e das trocas temporárias, e a guarda dos dados.

## Assuntos

As perguntas foram enviadas em um único e-mail da equipe. As respostas abaixo são as do professor, copiadas do e-mail.

| Nº | Assunto/Pergunta | Resposta |
|---|---|---|
| 1 | É necessário identificar qual porteiro registrou cada entrada/saída (login próprio) ou o tablet é compartilhado? | Se o porteiro usar um app, é mandatório ele se credenciar. |
| 2 | Quais dados de servidor e de veículo são obrigatórios (nome, matrícula, placa, modelo, cor)? Motos entram no controle? | Sim, as motos entram. Os dados devem ser os mínimos necessários para o efetivo controle. |
| 3 | Quando a placa for "não autorizada", o app só avisa ou o porteiro pode registrar a ocorrência/liberar a entrada? | Se for servidor, deve ter um cadastro (nem que seja temporário) e ser liberado. Caso contrário, o porteiro deve acionar o superior. |
| 4 | A solicitação do servidor precisa de aprovação do Administrador ou vale direto? | Vale direto. |
| 5 | Qual o prazo máximo de uma troca temporária? Ela pode ser pedida para data futura? | Deve ser para o dia. |
| 6 | A troca substitui o veículo cadastrado no período ou se soma a ele? | Deve ser somando, eu posso ter 2 carros. |
| 7 | Por quanto tempo o histórico de entradas e saídas deve ser guardado? | Pode ser durante 2 anos. |

## Decisões e efeito no projeto

| Resposta | O que muda no aplicativo e nos documentos |
|---|---|
| 1 | O porteiro precisa entrar com login e senha. A equipe estendeu o login a todos os perfis: o aplicativo abre só o que o perfil da conta permite. O administrador cadastra os usuários. Cada entrada e cada saída guarda o nome do porteiro que a registrou (US03, US13, US14) |
| 2 | O veículo passa a ter o tipo, carro ou moto. Servidor e veículo guardam só os dados mínimos: nome e matrícula; placa, tipo, modelo e cor (US06) |
| 3 | Placa não autorizada de servidor: o porteiro faz um cadastro temporário e libera a entrada (US15). De outra pessoa: o porteiro registra a ocorrência e aciona o superior (US16, US17). Depois, o administrador pode efetivar o cadastro temporário |
| 4 | A solicitação do servidor passa a valer na hora. A aprovação pelo administrador deixa de existir (US08 removida; US09 ajustada) |
| 5 | A troca temporária vale só para o dia, de agora até as 23h59. A equipe entendeu que não há troca para data futura |
| 6 | A troca soma-se ao veículo cadastrado: os dois continuam autorizados no dia. O servidor também pode ter mais de um veículo cadastrado |
| 7 | Entradas, saídas, ocorrências e trocas temporárias com mais de 2 anos são apagadas automaticamente quando o app abre (US18) |

## Suposições da equipe

O que não foi perguntado vira suposição da equipe e fica registrado aqui:

- Os turnos do painel são manhã (6h às 12h), tarde (12h às 18h) e noite (18h às 6h).
- O servidor usa o aplicativo no próprio tablet da portaria, entrando com a sua conta.
- O administrador e o servidor também entram com login e senha. O professor só exigiu a identificação do porteiro, e a equipe estendeu a regra a todos.
- Os dados ficam só no aparelho, sem internet nem servidor, e o app funciona sem conexão.
- A carga inicial de servidores e veículos é feita pelo administrador, sem importar a planilha atual.
- Não há controle de limite de vagas nem de vagas exclusivas.

## Pendências

| Nº | Pendência | Responsável | Data |
|---|---|---|---|
| 1 | Confirmar com o professor, se houver nova rodada, os horários dos turnos | a definir | a definir |

## Próxima reunião

Aprovar o entendimento e a ata com o cliente, na apresentação final (04/12/2026).
