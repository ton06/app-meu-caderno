# Spec 05: sincronização

- Funcionalidade: [001-app-android](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H1 (com servidor), H3 (sincronizar sozinho)
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

Com um servidor ativo, tudo o que se escreve no aparelho chega ao Memos e tudo o que muda no Memos chega ao aparelho, sem perder nenhuma versão, mesmo com conexão intermitente.

## Requisitos

- **R1**: notas novas do aparelho são criadas no servidor com o mesmo id e a data de criação original, e a fixação é aplicada em seguida.
- **R2**: edições e fixações pendentes são enviadas; a pendência só some se a nota não mudou durante o envio.
- **R3**: exclusões pendentes são enviadas; se a nota mudou no servidor desde a última sincronização, a edição vence, a nota volta e aparece o aviso.
- **R4**: notas novas e alteradas no servidor chegam ao aparelho; excluídas ou arquivadas no servidor saem, exceto as que têm edição local pendente, que voltam ao servidor.
- **R5**: quando as duas pontas mudaram com conteúdos diferentes, vale a mais recente, e a outra vira uma nota nova com `#cópia-em-conflito`.
- **R6**: uma falha de rede no meio não perde nem duplica nada; a próxima sincronização continua de onde parou.
- **R7**: a sincronização roda ao abrir o app, ao puxar a lista, depois de cada alteração (quando houver rede, mesmo com o app fechado) e a cada 15 minutos; nunca duas ao mesmo tempo.
- **R8**: o cabeçalho mostra as alterações pendentes e quando a sincronização está em curso.
- **R9**: ao conectar um servidor com notas no espaço do aparelho, o app pergunta uma vez se as envia; aceitar as move para o espaço do servidor.

## Cenários de aceite

- **A1**: dadas 100 alterações aleatórias offline nas duas pontas (criar, editar, fixar, excluir), quando a sincronização roda, então todo conteúdo que era a última versão de uma nota em alguma ponta existe no fim, numa nota ou numa cópia em conflito, e as duas pontas ficam iguais (C1).
- **A2**: dada uma nota criada sem rede, quando a rede volta, então ela aparece no servidor com o mesmo id e a data original.
- **A3**: dada uma nota excluída no aparelho e editada no servidor, quando sincroniza, então ela volta com o texto do servidor e o aviso aparece.
- **A4**: dada uma queda de conexão depois de criar a nota no servidor e antes de marcar como enviada, quando sincroniza de novo, então não há nota duplicada.
- **A5**: contra um Memos 26.11.3 real, criar, editar, fixar, excluir e conflito funcionam de ponta a ponta.
- **A6**: dadas 3 notas no aparelho, quando a pessoa conecta um servidor e aceita enviar, então as 3 ficam no espaço do servidor e chegam a ele.

## Fora do escopo

- Comentários, reações e anexos do Memos (a web também não usa).
- Visibilidade diferente de privada.
