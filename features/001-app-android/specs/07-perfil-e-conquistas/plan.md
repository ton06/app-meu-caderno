# Plano da spec 07: perfil e conquistas

- Spec: [spec.md](spec.md)

## Resumo

`dominio/Gamificacao.kt` é a porta de `gamification.js`, sem Android, com armazenamento por interface; `dados/PresencaNoAparelho.kt` grava nas preferências; `ui/TelaPerfil.kt` desenha o resumo.

## Checagem da constituição

- Princípio 2: mesma lógica e textos da web.
- Princípio 3: os testes da web são portados antes da implementação.
- Princípio 4: sem dependência nova.

## Decisões

- Dia da semana e sequências por `LocalDate.toEpochDay()`, que não sofre com horário de verão (a web usa meio-dia local para o mesmo fim).
- O armazenamento é `Armazem { ler(chave); gravar(chave, valor) }`, com as mesmas chaves da web (`caderno-visit-days`, `caderno-achievements-seen`).
- A presença é registrada no `onStart` da atividade.

## Arquivos

- `dominio/Gamificacao.kt`, `dados/PresencaNoAparelho.kt`, `ui/TelaPerfil.kt`; mudanças em `ui/TelaPrincipal.kt`, `MainActivity.kt`, `CadernoApp.kt`
- Testes: `dominio/GamificacaoTest.kt`, `ui/TelaPerfilTest.kt`
