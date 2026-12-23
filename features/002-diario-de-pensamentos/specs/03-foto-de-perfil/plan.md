# Plano da spec 03: foto de perfil

- Spec: [spec.md](spec.md)
- Data: 2026-12-22

## Resumo

Um arquivo em `filesDir/perfil` guarda a foto. Um ViewModel lê a imagem escolhida, prepara a cópia e publica os bytes para o perfil e para o botão da conta. O seletor é o `PickVisualMedia`, que já vem no `activity-compose`.

## Contexto técnico

- Kotlin, Jetpack Compose e Material 3, como no resto do app.
- Armazenamento: arquivo no espaço privado do app, já fora do backup.
- Testes: JUnit e Robolectric, em `app/src/test`.

## Checagem da constituição

| Princípio | Situação |
| --- | --- |
| 1. Nenhuma nota se perde | não se aplica |
| 2. Paridade com o Caderno web | atende: a inicial continua; a foto é acréscimo |
| 3. Teste antes do código | atende |
| 4. Dependência nova só com justificativa | atende: nenhuma |
| 5. Segredos no armazenamento seguro | atende: a foto não é segredo, mas fica no espaço privado e fora do backup |

## Decisões

- **Posição**: `android.media.ExifInterface`, do próprio Android. Alternativa descartada: `androidx.exifinterface`, porque seria uma dependência nova para ler um campo.
- **Formato**: PNG com o lado maior abaixo de 1024 pontos. Regravar elimina os metadados, e o PNG mantém a transparência. Alternativa descartada: copiar o original, que levaria a localização junto.
- **Gravação**: arquivo temporário e troca de nome, como no `CacheDeFundos`, para uma falha não estragar a foto anterior.
- **Leitura com limite**: a função que já existia no `AparenciaViewModel` vai para `dados/` e serve aos dois.

## Arquivos

- `dados/FotoDePerfil.kt`, `dados/Leitura.kt`, `ui/FotoViewModel.kt`: criar.
- `ui/TelaPerfil.kt`, `ui/TelaPrincipal.kt`, `ui/AparenciaViewModel.kt`, `MainActivity.kt`, `CadernoApp.kt`: alterar.
- Testes: `ui/FotoViewModelTest.kt` (criar), `ui/TelaPerfilTest.kt` (alterar).

## Riscos

- Formatos que só alguns aparelhos leem, como HEIC: caem na mensagem do R6, sem travar.
