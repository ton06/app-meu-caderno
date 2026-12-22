# Tarefas da spec 04: servidor e entrada

- Plano: [plan.md](plan.md)

Formato: `- [ ] T01 [P] (R1, A1) descrição — caminho/do/arquivo`.
`[P]` marca tarefa paralelizável. Marque `[x]` ao concluir.

## Regras

- [x] T01 [P] (R1, R2, A1, A5) Testes e implementação do endereço, da versão e do id do espaço — `dominio/`

## Rede

- [x] T02 (R6, A2) Certificados de teste e script que os gera — `scripts/gerar-certificados-de-teste.sh`, `app/src/test/resources/tls/`
- [x] T03 (R2, R3, R4, R9, A3, A4) Testes do cliente contra um servidor local — `rede/ClienteMemosTest.kt`
- [x] T04 (R6, A2) Teste da confiança com a CA importada — `rede/ConfiancaTest.kt`
- [x] T05 Implementação do cliente e da confiança — `rede/`

## Configuração

- [x] T06 (R5, R7, R8, A6) Testes da configuração com cofre falso — `dados/ConfiguracaoTest.kt`
- [x] T07 (R5) Cofre do Keystore e configuração — `dados/`

## Tela

- [x] T08 (R1, R9, A1, A4) ViewModel da tela e testes — `ui/ServidorViewModel.kt`, `ui/ServidorViewModelTest.kt`
- [x] T09 (R7, R8) Tela "Servidor", seletor da CA e cabeçalho com a conta — `ui/TelaServidor.kt`, `ui/TelaPrincipal.kt`
- [x] T10 Rodar `testDebugUnitTest lintDebug assembleDebug`

## Revisão 2026-12-22

Veredito: pronta. Eixo da spec: R1 a R9 e A1 a A6 cobertos. A2 roda contra um servidor HTTPS local com a CA de teste (PEM e DER) e uma CA sem relação. A3 confere que a senha não fica nas preferências nem no formulário depois da tentativa.

Eixo de padrões:
- O lint pediu `SharedPreferences.edit` do KTX; corrigido.
- A chave privada em `app/src/test/resources/tls/servidor.p12` é só de teste, para `127.0.0.1`, gerada por `scripts/gerar-certificados-de-teste.sh`. Não protege nada.
- O `CofreKeystore` só roda no aparelho (o Robolectric não tem Keystore); a lógica em volta usa a interface `Cofre`.
