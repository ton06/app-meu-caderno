# Sabatina: spec 03, foto de perfil

- Data de início: 2026-12-22
- Status: concluída

O dono pediu a implementação completa da funcionalidade 002 (2026-12-22). Os detalhes abaixo não estavam na sabatina dela; foi adotada a recomendação, sem pergunta, e o dono confere no PR.

## Decisões

- P1: sem foto, tocar no círculo abre direto o seletor de fotos do Android. Com foto, abre um menu com "Trocar foto" e "Remover foto".
- P2: um pequeno + no círculo indica que dá para pôr uma foto.
- P3: a foto aparece também no botão da conta, no topo, no lugar da inicial. Sem servidor, o botão continua escrito "Aparelho", porque informa onde as notas estão.
- P4: remover não pede confirmação, porque a original continua na galeria do telefone.
- P5: o limite é de 30 MB por foto escolhida; o app guarda uma cópia reduzida.
- P6: a cópia não leva os metadados da foto, como o local onde ela foi tirada.
