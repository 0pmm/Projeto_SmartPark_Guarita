# Necessidades do Cliente

**SPG - SmartPark Guarita**
Versão 1.0, com as respostas da entrevista.

Este documento reúne as informações e os desejos do cliente sobre o processo de controle do estacionamento.

## 1. Cliente

Institutos Federais, administração do câmpus, responsável pela portaria e pelo estacionamento de docentes e servidores. No projeto, o cliente é representado pelo Prof. Fabio Santos, que atua como Product Owner.

## 2. Situação atual (informada pelo cliente no enunciado)

- O acesso de veículos de docentes e servidores é controlado por uma planilha compartilhada.
- O servidor informa modelo, cor e placa e recebe depois uma credencial física (cartão ou adesivo) para a portaria identificar o veículo.
- A planilha fica desatualizada: há trocas temporárias de veículo, carros alugados e uso eventual do carro de um familiar.

## 3. Dores observadas

| Nº | Dor | Quem é afetado |
|---|---|---|
| D1 | Conferência lenta na portaria: para checar uma placa é preciso abrir a planilha ou procurar numa lista impressa | Portaria |
| D2 | Cadastro rígido: o servidor que vem com outro veículo não consegue atualizar o registro com rapidez | Servidores |
| D3 | Sem informação sobre ocupação: ninguém sabe se o estacionamento lota em certos dias ou turnos | Administração |
| D4 | Credenciais físicas desbotam, caem ou são esquecidas | Servidores e portaria |

## 4. Respostas da entrevista

Respostas do professor ao e-mail da equipe (texto completo na [Ata de Reunião](Ata_Reuniao_Entrevista.md)):

| Tema | O que o cliente disse |
|---|---|
| Identificação do porteiro | Se o porteiro usar um app, é mandatório ele se credenciar |
| Cadastros | As motos entram. Os dados devem ser os mínimos necessários para o efetivo controle |
| Placa não autorizada | Se for servidor, deve ter um cadastro (nem que seja temporário) e ser liberado. Caso contrário, o porteiro deve acionar o superior |
| Aprovação da troca | Vale direto |
| Prazo da troca | Deve ser para o dia |
| Troca e veículo cadastrado | A troca soma-se ao cadastrado; o servidor pode ter 2 carros |
| Histórico | Pode ser guardado durante 2 anos |

## 5. Suposições da equipe

O que não foi perguntado ao cliente:

| Nº | Suposição |
|---|---|
| S1 | A portaria tem um tablet Android de uso exclusivo do aplicativo |
| S2 | Os turnos são manhã (6h às 12h), tarde (12h às 18h) e noite (18h às 6h) |
| S3 | O servidor usa o aplicativo no próprio tablet da portaria, entrando com a sua conta |
| S4 | Administrador e servidor também entram com login e senha: a equipe estendeu a exigência do porteiro a todos, para o app abrir só o que o perfil permite |
| S5 | A carga inicial de servidores e veículos é feita pelo administrador, sem importar a planilha atual |
| S6 | Os dados ficam só no aparelho, sem internet nem servidor |

## 6. Necessidades identificadas

Estas necessidades alimentam o Backlog do Produto e as histórias de usuário (`Historias_de_Usuario.md`).

- N1: conferir uma placa na portaria rapidamente, sem planilha nem lista impressa (D1, D4).
- N2: registrar a entrada e a saída dos veículos, com data, hora e o porteiro que atendeu.
- N3: todos se identificam com login e senha, e o aplicativo abre só o que o perfil permite.
- N4: manter o cadastro de servidores e veículos, carros e motos, com os dados mínimos (D2).
- N5: o servidor registra, ele mesmo, uma troca temporária de veículo para o dia, que vale direto e soma-se ao veículo cadastrado (D2).
- N6: liberar um servidor que não está cadastrado, com cadastro temporário, e acionar o superior nos demais casos, registrando a ocorrência.
- N7: informar a ocupação do estacionamento e o movimento por turno (D3).
- N8: guardar o histórico de entradas e saídas (com o porteiro de cada uma) por 2 anos.
- N9: proteger os dados pessoais (nome, placa, horários) conforme a LGPD, com acesso restrito por perfil.
