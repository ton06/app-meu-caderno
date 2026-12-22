# Spec 07: perfil e conquistas

- Funcionalidade: [001-app-android](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H4 (perfil e conquistas)
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

O perfil do app mostra o mesmo nível, as mesmas estrelas e as mesmas conquistas que a web mostraria para as mesmas notas e os mesmos dias de presença.

## Requisitos

- **R1**: as 12 conquistas e os 6 níveis da web, com os mesmos ids, títulos, metas e ícones.
- **R2**: estatísticas: notas, palavras, dias com escrita, sequência atual e melhor de escrita, sequência atual de presença; a sequência atual continua viva até o fim de hoje; o dia de uma nota é o da criação no fuso do aparelho.
- **R3**: presença: um dia por data, registrado quando o app aparece, com no máximo 400 dias guardados; um registro corrompido recomeça vazio.
- **R4**: conquista "nova" só depois da primeira abertura do perfil e só uma vez; ao abrir o perfil com conquistas novas, aparece "Nova conquista: …! +1 estrela 🌟" ou "N novas conquistas! +N estrelas 🌟".
- **R5**: a tela mostra nível, título, estrelas "de 12", barra até o próximo nível com "Falta 1 estrela"/"Faltam N estrelas" (ou "Nível máximo alcançado"), as estatísticas, as próximas conquistas (as mais perto primeiro, com progresso "X de Y · faltam Z") e as desbloqueadas.

## Cenários de aceite

- **A1**: os 11 casos de `home-lab/caderno/test_gamification.mjs` passam na porta em Kotlin.
- **A2**: dadas 9 notas, quando o perfil abre, então a primeira das próximas é "Caderno aberto", faltando 1 nota.
- **A3**: dada uma primeira abertura do perfil com "Primeira página" desbloqueada, então nada aparece como nova; criando a 10ª nota e abrindo de novo, "Caderno aberto" aparece como nova uma vez.

## Fora do escopo

- Sincronizar presença ou conquistas entre aparelhos.
