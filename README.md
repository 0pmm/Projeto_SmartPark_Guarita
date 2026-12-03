# SmartPark Guarita (SPG)

Aplicativo Android para o tablet da portaria que substitui a planilha compartilhada e as credenciais físicas no controle do estacionamento do câmpus.

Projeto final de Programação de Dispositivos Móveis (PDIM), BCC, IFSP, 2026-2. Desenvolvido com o processo ágil [SpinOff](http://arum.tec.br/SpinOff/index.htm).

## Perfis

- **Porteiro:** consulta a placa (autorizado, não autorizado ou troca temporária do dia), registra entrada e saída, vê os veículos presentes, libera o servidor não cadastrado ou aciona o superior.
- **Administrador:** cadastra servidores, veículos (carros e motos), trocas temporárias e usuários, e acompanha as ocorrências e o painel de ocupação por turno.
- **Servidor/Professor:** registra uma troca temporária para o dia, que vale direto e soma-se ao veículo cadastrado, e acompanha os registros.

Todos entram com login e senha na primeira tela, e o aplicativo já abre o perfil da conta.

## Tecnologias

Kotlin, Jetpack Compose e Room (persistência local). Arquitetura em camadas: tela, ViewModel, repositório e Room.

## Equipe

- Pedro Henrique Modesto Marchiotto: Scrum Master e desenvolvedor
- Lucas Verissimo Carvalho: requisitos e testes
- Gustavo Carvalho: interface (Compose) e protótipo
- Vitor Saviolli Gonsalez: persistência (Room) e regras de negócio
- Gustavo Silva Guimarães de Brito: documentação (SpinOff), ViewModel e repositório, Painel, testes e demonstração

Product Owner: Prof. Fabio Santos.

## Acompanhamento

- [Backlog do Produto](Documentos/Backlog_do_Produto.md): lista priorizada de histórias e tarefas.
- [Quadro de Tarefas](Documentos/Quadro_de_Tarefas.md): tarefas dos sprints, com caixas para marcar o que está pronto.
- [Histórias de Usuário](Documentos/Historias_de_Usuario.md): descrição e testes de aceitação.

Prazos: Etapa 3 em 27/11/2026 e apresentação em 04/12/2026.

## Documentos

Tudo está em [`Documentos/`](Documentos/), organizado por artefato do SpinOff.

| Documento | Arquivo |
|---|---|
| Termo de Abertura do Projeto | [TAP_SmartPark_Guarita_v0.1.pdf](Documentos/TAP_SmartPark_Guarita_v0.1.pdf), [TAP_v1.md](Documentos/TAP_v1.md) |
| Visão | [Visao.md](Documentos/Visao.md) |
| Necessidades do Cliente | [Necessidades_do_Cliente.md](Documentos/Necessidades_do_Cliente.md) |
| Perguntas da entrevista | [Entrevista_Perguntas.md](Documentos/Entrevista_Perguntas.md) |
| Ata de Reunião (entrevista) | [Ata_Reuniao_Entrevista.md](Documentos/Ata_Reuniao_Entrevista.md) |
| Ata da revisão do Sprint 2 | [Ata_Revisao_Sprint2.md](Documentos/Ata_Revisao_Sprint2.md) |
| Ata da revisão final | [Ata_Revisao_Final.md](Documentos/Ata_Revisao_Final.md) |
| Histórias de Usuário | [Historias_de_Usuario.md](Documentos/Historias_de_Usuario.md) |
| Backlog do Produto | [Backlog_do_Produto.md](Documentos/Backlog_do_Produto.md) e `Backlog_do_Produto.xlsx` |
| Backlog do Sprint e Quadro de Tarefas | [Quadro_de_Tarefas.md](Documentos/Quadro_de_Tarefas.md) e `Backlog_Sprint_e_Quadro.xlsx` |
| Modelo de Casos de Uso | [Modelo_Casos_de_Uso.md](Documentos/Modelo_Casos_de_Uso.md) |
| Protótipo | [Prototipo.md](Documentos/Prototipo.md) |
| Modelo de Arquitetura | [Modelo_Arquitetura.md](Documentos/Modelo_Arquitetura.md) |
| Testes de aceitação | [Testes_de_Aceitacao.md](Documentos/Testes_de_Aceitacao.md) |
| Relatório de código | [Relatorio_de_Codigo.md](Documentos/Relatorio_de_Codigo.md) |
| Roteiro da apresentação | [Roteiro_da_Apresentacao.md](Documentos/Roteiro_da_Apresentacao.md) |
| Checklist de Projeto | [Checklist_de_Projeto.md](Documentos/Checklist_de_Projeto.md) |
| Issues, labels e milestones | [Issues_GitHub.md](Documentos/Issues_GitHub.md) |

As planilhas `.xlsx` são as versões para entrega no Moodle; o GitHub não mostra o conteúdo delas, por isso existem as versões em Markdown. Os arquivos `Template - *` são os modelos do SpinOff, e a pasta `Documentos/docx/` tem as versões em Word.

## Como contribuir

Veja o [CONTRIBUTING.md](CONTRIBUTING.md) para o fluxo de branches e commits. O acompanhamento das tarefas é feito em Issues e Projects.

## Código

O aplicativo Android está em [`SmartParkGuarita/`](SmartParkGuarita/), organizado em camadas:

- `domain/`: enums, validação de placa e resultados das consultas.
- `data/`: entidades, DAOs, banco (Room) e o repositório com as regras de negócio.
- `viewmodel/`: ViewModels de cada perfil e do painel.
- `ui/`: telas em Jetpack Compose, tema e navegação.

Os três perfis e o painel estão implementados e já seguem as respostas do professor à entrevista (histórias US01 a US18). Todos os dados ficam no próprio aparelho, sem servidor. Os 63 testes de aceitação e os 15 unitários passam; o relatório está em [Testes_de_Aceitacao.md](Documentos/Testes_de_Aceitacao.md). Os detalhes estão em [Modelo_Arquitetura.md](Documentos/Modelo_Arquitetura.md).

## Como rodar

1. Abra a pasta `SmartParkGuarita/` no Android Studio e espere o Gradle sincronizar.
2. Escolha um emulador ou um tablet Android (API 26 ou superior, com a depuração USB ligada) e clique em Run.
3. Na primeira execução o app cria dados fictícios e quatro contas de exemplo: `admin` e `admin` (administrador), `porteiro` e `1234` (porteiro), `professor` e `1234` e `servidor` e `1234` (servidores). Na tela do porteiro, use `ABC1D23` (carro cadastrado), `MTO1A23` (moto cadastrada) e `AAA0000` (não autorizado).
4. Troca temporária: entre como `professor` e registre uma placa nova (por exemplo `BRA2E19`); saia, entre como `porteiro` e consulte essa placa para ver "Autorizado - troca temporária". Ela vale direto, só até 23h59 do dia.
5. Placa não autorizada: como `porteiro`, consulte `AAA0000` e use "É servidor: cadastrar e liberar" ou "Não é servidor: acionar o superior". A ocorrência aparece quando você entra como `admin`, em Ocorrências.

Testes unitários: `./gradlew :app:testDebugUnitTest` dentro da pasta `SmartParkGuarita/`.

## Como instalar o `.apk`

**Gerar o `.apk`:** no Android Studio, menu *Build > Build App Bundle(s) / APK(s) > Build APK(s)*, ou, no terminal, `./gradlew :app:assembleDebug` dentro da pasta `SmartParkGuarita/`. O arquivo fica em `SmartParkGuarita/app/build/outputs/apk/debug/app-debug.apk`.

**Instalar no tablet ou celular (Android 8.0 ou superior):**

1. Copie o `app-debug.apk` para o aparelho (cabo USB, Google Drive ou e-mail).
2. Abra o arquivo no aparelho. Se o Android pedir, permita "Instalar apps desconhecidos" para o app usado para abrir o arquivo (Arquivos, Drive ou o navegador).
3. Toque em Instalar e depois em Abrir.

Outra opção, com a depuração USB ligada: `adb install -r app-debug.apk`.

**Instalar no emulador:** arraste o `app-debug.apk` para a janela do emulador.

**Primeiro acesso:** use as contas de exemplo da seção "Como rodar" (`admin`/`admin`, `porteiro`/`1234`, `professor`/`1234`). Todos os dados ficam só no aparelho. Ao instalar uma versão com o banco alterado por cima de outra, o banco de teste é recriado com os dados fictícios.
