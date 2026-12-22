# Spec 02: notas no aparelho

- Funcionalidade: [001-app-android](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H1 (no aparelho), H2, H6
- Criada em: 2026-12-22

Decisões desta spec: [sabatina](sabatina.md).

## Objetivo

Sem configurar nada, a pessoa abre o app e escreve, edita, fixa, busca e exclui notas, que ficam guardadas no aparelho e aparecem formatadas como na web.

## Requisitos

- **R1**: as notas devem ficar num banco local, separadas por espaço; sem servidor configurado, o espaço ativo é "só no aparelho".
- **R2**: o app deve listar as notas do espaço ativo com as fixadas primeiro e, dentro de cada grupo, as mais novas primeiro.
- **R3**: os filtros Todas e Fixadas e a busca por texto devem funcionar juntos. A busca ignora maiúsculas e acentos.
- **R4**: criar, editar, fixar, desafixar e excluir devem gravar no banco antes de a tela confirmar. Uma nota vazia (só espaços) não é guardada.
- **R5**: excluir deve pedir confirmação.
- **R6**: o conteúdo deve ser renderizado com o subconjunto de Markdown da web, e só links `http`, `https` e `mailto` viram links.
- **R7**: o cartão deve mostrar a data como na web ("Agora mesmo", hora no mesmo dia, dia e mês no mesmo ano, dia, mês e ano nos outros) e as tags extraídas pela mesma regra da web.
- **R8**: lista e editor ficam na mesma tela; o editor recolhido mostra "No que você está pensando?", e o cabeçalho aberto ocupa uma linha.
- **R9**: os estados vazios e as mensagens de confirmação usam os textos da web.

## Cenários de aceite

- **A1**: dado o app recém-instalado, quando a pessoa escreve "oi #ideia" e guarda, então a nota aparece no topo com a tag `#ideia` e continua lá depois de fechar e abrir o app.
- **A2**: dadas três notas e uma fixada, quando a lista abre, então a fixada vem primeiro e as outras em ordem da mais nova.
- **A3**: dada uma nota "Ação rápida", quando a busca é "acao", então ela aparece; com o filtro Fixadas e ela não fixada, não aparece.
- **A4**: dada uma nota, quando a pessoa toca em Excluir e cancela, então a nota continua; quando confirma, ela some.
- **A5**: dado o conteúdo `**a** [x](javascript:alert(1))`, quando renderizado, então "a" fica em negrito e o link não vira link.
- **A6**: dada uma nota só com espaços, quando a pessoa toca em Guardar, então nada é gravado.

## Fora do escopo

- Barra de formatação e atalhos (spec 03), servidor (04), sincronização (05), calendário (06), perfil (07), aparência (08).
