# Privacidade

O serviço de acessibilidade é uma permissão forte: permite ler a tela. Por isso os limites abaixo estão no código, e não só no texto.

## O que o Finito vê

Só recebe avisos dos 7 apps suportados. O filtro fica em `res/xml/finito_service.xml`. Para saber qual app está na frente, e reconhecer miniaturas, ele também consulta a lista de janelas abertas e o nome do app de cada uma.

Dentro dos apps suportados, procura identificadores de player e compara rótulos de abas. Nenhum texto é guardado ou registrado.

## O que fica no celular

- as escolhas: apps, limite, noite, ritmo, intenção e idioma;
- segundos de vídeo curto por app e por dia;
- quantas vezes o feed acabou em cada dia.

Dias antigos são apagados sozinhos. "Apagar tudo", nos ajustes, remove o resto.

## O que ele não faz

- **Não acessa a internet.** O app não tem a permissão `INTERNET`, então não há como enviar nada.
- Não entra no backup do Android (`allowBackup="false"`).
- Não tem conta, anúncio nem rastreador.
