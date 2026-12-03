## Como trabalhar neste repositório

O time trabalha direto na branch `main`, sem branches paralelas. Para não gerar conflito, cada pessoa mexe em arquivos diferentes e sempre atualiza antes de começar.

## Antes de começar a trabalhar

1. Abra o GitHub Desktop, confira que a branch atual é a `main` e clique em **Fetch origin** e depois em **Pull origin**.
2. Só então comece a editar.

## Commits

- Pequenos e frequentes.
- Mensagem em português, no imperativo, dizendo o que mudou: `Adiciona tela de consulta de placa`, `Corrige validação da placa`.
- Só commite código que compila e cujos testes passam (`./gradlew :app:testDebugUnitTest` dentro de `SmartParkGuarita/`).
- Depois do commit, clique em **Push origin**.

## O que não subir

O `.gitignore` já ignora `build/`, `.gradle/`, `.idea/`, `local.properties`, chaves de assinatura e arquivos `.apk`. Nunca suba senhas, chaves nem dados reais de pessoas ou veículos. Nos testes e na demonstração, use apenas dados fictícios.

## Onde está cada coisa

| Para quê | Onde |
|---|---|
| Histórias de usuário e testes de aceitação | `Documentos/Historias_de_Usuario.md` |
| Resultado dos testes | `Documentos/Testes_de_Aceitacao.md` |
| Backlog do Produto e Quadro de Tarefas | `Documentos/Backlog_do_Produto.md` e `Documentos/Quadro_de_Tarefas.md` |
| Arquitetura e modelo de dados | `Documentos/Modelo_Arquitetura.md` |
| Protótipo das telas | `Documentos/Prototipo.md` |
| Roteiro da apresentação | `Documentos/Roteiro_da_Apresentacao.md` |
