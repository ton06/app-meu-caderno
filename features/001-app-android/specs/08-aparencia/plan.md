# Plano da spec 08: aparência

- Spec: [spec.md](spec.md)

## Resumo

Preferências de aparência num `SharedPreferences` com fluxo; um cliente da galeria (`ClienteFundos`, no mesmo OkHttp do Memos); um cache de imagens em `filesDir/fundos`; o tema do Compose com as cores da web; um modificador que desenha o papel de carta; a tela "Aparência".

## Checagem da constituição

- Princípio 2: tema, papel e galeria da web; "Sistema" é acréscimo registrado (P1).
- Princípio 3: cliente, cache, preferências e o fluxo de aplicar e restaurar nascem de testes.
- Princípio 4: sem dependência nova (`BitmapFactory` decodifica as imagens).
- Princípio 5: o cliente usa o token do cofre e mensagens fixas; o cache guarda só imagens, já excluídas do backup.

## Decisões

- Saúde: `GET /backgrounds/health` deve responder JSON com `status: ok`; a página HTML do Memos (200) conta como "sem galeria", como no teste de fumaça da spec 01.
- O limite de 10 MB é conferido antes do envio; 413 do servidor vira a mensagem do limite da galeria.
- Miniaturas: `BitmapFactory` com `inSampleSize` para caber em 320 × 180, como a web.
- O fundo geral fica atrás do `Scaffold`, com uma camada da cor do papel por cima para manter a leitura; o do editor fica atrás do campo de texto com 66% de papel por cima, como o `color-mix` da web.

## Arquivos

- `dominio/Aparencia.kt`, `dados/PreferenciasDeAparencia.kt`, `dados/CacheDeFundos.kt`, `rede/ClienteFundos.kt`
- `ui/Tema.kt` (cores), `ui/PapelDeCarta.kt`, `ui/AparenciaViewModel.kt`, `ui/TelaAparencia.kt`; mudanças em `ui/TelaPrincipal.kt`, `ui/Editor.kt`, `ui/CartaoNota.kt`, `ui/TelaPerfil.kt`, `MainActivity.kt`, `CadernoApp.kt`
- Testes: `rede/ClienteFundosTest.kt`, `dados/AparenciaTest.kt`, `ui/AparenciaViewModelTest.kt`, `ui/TelaAparenciaTest.kt`
