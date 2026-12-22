# Spec 01: base do projeto

- Funcionalidade: [001-app-android](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H7 (parte: build e CI; a publicação é da spec 09)
- Criada em: 2026-12-21

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

Qualquer pessoa (ou agente) consegue compilar, testar e verificar o app com um único comando, local ou no CI, e o app instalado abre uma tela inicial do Caderno.

## Requisitos

- **R1**: o projeto deve gerar um APK de depuração com `applicationId` `io.github.ton06.caderno`, nome visível "Caderno", `minSdk` 26 e `targetSdk` na versão estável mais recente do Android.
- **R2**: o app deve abrir uma tela inicial com o nome "Caderno", no tema Material 3 do sistema (claro ou escuro).
- **R3**: o ícone do app deve ser adaptativo e derivado do ícone da PWA do Caderno.
- **R4**: um único script do repositório deve executar qualquer tarefa do Gradle dentro do container de build, construindo a imagem a partir do `Containerfile` quando ela não existir.
- **R5**: a imagem de build deve ter JDK 21 e as versões do Android SDK fixadas, e ser identificada pelo conteúdo do `Containerfile`.
- **R6**: o CI deve rodar testes de unidade, lint e `assembleDebug` dentro da mesma imagem, em push para branches de spec e em PR para a `main`, e guardar o APK como artefato.
- **R7**: o CI deve publicar a imagem no GitHub Container Registry quando ela mudar na `main`, e reutilizá-la quando já existir.
- **R8**: um job de fumaça deve, só em execução manual ou push para a `main`, entrar na tailnet e conferir, sem escrever nada, que o servidor do Caderno responde com a versão esperada da API do Memos e que a rota `/backgrounds` existe. Sem a configuração da tailnet no repositório, o job é pulado com um aviso, sem falhar.
- **R9**: nenhum endereço, tag ou identificador da tailnet pode estar no git; tudo vem de segredos do repositório. Variáveis não servem: aparecem nos logs públicos do Actions.
- **R10**: um assistente interativo deve conduzir o dono pela criação da identidade do CI no console do Tailscale e pela gravação das variáveis e segredos do repositório.

## Cenários de aceite

- **A1** (R1, R2): Dado o repositório limpo, quando rodo o script com `assembleDebug`, então um APK é gerado e, instalado, mostra a tela "Caderno".
- **A2** (R4, R5): Dado que a imagem não existe localmente, quando rodo o script, então ela é construída a partir do `Containerfile` e a tarefa roda dentro dela.
- **A3** (R6): Dado um push para `001-app-android/01-base-do-projeto`, quando o CI roda, então testes, lint e `assembleDebug` passam e o APK fica disponível como artefato.
- **A4** (R7): Dado um `Containerfile` alterado na `main`, quando o CI roda, então a imagem nova é publicada com a tag derivada do conteúdo; dado um `Containerfile` inalterado, a imagem existente é reutilizada.
- **A5** (R8, R9): Dado que as variáveis da tailnet não estão configuradas, quando o job de fumaça roda, então ele termina com um aviso, sem falhar.
- **A6** (R8): Dado que as variáveis estão configuradas, quando o job de fumaça roda, então ele confirma a versão da API e a rota `/backgrounds`, sem enviar nenhuma escrita.
- **A7** (R10): Dado o assistente executado até o fim, quando listo as variáveis do repositório, então as variáveis da tailnet e do servidor estão presentes.

## Dependências externas

Nenhuma.

## Fora do escopo desta spec

- Telas de notas (spec 02) e qualquer acesso real ao Memos pelo app (spec 04).
- Assinatura de release e publicação nas Releases (spec 09).
