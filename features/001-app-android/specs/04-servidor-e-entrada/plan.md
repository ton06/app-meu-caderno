# Plano da spec 04: servidor e entrada

- Spec: [spec.md](spec.md)

## Resumo

Um cliente HTTP pequeno do Memos (`HttpsURLConnection` e `org.json` do próprio Android), com confiança por servidor montada a partir da CA importada; um cofre que cifra segredos com uma chave AES-GCM do Keystore; uma configuração que guarda os servidores e publica o espaço ativo; e a tela "Servidor".

## Contexto técnico

- Sem dependência nova no app: `HttpsURLConnection`, `org.json`, `KeyStore("AndroidKeyStore")` e `ACTION_OPEN_DOCUMENT` são do Android.
- Testes: o cliente roda contra o `HttpServer`/`HttpsServer` do JDK no teste de unidade; certificados de teste (CA e servidor para `127.0.0.1`, válidos até 2126) ficam em `app/src/test/resources/tls/`, gerados por `scripts/gerar-certificados-de-teste.sh`.

## Checagem da constituição

- Princípio 1: sair não apaga notas (R8).
- Princípio 3: cliente, confiança, cofre (com cifra falsa no teste), configuração e validação de endereço nascem de testes.
- Princípio 4: só `org.json` no teste (no Android ele já vem no sistema; no JVM do teste, não).
- Princípio 5: o cofre é a única porta para segredos; as mensagens de erro são fixas e nunca incluem resposta do servidor nem token.

## Dependências novas

| Biblioteca | Resolve | Alternativa sem ela | Custo |
| --- | --- | --- | --- |
| `org.json:json` (só teste) | o `org.json` do Android não existe no JVM do teste | Robolectric em todo teste do cliente: mais lento | nenhum no APK |

## Decisões

- Espaço do servidor: `servidor:` mais os 16 primeiros caracteres hexadecimais do SHA-256 de `endereço + "\n" + usuário`.
- Confiança: um `X509TrustManager` que aceita o que as CAs do sistema aceitam ou o que a CA importada assina; a verificação de nome do host continua a padrão.
- O cofre é uma interface (`Cofre`) com a implementação do Keystore; os testes usam uma implementação reversível em memória.
- As preferências ficam num `SharedPreferences` próprio (`servidores`), excluído do backup pelas regras da spec 01.
- O cliente recebe uma fábrica de conexão, para o teste injetar `http://` local; a tela só aceita `https://` (R1).

## Arquivos

- `dominio/Endereco.kt`, `dominio/Versao.kt`, `dominio/Servidor.kt`
- `rede/ClienteMemos.kt`, `rede/Confianca.kt`, `rede/ErroDoServidor.kt`
- `dados/Cofre.kt`, `dados/CofreKeystore.kt`, `dados/Configuracao.kt`
- `ui/TelaServidor.kt`, `ui/ServidorViewModel.kt`; mudanças em `ui/TelaPrincipal.kt`, `CadernoApp.kt`, `MainActivity.kt`
- `scripts/gerar-certificados-de-teste.sh`, `app/src/test/resources/tls/`

## Riscos

- O Keystore não existe no Robolectric: a implementação real só é exercitada no aparelho; a lógica em volta usa a interface.
