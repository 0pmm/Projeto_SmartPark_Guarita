# Roteiro da apresentação

**SPG - SmartPark Guarita**

Apresentação de até 10 minutos, com demonstração do app e dos documentos mais importantes (04/12/2026). O enunciado cita 10 minutos em dois trechos e 20 em outro; o roteiro usa 10, com folga para perguntas.

## Tempos

| Tempo | Slide | O que dizer |
|---|---|---|
| 0:30 | Capa | Nome do projeto, equipe e o cliente, o Prof. Fabio, como Product Owner |
| 1:00 | O problema | Planilha desatualizada: portaria lenta, cadastro rígido, sem números |
| 1:00 | A solução | App Android no tablet da portaria, com três perfis, tudo no próprio aparelho |
| 1:00 | A entrevista | Cada resposta do professor virou uma regra do app (Ata de Reunião) |
| 1:00 | Como construímos | SpinOff com Scrum; 17 histórias, 86 de 94 tarefas e 70 testes |
| 1:00 | Arquitetura | Telas, ViewModel, repositório e Room, com as regras no repositório |
| 3:00 | Demonstração | Roteiro abaixo, ao vivo no tablet |
| 0:40 | Segurança e LGPD | Senha com hash e sal, acesso identificado, dados só no aparelho, histórico de 2 anos |
| 0:40 | Qualidade | 55 testes de aceitação e 15 unitários passando |
| 0:30 | Limites e próximos passos | O que ficou fora do escopo e por quê |
| 0:30 | Equipe e perguntas | Agradecer e abrir para perguntas |

Total: cerca de 11 minutos falando; a demonstração é o trecho que pode ser encurtado.

## Roteiro da demonstração

Dados fictícios de exemplo (criados na primeira execução do app): porteiro com login `porteiro` e senha `1234`; placas `ABC1D23` (carro cadastrado), `MTO1A23` (moto cadastrada) e `AAA0000` (desconhecida).

1. **Porteiro:** escolher o perfil Porteiro, entrar com `porteiro` e `1234`. Consultar `ABC1D23` (cartão verde) e registrar a entrada.
2. **Placa desconhecida:** consultar `AAA0000` (cartão vermelho). Mostrar as duas opções. Escolher "É servidor: cadastrar e liberar", preencher e liberar. Depois, consultar outra placa desconhecida e escolher "Não é servidor: acionar o superior".
3. **Servidor:** voltar, escolher o perfil Servidor, escolher o nome e registrar a placa `BRA2E19` como troca temporária (motivo: "carro da esposa").
4. **Porteiro de novo:** consultar `BRA2E19`: aparece como "Autorizado - troca temporária", sem aprovação, válida até 23h59.
5. **Administrador:** abrir Ocorrências (a ocorrência do passo 2), Servidores (o cadastro temporário aparece marcado) e Painel (ocupação e movimento por turno).

Se o tablet falhar, usar o emulador. Antes de apresentar, apague os dados do app (Configurações do Android, Apps, SmartPark, Armazenamento, Limpar dados) para a demonstração começar do zero.

## Documentos para mostrar, se pedirem

- `Documentos/Ata_Reuniao_Entrevista.md`: perguntas, respostas e o efeito de cada uma.
- `Documentos/Historias_de_Usuario.md` e `Documentos/Testes_de_Aceitacao.md`: histórias e resultado dos testes.
- `Documentos/Modelo_Arquitetura.md`: camadas e modelo de dados.
- `Documentos/Quadro_de_Tarefas.md`: andamento do trabalho.

## Perguntas que podem aparecer

- **Por que não tem servidor ou nuvem?** O escopo do TAP excluiu isso, e o enunciado pede Room. O servidor usa o mesmo tablet da portaria.
- **Como a senha é protegida?** Guardamos só o hash SHA-256 com um sal aleatório, e há teste automático para isso.
- **O que acontece com uma troca temporária no dia seguinte?** Ela expira sozinha: vale até 23h59 do próprio dia.
- **E se o veículo cadastrado do servidor também for usado?** Continua autorizado, porque a troca soma-se ao cadastrado.
