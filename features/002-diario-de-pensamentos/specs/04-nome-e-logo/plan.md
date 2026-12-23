# Plano da spec 04: nome e logo

- Spec: [spec.md](spec.md)
- Data: 2026-12-22

## Resumo

Troca de textos e do desenho do ícone adaptativo. O nome completo fica no aplicativo e o curto, na atividade que abre pela tela inicial.

## Contexto técnico

- Kotlin, Jetpack Compose e recursos do Android.
- Testes: JUnit e Robolectric, em `app/src/test`.

## Checagem da constituição

| Princípio | Situação |
| --- | --- |
| 1. Nenhuma nota se perde | atende: `applicationId`, banco, preferências e assinatura não mudam, e um teste confere a identificação |
| 2. Paridade com o Caderno web | atende: nome e logo próprios estão decididos na funcionalidade (P2) |
| 3. Teste antes do código | atende |
| 4. Dependência nova só com justificativa | atende: nenhuma |
| 5. Segredos no armazenamento seguro | não se aplica |

## Decisões

- **Nome curto**: `android:label` da atividade. Alternativa descartada: encurtar o nome do aplicativo, porque o R1 pede o completo nas configurações.
- **Ícone de uma cor**: um desenho próprio, só com contornos vazados. O colorido viraria uma mancha, porque o Android pinta tudo da mesma cor.

## Arquivos

- `res/values/strings.xml`, `AndroidManifest.xml`, `AppInfo.kt`, `ui/TelaPrincipal.kt`, `ui/TelaNotas.kt`, `dominio/Gamificacao.kt`: alterar, nome.
- `res/drawable/ic_launcher_foreground.xml`, `res/drawable/ic_launcher_monochrome.xml`, `res/values/colors.xml`, `res/mipmap-anydpi/ic_launcher.xml`: logo.
- `.github/workflows/publicar.yml`, `README.md`: alterar, nome.
- Testes: `AppInfoTest.kt`, `ui/TelaNotasTest.kt`.

## Riscos

- O formato do ícone cortar o desenho: conferir em imagem no círculo, que é o formato mais apertado.
