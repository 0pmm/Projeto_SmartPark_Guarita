# Roteiro da apresentação

**SPG - SmartPark Guarita**

Apresentação de até 10 minutos, com demonstração do app e dos documentos mais importantes (04/12/2026). O enunciado cita 10 minutos em dois trechos e 20 em outro; o roteiro usa 10, com folga para perguntas.

## Tempos

| Tempo | Slide | O que dizer |
|---|---|---|
| 0:30 | Capa | Nome do projeto, equipe e o cliente, o Prof. Fabio, como Product Owner |
| 1:00 | O problema | Planilha desatualizada: portaria lenta, cadastro rígido, sem números |
| 1:00 | A solução | App Android no tablet da portaria, com três perfis, login único e tudo no próprio aparelho |
| 1:00 | A entrevista | Cada resposta do professor virou uma regra do app (Ata de Reunião) |
| 1:00 | Como construímos | SpinOff com Scrum; 17 histórias, tarefas do quadro e 75 testes |
| 1:00 | Arquitetura | Telas, ViewModel, repositório e Room, com as regras no repositório |
| 3:00 | Demonstração | Roteiro abaixo, ao vivo no tablet |
| 0:40 | Segurança e LGPD | Senha com hash e sal, acesso identificado, dados só no aparelho, histórico de 2 anos |
| 0:40 | Qualidade | 60 testes de aceitação e 15 unitários passando |
| 0:30 | Limites e próximos passos | O que ficou fora do escopo e por quê |
| 0:30 | Equipe e perguntas | Agradecer e abrir para perguntas |

Total: cerca de 11 minutos falando; a demonstração é o trecho que pode ser encurtado.

## Antes de apresentar

- Tablet carregado, com brilho alto e a rotação na horizontal. Em Configurações, deixe a tela ligada enquanto carrega, ou toque nela de vez em quando.
- Apague os dados do app para a demonstração começar do zero: Configurações do Android, Apps, SmartPark Guarita, Armazenamento, Limpar dados. Ao abrir de novo, o app recria os dados de exemplo.
- Abra o app uma vez e confira que está no login.
- Deixe os prints de `Documentos/evidencias/` abertos no computador, como plano B.

Contas e placas fictícias de exemplo: `porteiro` e `1234` (porteiro), `professor` e `1234` (servidor) e `admin` e `admin` (administrador). Placas: `ABC1D23` (carro cadastrado), `MTO1A23` (moto cadastrada) e `AAA0000` (desconhecida).

Dica ao digitar: depois de escrever a placa, toque em Consultar (ou na tecla de confirmar do teclado). Se o teclado cobrir um botão, feche-o com o botão Voltar do sistema.

## Roteiro da demonstração (3 minutos)

| Tempo | Passo | O que fazer | O que aparece | O que dizer |
|---|---|---|---|---|
| 0:20 | 1. Login | Entrar com `porteiro` e `1234` | A tela do porteiro, com o nome dele no título | Um login só: o app já sabe o perfil e não pergunta quem é a pessoa |
| 0:30 | 2. Consulta | Consultar `ABC1D23` e registrar a entrada | Cartão verde "Autorizado" com o servidor, e o contador sobe para 1 | A consulta é feita pela placa, na hora, direto do cadastro |
| 0:40 | 3. Placa desconhecida | Consultar `AAA0000` | Cartão vermelho, entrada bloqueada e duas opções | Segue a resposta do professor: servidor ou não |
| | | "É servidor: cadastrar e liberar": nome, matrícula, modelo, cor e motivo, e liberar | Entrada registrada | Cadastro temporário e troca do dia, tudo de uma vez |
| | | Consultar `ZZZ9Z99` e "Não é servidor: acionar o superior" | Pede confirmação, depois mostra que a ocorrência foi registrada | Fica registrado para o administrador |
| 0:40 | 4. Servidor | Sair, entrar com `professor` e `1234`, registrar a troca `BRA2E19` (motivo: carro da esposa) | A tela do servidor, e o registro com a etiqueta "Ativa", válido até 23h59 | O servidor mesmo registra, sem aprovação, e só vale hoje |
| | | Sair, entrar como `porteiro` e consultar `BRA2E19` | "Autorizado - troca temporária" | A portaria enxerga a troca na hora |
| 0:50 | 5. Administrador | Sair, entrar com `admin` e `admin` | Menu com seis áreas | O administrador tem o que o porteiro e o servidor não têm |
| | | Ocorrências, Servidores, Usuários e Painel | A ocorrência do passo 3, o cadastro temporário marcado, as contas com perfil e as barras por turno | Tudo o que aconteceu na demonstração já está nos números |

Se faltar tempo, corte o passo 4 e mostre só a consulta da troca com o porteiro.

## Plano B

Se o tablet travar ou não ligar, mostre os prints, na ordem: `M02.png`, `M03.png`, `M04.png`, `M09.png`, `M10.png`, `M12.png`, `M13.png`, `M14.png`, `M19.png` e `M20.png`. Eles são do próprio tablet e seguem a mesma sequência. Se for usar o emulador, os passos são os mesmos.
## Documentos para mostrar, se pedirem

- `Documentos/Ata_Reuniao_Entrevista.md`: perguntas, respostas e o efeito de cada uma.
- `Documentos/Historias_de_Usuario.md` e `Documentos/Testes_de_Aceitacao.md`: histórias e resultado dos testes.
- `Documentos/Modelo_Arquitetura.md`: camadas e modelo de dados.
- `Documentos/Quadro_de_Tarefas.md`: andamento do trabalho.

## Perguntas que podem aparecer

- **Por que não tem servidor ou nuvem?** O escopo do TAP excluiu isso, e o enunciado pede Room. O servidor usa o mesmo tablet da portaria.
- **Como a senha é protegida?** Guardamos só o hash SHA-256 com um sal aleatório, e há teste automático para isso.
- **Como o app sabe o que cada um pode ver?** Cada conta tem um perfil (porteiro, administrador ou servidor). Ao entrar, o app abre a tela do perfil e não mostra as outras.
- **O que acontece com uma troca temporária no dia seguinte?** Ela expira sozinha: vale até 23h59 do próprio dia.
- **E se o veículo cadastrado do servidor também for usado?** Continua autorizado, porque a troca soma-se ao cadastrado.
