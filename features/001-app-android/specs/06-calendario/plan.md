# Plano da spec 06: calendário

- Spec: [spec.md](spec.md)

## Resumo

Regras puras em `dominio/Calendario.kt` (grade, contagem por dia, notas do dia e títulos), uma tela `TelaCalendario` e uma barra inferior em `TelaPrincipal`.

## Checagem da constituição

- Princípio 2: grade, textos e comportamentos copiados de `renderCalendar` e `renderCalendarDay` da web.
- Princípio 3: a grade e os filtros nascem de testes.
- Princípio 4: sem dependência nova (`java.time`).

## Decisões

- O calendário lê as mesmas notas do `NotasViewModel` (o fluxo do banco), sem nova consulta.
- O estado do mês e do dia fica num `EstadoDoCalendario` pequeno, guardado com `remember` (o lint não deixa criar ViewModel dentro de um composable).
- A busca do dia usa a mesma normalização da lista (sem acentos), coerente com a spec 02.

## Arquivos

- `dominio/Calendario.kt`, `ui/EstadoDoCalendario.kt`, `ui/TelaCalendario.kt`; mudanças em `ui/TelaPrincipal.kt`, `ui/NotasViewModel.kt`, `MainActivity.kt`
- Testes: `dominio/CalendarioTest.kt`, `ui/TelaCalendarioTest.kt`
