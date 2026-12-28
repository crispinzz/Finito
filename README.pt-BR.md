<div align="center">

<img src="docs/telas/icone.png" width="96" alt="Ícone do Finito: um infinito que termina em um ponto">

# Finito

**O feed infinito acaba aqui.**

Fique com o Instagram, o YouTube e o TikTok. Largue a rolagem infinita de vídeos curtos.

[**Baixar o APK**](https://github.com/crispinzz/Finito/releases/latest) · [Documentação](docs/README.md) · [Read in English](README.md)

<img src="docs/telas/abertura.gif" width="250" alt="Vídeos rolam cada vez mais rápido até um ponto cair e terminar a frase"> <img src="docs/telas/ano.gif" width="250" alt="Os dias de um ano acendem, se juntam em um ponto e tomam a tela">

</div>

## O que ele faz

Bloqueadores comuns fecham o app inteiro. O Finito cobre só o player de vídeos curtos, então mensagens, stories, busca e vídeos longos continuam funcionando.

- **Um vídeo pode.** Um Short aberto por link toca. Deslizou para o próximo, o feed acaba.
- **O limite é seu.** Nada, ou alguns minutos por dia em cada app, reduzindo aos poucos em 7 ou 14 dias se preferir.
- **Hora de encerrar.** Depois do horário escolhido, o feed fica fechado até as 5h.
- **Sem atalho.** A miniatura segue a mesma regra, e afrouxar um limite exige segurar um ponto por 8 segundos.
- **Português, inglês e espanhol.**

| Escolha os apps | Defina o ritmo | Feche o trato | Veja seu dia |
|---|---|---|---|
| <img src="docs/telas/escolha.png" width="190" alt="Lista de apps com chaves"> | <img src="docs/telas/ritmo.png" width="190" alt="Gráfico de pontos descendo em sete dias"> | <img src="docs/telas/trato.png" width="190" alt="Resumo das regras e um ponto para segurar"> | <img src="docs/telas/inicio.png" width="190" alt="Minutos de vídeos curtos hoje e nos últimos sete dias"> |

## Privacidade

O Finito usa o serviço de acessibilidade do Android para perceber um player de vídeos curtos, só nos apps abaixo. Ele **não tem permissão de internet**, conta, anúncio nem rastreador. Suas escolhas e minutos ficam no celular. [Detalhes](docs/privacidade.md).

## Apps

| App | Situação |
|---|---|
| Instagram Reels, YouTube Shorts, TikTok, Kwai | Testados em um celular real |
| Facebook Reels, X, Snapchat Spotlight | Escritos, ainda não testados |

Esses apps mudam bastante. Se algum deixar de ser reconhecido, abra uma issue.

## Instalar

1. Baixe o APK em [Releases](https://github.com/crispinzz/Finito/releases/latest), com Android 8 ou mais novo, e abra. Foi bloqueado? Veja [abaixo](#o-play-protect-bloqueou).
2. Responda algumas perguntas.
3. Ligue o Finito em **Configurações > Acessibilidade > Apps baixados**. Está cinza? Veja [abaixo](#o-finito-está-cinza-na-acessibilidade).
4. Em celulares Xiaomi, ligue também o **início automático**. Sem ele, o sistema pode encerrar o Finito em segundo plano.

É uma versão inicial, testada em um único celular.

### O Finito está cinza na acessibilidade

A partir do Android 13, o sistema pode travar essa chave em apps instalados fora de uma loja. Para liberar:

1. Na acessibilidade, **toque no Finito cinza** e feche o aviso. A opção do próximo passo só aparece depois disso.
2. Abra **Configurações > Apps > Finito**, a página de informações do app.
3. Ligue **Permitir configurações restritas**. Fica nos três pontinhos ou, em alguns Xiaomi, no fim da página.
4. Volte à acessibilidade e ligue o Finito. O Xiaomi mostra um aviso de perigo com contagem antes de deixar confirmar.

Essa permissão é poderosa, porque deixa um app ler a tela. Libere só em apps em que você confia. Veja [o que o Finito vê](docs/privacidade.md).

### O Play Protect bloqueou

Em alguns países, o Google [bloqueia apps baixados pelo navegador](https://developers.google.com/android/play-protect/warning-dev-guidance) que pedem acessibilidade. Aconteceu no nosso teste, no Brasil, e a tela não tem opção de continuar. Não desligue o Play Protect por causa disso.

Dá para instalar por um computador, com a [depuração USB](https://developer.android.com/studio/debug/dev-options) ligada e o [adb](https://developer.android.com/tools/releases/platform-tools):

```
adb install Finito.apk
```

Depois, desligue a depuração USB.

## Compilar

Veja [Compilar e testar](docs/compilar-e-testar.md) e a [Arquitetura](docs/arquitetura.md).

## Licença

[MIT](LICENSE). Pode usar, modificar e distribuir, desde que mantenha o crédito ao autor. A fonte tem licença própria, indicada abaixo.

## Créditos

Fonte [Familjen Grotesk](docs/licencas/familjen-grotesk-OFL.txt), sob a SIL Open Font License. Alguns identificadores foram conhecidos estudando Scrolless, warden e gillspeak. Nenhum código foi copiado.

O Finito não tem ligação com nenhum dos apps que ele suporta.
