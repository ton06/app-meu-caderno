# Funcionalidade 002: Meu diário de pensamentos

- Repositório canônico: app
- Status: concluída
- Criada em: 2026-12-22

Decisões de origem: [sabatina](sabatina.md). Constituição: [docs/constituicao.md](../../docs/constituicao.md).

## Problema

O app funciona, mas parece uma ferramenta genérica de notas, e não um diário pessoal. Quem escreve no celular todo dia não vê no app nada de seu: o nome e o símbolo são os da página web, só há uma aparência clara e uma escura, e o perfil mostra apenas uma letra. O uso diário também tem atritos: para começar uma nota é preciso voltar ao topo da lista, o cartão não diz quando a nota foi escrita e as notas fixadas dependem de um filtro.

Se nada for feito, o app continua útil, mas sem o convite para escrever que se espera de um diário.

## Quem usa

- Quem escreve no celular todo dia, em casa ou fora dela, com ou sem conexão, com ou sem servidor configurado.
- Quem já tem a versão 0.1.0 instalada e vai atualizar, com notas guardadas no aparelho.

## Histórias de usuário

- **H1** (prioridade 1): como quem escreve, quero começar uma nota por um botão de + sempre à mão, para anotar um pensamento sem procurar onde.
- **H2** (prioridade 1): como quem escreve, quero ver em cada nota a data e a hora em que a escrevi, para me situar no tempo ao reler.
- **H3** (prioridade 1): como quem escreve, quero as notas fixadas em um item próprio do menu da base, para chegar a elas com um toque.
- **H4** (prioridade 2): como quem escreve, quero escolher entre temas coloridos, pastéis, escuros e de papel, para o diário ter a minha cara.
- **H5** (prioridade 3): como quem escreve, quero pôr uma foto no meu perfil, para o diário parecer meu.
- **H6** (prioridade 4): como quem escreve, quero que o app se chame "Meu diário de pensamentos" e tenha uma logo de diário, para reconhecê-lo pelo que ele é.

## Critérios de sucesso

- **C1**: começar uma nota leva um toque, de qualquer ponto da lista de notas.
- **C2**: todas as notas, inclusive as antigas, mostram a data e a hora de criação.
- **C3**: as notas fixadas ficam a um toque, de qualquer aba.
- **C4**: o texto é legível em todos os temas, com contraste mínimo de 4,5:1.
- **C5**: atualizar da versão 0.1.0 não perde nenhuma nota nem configuração, e ninguém tem o tema trocado.

## Comportamentos decididos

- **Botão +:**
  - Fica no canto inferior direito da aba Notas e substitui o cartão do topo.
  - "No que você está pensando?" continua como dica dentro do editor, que segue junto da lista.
- **Data e hora:** o cartão mostra só a criação, como "22 de dez. de 2026 às 14:35", no lugar da última alteração. Não há aviso de "editada".
- **Fixadas:**
  - O menu da base tem Notas, Fixadas, Calendário e Perfil.
  - Os botões "Todas" e "Fixadas" saem da aba Notas, onde as fixadas continuam no topo.
  - A aba Fixadas tem busca e não tem o botão +.
  - O símbolo é um alfinete, no cartão e na aba.
- **Temas**, 13 opções:
  - Sistema, Claro e Escuro, como hoje. Sistema continua usando o Escuro atual.
  - Preto: fundo quase preto e texto cinza-claro.
  - Vivos: Rosa, Lavanda, Oceano e Pôr do sol.
  - Pastéis: Menta, Pêssego e Azul-bebê.
  - Diário de papel: folha creme pautada, margem vermelha, tinta azul-escura e letra com serifa.
  - Papel antigo: folha amarelada sem pauta e tinta marrom.
- **Papel de carta:** a opção vale para os outros temas. Fica sempre ligada no Diário de papel e sempre desligada no Papel antigo, desativada na tela e com o motivo. Ao trocar para outro tema, volta a escolha anterior.
- **Foto de perfil:** uma para o app todo, guardada só no aparelho. Sem foto, aparece a inicial, como hoje.
- **Nome:** "Meu diário de pensamentos" dentro do app e nas versões publicadas; "Meu diário" embaixo do ícone. Para o telefone, continua sendo o mesmo app, e a atualização mantém as notas.
- **Logo:** um diário fechado com fita marcadora e um balão de pensamento. O dono do repositório escolhe entre três esboços antes de ela entrar no app.

O cartão do topo e os filtros vieram da [funcionalidade 001](../001-app-android/funcionalidade.md) (H4 e H6). Esta funcionalidade os substitui sem perder o que ofereciam, então a paridade com o Caderno web se mantém.

## Fora do escopo

- Mudanças no Caderno web: a paridade exige que o app acompanhe a web, não o contrário.
- Foto de perfil no servidor: ela não aparece na web nem em outro aparelho, e some se o app for desinstalado.
- Temas criados pela pessoa: as 13 opções bastam para começar.
- Letra que imita escrita à mão: cansa em textos longos.
- Ícone diferente por tema.
- Fixar notas na tela inicial do telefone.

## Specs

| Spec | Repositório | Status | Depende de | Link |
| --- | --- | --- | --- | --- |
| 01-notas-do-dia (H1, H2, H3) | app | pronta | | [PR #15](https://github.com/ton06/app-meu-caderno/pull/15) |
| 02-temas (H4) | app | pronta | | [PR #16](https://github.com/ton06/app-meu-caderno/pull/16) |
| 03-foto-de-perfil (H5) | app | pronta | | [PR #17](https://github.com/ton06/app-meu-caderno/pull/17) |
| 04-nome-e-logo (H6) | app | pronta | 01 | [PR #18](https://github.com/ton06/app-meu-caderno/pull/18) |

O que cada spec entrega:

- **01**: botão flutuante de +, data e hora de criação no cartão e a aba Fixadas no menu da base.
- **02**: os dez temas novos, a escolha por amostras e a regra do papel de carta nos temas de papel.
- **03**: escolher, trocar e remover a foto de perfil, guardada só no aparelho.
- **04**: nome novo no app, no ícone e nas versões publicadas, e a logo do diário. Depende da 01 porque as duas mexem no topo do app e na lista vazia.
