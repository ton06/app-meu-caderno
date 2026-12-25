# Spec 03: bloqueio do app

- Funcionalidade: [003-bloqueio-do-app](../../funcionalidade.md)
- Repositório: app
- Histórias cobertas: H1, H2, H4, H5, H6, H7
- Critérios de sucesso: C1, C2, C3, C5, C6, C7, C8, C9 e C10 (menos a parte de rascunhos)
- Criada em: 2026-12-24

Decisões desta spec: [sabatina](sabatina.md), P1 a P13, todas **assumidas**, sem resposta do usuário.

## Objetivo

A pessoa liga, no Perfil, um bloqueio que esconde o diário inteiro até ela confirmar a identidade com o que já usa para desbloquear o aparelho, sem risco de ficar trancada fora das notas.

## Termos

- **Bloqueio de tela**: o desenho, PIN ou senha do aparelho.
- **Confirmação**: a tela do Android que confere a digital ou o bloqueio de tela. Ela pode oferecer outro método do aparelho, como o rosto; o app aceita e não promete só digital (P1).
- **Abertura nova**: o Android cria a tela do app de novo. Inclui o app encerrado pela pessoa ou pelo sistema (P2, P4). Girar o aparelho não é abertura nova.
- **Fora de primeiro plano**: o app não está visível, inclusive com a tela apagada (P3).

## Requisitos

### Ligar e desligar

- **R1**: o bloqueio deve vir desligado em instalação nova e em atualização, sem alterar notas nem outras configurações.
- **R2**: o Perfil deve ter a opção "Bloqueio do app", com o estado atual, os métodos aceitos e o aviso de que capturas de tela ficam impedidas.
- **R3**: ligar e desligar devem exigir, cada um, uma confirmação bem-sucedida pedida naquele momento; uma confirmação anterior não vale.
- **R4**: falha ou cancelamento ao ligar ou desligar deve manter o estado anterior.
- **R5**: sem bloqueio de tela, o sistema não deve ligar o bloqueio e deve explicar o que configurar no aparelho.

### Bloquear e desbloquear

- **R6**: com o bloqueio ligado, toda abertura nova deve começar bloqueada.
- **R7**: ao voltar após 30 segundos ou mais fora de primeiro plano, o app deve estar bloqueado; antes disso, deve retomar sem pedir.
- **R8**: a contagem dos 30 segundos não deve mudar quando a pessoa altera data ou hora, e deve incluir o tempo com o aparelho dormindo.
- **R9**: bloqueado, o app não deve mostrar nota, busca, data, imagem, conta, aviso nem diálogo do diário, inclusive para leitores de tela, e atalhos de teclado do diário não devem agir.
- **R10**: ao bloquear, a confirmação deve abrir sozinha uma vez; depois disso, só pelo botão "Desbloquear".
- **R11**: falha ou cancelamento deve manter o app bloqueado e o botão disponível, sem limite de tentativas do app; a pessoa pode sair com Voltar.
- **R12**: a confirmação deve aceitar a digital cadastrada e o bloqueio de tela; sem digital, o bloqueio de tela basta.
- **R13**: ao desbloquear, a pessoa deve voltar à mesma tela e aba, com o texto que estava no editor.
- **R14**: o que a pessoa escolheu em um seletor do sistema deve valer, mesmo que o app bloqueie na volta.

### Mudanças nos métodos do aparelho

- **R15**: sem a digital, o bloqueio deve continuar e aceitar o bloqueio de tela.
- **R16**: sem nenhum bloqueio de tela, o app deve desligar o bloqueio, dar acesso às notas e avisar; o aviso deve permanecer até a pessoa confirmar a leitura.

### Privacidade visual

- **R17**: com o bloqueio ligado, todas as telas, diálogos e menus do app devem ficar sem conteúdo na lista de recentes e recusar captura e gravação, também depois do desbloqueio, com a proteção que o Android oferece (P13).
- **R18**: ao ligar, a proteção de R17 deve valer na hora; ao desligar, deve sair na hora.

### Sincronização

- **R19**: com o app bloqueado, a sincronização deve continuar nos gatilhos atuais, sem pedir confirmação nem mostrar conteúdo.
- **R20**: avisos da sincronização emitidos com o app bloqueado devem aparecer depois do desbloqueio.

## Textos

- Opção: "Bloqueio do app" — "Pede para confirmar sua identidade com os métodos do aparelho, como digital, desenho, PIN ou senha. Capturas de tela ficam impedidas."
- Tela bloqueada: "Meu diário de pensamentos", "O diário está bloqueado." e o botão "Desbloquear".
- Sem bloqueio de tela: "Para usar o bloqueio, configure antes um desenho, PIN ou senha nas configurações de segurança do aparelho." e o botão "Entendi".
- Bloqueio desativado: "O bloqueio do app foi desativado porque o aparelho não tem mais desenho, PIN nem senha. Suas notas continuam aqui." e o botão "Entendi".

## Cenários de aceite

- **A1** (R1): dada uma versão anterior com notas, tema e servidor, quando a pessoa atualiza e abre o app, então vê as notas sem confirmar nada, com as mesmas configurações e o bloqueio desligado.
- **A2** (R2, R3, R12): dado um aparelho com digital e bloqueio de tela, quando a pessoa liga a opção e confirma, então a opção fica ligada e o app continua aberto.
- **A3** (R3): dado um app recém-desbloqueado, quando a pessoa toca em desligar, então a confirmação é pedida de novo e só o sucesso desliga.
- **A4** (R4, erro): dada a opção ligada ou desligada, quando a pessoa tenta mudá-la e cancela, então nada muda.
- **A5** (R5, erro): dado um aparelho sem bloqueio de tela, quando a pessoa toca na opção, então vê a explicação, a opção continua desligada e as notas seguem acessíveis.
- **A6** (R6, R9): dado o bloqueio ligado, quando o app é aberto, então aparece só a tela bloqueada.
- **A7** (R6): dado o bloqueio ligado e o app encerrado pelo sistema há 10 segundos, quando a pessoa volta, então o app está bloqueado.
- **A8** (R7): dado o app desbloqueado, quando a pessoa sai e volta em 29 segundos, então continua de onde estava.
- **A9** (R7): dado o app desbloqueado, quando a pessoa volta aos 30 segundos, então o app está bloqueado.
- **A10** (R8): dado o app fora de primeiro plano há mais de 30 segundos, quando a pessoa atrasa o relógio em uma hora e volta, então o app está bloqueado.
- **A11** (R6, R7): dado o app desbloqueado, quando a pessoa gira o aparelho, então o app não bloqueia.
- **A12** (R9): dado o app bloqueado, quando a pessoa usa Ctrl+N ou `/` em um teclado físico, então nada abre e nenhuma nota nova existe depois do desbloqueio.
- **A13** (R9, borda): dado o diálogo "Excluir esta nota?" aberto, quando o app bloqueia, então o diálogo some e a nota não é excluída.
- **A14** (R10, R11): dado o app bloqueado, quando a pessoa cancela a confirmação que abriu sozinha, então ela não reabre, nem ao girar o aparelho, e o botão "Desbloquear" a abre de novo, quantas vezes for preciso.
- **A15** (R11): dado o app bloqueado, quando a pessoa usa Voltar, então sai do app sem ver conteúdo.
- **A16** (R12): dado um aparelho sem digital, quando a pessoa confirma com desenho, PIN ou senha, então liga e desbloqueia normalmente.
- **A17** (R13): dado um texto no editor ou outra aba aberta, quando o app bloqueia e a pessoa desbloqueia, então encontra a mesma aba e o mesmo texto.
- **A18** (R14): dado o seletor de fotos aberto pelo Perfil, quando a pessoa escolhe a foto depois de 30 segundos, então o app volta bloqueado e, desbloqueado, mostra a foto escolhida.
- **A19** (R15): dado o bloqueio ligado, quando a digital é removida do aparelho, então o app continua bloqueando e abre com o bloqueio de tela.
- **A20** (R16): dado o bloqueio ligado, quando todo bloqueio de tela é removido e o app volta ou é aberto, então as notas aparecem com o aviso, a opção está desligada e o aviso reaparece nas aberturas seguintes até a pessoa tocar em "Entendi".
- **A21** (R16, borda): dado o app já na tela bloqueada quando o bloqueio de tela é removido, quando a pessoa toca em "Desbloquear", então vale o resultado de A20.
- **A22** (R17): dado o bloqueio ligado e o app desbloqueado, quando a pessoa tenta capturar ou gravar qualquer tela, diálogo ou menu, ou abre os recentes, então o conteúdo não aparece.
- **A23** (R18): dado o app aberto, quando a pessoa liga o bloqueio, então a captura passa a ser impedida; quando o desliga, a captura volta a funcionar.
- **A24** (R19): dado um servidor conectado e o app bloqueado, quando a sincronização roda, então as notas são atualizadas sem confirmação e nada aparece na tela.
- **A25** (R20): dado o app bloqueado, quando a sincronização cria uma cópia em conflito e a pessoa desbloqueia, então o aviso da cópia aparece.

## Dependências externas

Nenhuma de outro repositório.

Neste repositório, a spec 02 (rascunho do editor) entra antes na ordem de merge, mas não impede o trabalho. O cenário conjunto é conferido depois que ela estiver na `main`:

- **A26** (R9, R13, com a spec 02): dado o bloqueio ligado e um texto em edição, quando o app é encerrado, reaberto e desbloqueado, então o rascunho está no editor e nem ele nem o seu aviso aparecem antes do desbloqueio.

## Fora do escopo desta spec

- Guardar o texto em edição quando o app é encerrado: spec 02. Aqui, o texto só precisa sobreviver ao bloqueio com o app vivo.
- Ícones da barra inferior: spec 01.
- Atalho para as configurações do aparelho, prazo configurável, botão "bloquear agora" e senha própria do app.
- Mudar a contagem da presença do dia, que segue contando quando o app aparece (P12).
- Ocultar o que é digitado do teclado escolhido pela pessoa, que é outro app.
