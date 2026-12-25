# Funcionalidade 003: Bloqueio do app e barra visualmente coerente

- Repositório canônico: app
- Status: em andamento
- Criada em: 2026-12-24

Decisões de origem: [sabatina](sabatina.md). Constituição: [docs/constituicao.md](../../docs/constituicao.md).

## Problema

O diário guarda pensamentos pessoais, mas qualquer pessoa com o telefone desbloqueado pode abrir o app e ler as notas. Também não há proteção contra o conteúdo aparecer na lista de apps recentes ou em capturas de tela. Sem uma camada opcional de privacidade, quem escreve precisa evitar certos assuntos ou confiar que ninguém mais manuseará o aparelho.

Na barra inferior, os quatro símbolos não formam um conjunto: o emoji de alfinete de Fixadas destoa dos demais caracteres, e a estrela de Perfil não representa bem o destino. A diferença de desenho, proporção e acabamento dá aparência inacabada a uma navegação usada o tempo todo.

Se nada for feito, o diário continua exposto a acessos casuais no aparelho e a barra mantém uma inconsistência visível.

## Quem usa

- Quem escreve no diário e quer impedir que outra pessoa leia suas notas ao manusear o telefone desbloqueado.
- Quem quer essa privacidade sem criar nem lembrar outra senha, usando os métodos que já configurou no aparelho.
- Quem não quer bloqueio, inclusive quem atualiza de uma versão anterior, e precisa continuar usando o app sem nova exigência.
- Quem alterna entre aplicativos enquanto escreve e não pode perder o texto em edição quando o diário bloqueia.
- Quem usa aparelho sem digital, ou muda os métodos de bloqueio do aparelho, e precisa conservar o acesso às notas.
- Quem navega pelas quatro abas e precisa reconhecer seus destinos com clareza em qualquer tema.

## Histórias de usuário

Em ordem de prioridade. O identificador `H1`, `H2`... é citado pelas specs.

- **H1** (prioridade 1): como quem escreve, quero ativar o bloqueio pelo Perfil usando minha digital ou o desenho, PIN ou senha do aparelho, para proteger o diário sem criar outra credencial.
- **H2** (prioridade 1): como quem ativou o bloqueio, quero que o app esconda todo o conteúdo até eu me autenticar, para que ninguém leia ou altere minhas notas sem passar pelo desbloqueio.
- **H3** (prioridade 1): como quem está escrevendo, quero que meu texto em edição seja preservado quando o app sair de primeiro plano, para continuar depois do desbloqueio sem perder nada.
- **H4** (prioridade 1): como quem usa o diário, quero manter o acesso às notas quando não houver digital ou quando os métodos do aparelho mudarem, para nunca ficar trancado fora do meu conteúdo.
- **H5** (prioridade 2): como quem ativou o bloqueio, quero que a lista de apps recentes não mostre meu conteúdo e que capturas e gravações de tela sejam impedidas, para não expor o diário por fora da tela bloqueada.
- **H6** (prioridade 2): como quem usa o diário, quero que o bloqueio venha desligado e que eu possa ligá-lo ou desligá-lo confirmando minha identidade, para escolher a proteção sem surpresas nem mudança indevida.
- **H7** (prioridade 2): como quem tem notas sincronizadas, quero que a sincronização continue com o app bloqueado, para manter meus dados em dia sem revelar conteúdo nem exigir autenticação automática.
- **H8** (prioridade 3): como quem navega pelo app, quero quatro ícones da mesma família visual em Notas, Fixadas, Calendário e Perfil, para reconhecer a barra como um conjunto coerente e legível.

## Critérios de sucesso

- **C1**: em 100% das aberturas novas com o bloqueio ligado, nenhuma nota, busca, data, imagem ou informação de conta aparece antes de uma autenticação bem-sucedida.
- **C2**: ao voltar depois de 30 segundos ou mais fora de primeiro plano, o app exige autenticação; ao voltar antes disso, retoma sem pedir. Essa regra vale em 100% dos retornos testados.
- **C3**: em 100% dos testes de falha ou cancelamento da autenticação, o conteúdo continua oculto e a pessoa pode tentar de novo ou usar outro método disponível, sem limite de tentativas imposto pelo app.
- **C4**: em 100% dos cenários de saída de primeiro plano com edição em curso, inclusive fechamento e reabertura do app, o texto é restaurado no editor sem virar nota, duplicar conteúdo ou sincronizar antes de a pessoa guardar.
- **C5**: quem atualiza conserva 100% das notas e configurações e encontra o bloqueio desligado; ninguém precisa ativá-lo para acessar o diário.
- **C6**: em aparelho sem digital, o desenho, PIN ou senha permite ativar e usar o bloqueio; sem bloqueio de tela, a ativação explica o pré-requisito e as notas continuam acessíveis.
- **C7**: depois de remover a digital, o bloqueio de tela restante continua funcionando; depois de remover todo bloqueio de tela, o bloqueio do app é desativado com aviso e 100% das notas continuam acessíveis.
- **C8**: com o bloqueio ligado, o app aplica em 100% das suas telas, diálogos e menus a proteção do Android destinada a ocultar o conteúdo na lista de recentes e impedir capturas e gravações de tela, inclusive depois do desbloqueio. O app não garante que todo aparelho cumpra essa proteção.
- **C9**: ligar e desligar exigem uma confirmação de identidade bem-sucedida na hora em 100% das tentativas; uma confirmação anterior não autoriza a mudança.
- **C10**: a sincronização existente continua com o app bloqueado e não exibe conteúdo nem pede autenticação; nenhum rascunho é enviado por ela.
- **C11**: os quatro ícones têm contraste mínimo de 3:1 em todos os temas, mantêm rótulos e descrições acessíveis e indicam a aba selecionada sem depender somente da cor.
- **C12**: a mudança da barra preserva a ordem Notas, Fixadas, Calendário e Perfil, seus rótulos e todas as ações existentes; Fixadas continua representada por um alfinete.

## Comportamentos decididos

- **Ativação:** o bloqueio vem desligado e é opcional no Perfil. Atualizar o app não ativa a proteção nem altera notas ou outras configurações.
- **Métodos:** aceita digital cadastrada ou o bloqueio de tela do aparelho: desenho, PIN ou senha. A pessoa pode alternar entre os métodos disponíveis; digital não é obrigatória. O app não oferece nem promete reconhecimento facial, mas aceita o que o sistema oferecer na tela de confirmação, inclusive o rosto, porque não consegue restringir a biometria à digital.
- **Pré-requisito:** sem bloqueio de tela, a opção não pode ser ativada e explica como configurar o aparelho. Isso nunca impede o acesso às notas.
- **Momentos de bloqueio:** toda abertura nova exige autenticação. Ao retornar de segundo plano, exige somente quando se passaram 30 segundos ou mais fora de primeiro plano. O prazo é único, sem configuração.
- **Ligar e desligar:** ambas as ações pedem confirmação de identidade naquele momento, mesmo que o app tenha acabado de ser desbloqueado.
- **Falha ou cancelamento:** nenhum conteúdo é revelado. A pessoa pode tentar novamente, escolher outro método disponível ou sair do app. Não há limite próprio de tentativas.
- **Mudanças no aparelho:** remover a digital mantém o acesso pelo bloqueio de tela. Remover todo bloqueio de tela desativa o bloqueio do app e mostra um aviso na próxima abertura, sem apagar nem reter notas.
- **Privacidade visual:** enquanto o bloqueio estiver ligado, o app aplica a proteção do Android em todas as telas, diálogos e menus, inclusive depois do desbloqueio, para ocultar o conteúdo na lista de apps recentes e impedir capturas ou gravações de tela. O Google declara falhas dessa proteção em alguns aparelhos; por isso o app não garante que ela seja cumprida em todos eles.
- **Edição preservada:** ao sair de primeiro plano, texto novo ou alterações de uma nota existente viram rascunho local e voltam ao editor depois do desbloqueio. O rascunho sobrevive ao fechamento do app, não vira nota e não sincroniza sem a ação de guardar. Bloquear nunca descarta texto.
- **Sincronização:** os gatilhos existentes continuam em segundo plano com o app bloqueado, sem autenticação e sem mostrar notas. Rascunhos ficam fora da sincronização.
- **Entradas:** toda entrada existente no app segue a mesma regra de bloqueio. Atalhos de teclado só agem depois do desbloqueio; nenhum compartilhamento ou atalho de tela inicial é criado.
- **Barra inferior:** os quatro símbolos viram ícones vetoriais da mesma família, com traço, proporção e tratamento de seleção coerentes. Notas usa nota/lápis, Fixadas mantém o alfinete, Calendário usa calendário e Perfil usa uma pessoa.
- **Sem mudança de navegação:** ordem, rótulos, ações e descrições acessíveis permanecem. O alfinete do cartão de nota não muda. Os símbolos têm contraste mínimo de 3:1 e a seleção não depende só da cor.

O bloqueio acrescenta privacidade ao app sem retirar nenhuma capacidade do Caderno web; a paridade não exige a mesma proteção na web. A correção dos ícones é específica da apresentação do app.

## Fora do escopo

- **Proteção fora da interface:** o bloqueio não cifra as notas nem impede acesso aos dados por fora do app, inclusive em um aparelho comprometido ou por alguém com acesso privilegiado ao sistema.
- **Quem conhece o desbloqueio do aparelho:** digital cadastrada, desenho, PIN ou senha válidos dão acesso ao diário; o recurso não distingue a pessoa dona de outra que possua esses métodos.
- **Servidor, Caderno web e outros aparelhos:** a proteção não se estende a essas superfícies nem muda quem pode acessar as notas nelas.
- **Senha, PIN ou desenho próprios do app:** a autenticação usa somente os métodos já configurados no aparelho.
- **Bloqueio de notas individuais, pastas ou ações separadas:** a proteção vale para o app inteiro.
- **Prazo de bloqueio configurável e bloqueio manual sob demanda:** vale somente a regra única de abertura e 30 segundos em segundo plano.
- **Reconhecimento facial ou outros métodos biométricos além da digital:** o app não oferece nem promete esses métodos, mas aceita o que o sistema oferecer na tela de confirmação; não é possível restringir a confirmação à digital.
- **Novos atalhos, compartilhamento de texto para o app ou widgets:** não existem hoje e não serão criados nesta funcionalidade.
- **Mudanças no alfinete do cartão, nos rótulos ou na ordem das abas:** a entrega visual se limita aos quatro símbolos da barra inferior.
- **Mudanças em `home-lab`:** todo o trabalho fica no repositório `app`.

## Specs

| Spec | Repositório | Status | Depende de | Link |
| --- | --- | --- | --- | --- |
| 01-icones-da-barra (H8) | app | pronta | | [#23](https://github.com/ton06/app-meu-caderno/pull/23) |
| 02-rascunho-do-editor (H3) | app | pronta | | [#24](https://github.com/ton06/app-meu-caderno/pull/24) |
| 03-bloqueio-do-app (H1, H2, H4, H5, H6, H7) | app | pronta | | [#22](https://github.com/ton06/app-meu-caderno/pull/22) |

O que cada spec entrega:

- **01**: os quatro símbolos da barra inferior como ícones vetoriais da mesma família, com contraste e seleção conferidos em todos os temas (C11, C12). O alfinete do cartão não muda.
- **02**: o texto em edição, de nota nova ou existente, guardado como rascunho no aparelho ao sair de primeiro plano e restaurado no editor, inclusive depois de o app ser fechado; o rascunho não vira nota nem sincroniza (C4 e a parte de rascunhos de C10). É útil e testável sem o bloqueio.
- **03**: ligar e desligar no Perfil com confirmação de identidade, tela bloqueada, regra de abertura e de 30 segundos, digital ou bloqueio de tela do aparelho, saída segura quando os métodos mudam, conteúdo oculto nos recentes e capturas impedidas, e sincronização mantida com o app bloqueado (C1, C2, C3, C5, C6, C7, C8, C9 e o restante de C10).

### Trabalho em paralelo

As três podem ser feitas ao mesmo tempo, em worktrees separados. Nenhuma usa código criado por outra, por isso `Depende de` está vazio. A previsão abaixo vem da leitura do código atual; o plano de cada spec confirma os arquivos.

| Spec | Arquivos existentes que deve tocar |
| --- | --- |
| 01 | `ui/TelaPrincipal.kt` (enum `Aba` e `NavigationBarItem`), `res/drawable/`, `ContrasteTest.kt` |
| 02 | `ui/NotasViewModel.kt`, `MainActivity.kt` (criação do `NotasViewModel` e saída de primeiro plano), `CadernoApp.kt`, `dados/` |
| 03 | `MainActivity.kt` (conteúdo, ciclo de vida e janela), `CadernoApp.kt`, `ui/TelaPrincipal.kt` (assinatura e chamada de `TelaPerfil`), `ui/TelaPerfil.kt`, `dados/`, talvez `app/build.gradle.kts` e `gradle/libs.versions.toml` |

- **01 e 02**: sem arquivo de código em comum.
- **01 e 03**: as duas tocam `TelaPrincipal.kt`, em trechos diferentes. Conflito pequeno, provavelmente só nos imports.
- **02 e 03**: as duas tocam `MainActivity.kt` e `CadernoApp.kt`, e as duas reagem à saída de primeiro plano. É o par com mais chance de conflito.
- **Índice**: ao fechar, cada PR altera a sua linha da tabela acima, vizinha das outras. Faça um merge por vez e atualize as branches restantes com a `main`.

Ordem de merge recomendada: 01, 02, 03. A 03 entra por último porque toca os arquivos das outras duas e porque precisa conferir o cenário conjunto: com o bloqueio ligado, fechar o app no meio da escrita, reabrir, desbloquear e encontrar o rascunho, que não aparece antes do desbloqueio. Isso é ordem de merge e de verificação, não impedimento para começar.

### Decisões da divisão

Recomendações da arquitetura, adotadas sem resposta do usuário (modo de parada "só no fim").

- **D1 (assumida)**: a funcionalidade tem três specs. O usuário decidiu apenas que os ícones ficam em uma spec separada e pequena.
- **D2 (assumida)**: o rascunho (H3) é uma spec própria. Perder o texto quando o app é fechado já acontece hoje, sem bloqueio, e a correção vale também para quem nunca o ligar. Descartado: incluí-lo na 03, que ficaria maior e misturaria persistência de texto com autenticação na mesma revisão.
- **D3 (assumida)**: a 02 entra antes da 03 na ordem de merge, mas não é dependência. Bloquear só esconde a tela; o texto continua na memória enquanto o app estiver vivo. Descartado: `Depende de: 02`, que deixaria a 03 parada sem necessidade técnica.
- **D4 (assumida)**: o bloqueio é uma spec só. Ligar sem a tela bloqueada não protege nada; bloquear sem desligar, ou sem tratar a remoção dos métodos do aparelho (H4), pode prender a pessoa fora das notas. Descartado: separar a opção no Perfil da tela bloqueada.
- **D5 (assumida)**: a privacidade visual (H5) fica na 03. Ela depende da opção criada ali, deve ser uma mudança pequena, e sem ela o bloqueio deixaria as notas à vista nos recentes. Descartado: uma spec 04. Se o plano da 03 mostrar que ela não cabe em um PR, H5 é o primeiro corte.
- **D6 (assumida)**: nenhuma versão é publicada com a 03 sem a 02, para que a promessa "bloquear nunca descarta texto" chegue inteira a quem usa.
