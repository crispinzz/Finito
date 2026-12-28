# Detecção

O Android não informa "isto é um Reel". O Finito reconhece o player pela estrutura da tela: identificadores internos e o rótulo da aba selecionada. O player precisa ocupar pelo menos 55% da altura e 90% da largura, o que exclui prévias no meio do feed normal.

## Situação de cada app

Testes feitos em um Xiaomi com Android 17 (SDK 37), em 28/12/2026, com os apps em português.

| App | Player | É o feed quando | Situação |
|---|---|---|---|
| Instagram | `clips_viewer_view_pager` | `clips_tab` está na tela | Testado |
| YouTube | `reel_recycler` | "Shorts" está selecionado e não há seta de voltar, ou a aba foi tocada | Testado |
| TikTok | `long_press_layout` | "Para você", "Seguindo" etc. está selecionado | Testado |
| Kwai | `slide_play_view_pager` | `id_home_bottom_tab_home` está na tela | Testado |
| Facebook | rótulo do player | aba Reels selecionada | **Não testado** |
| X | `VideoTab` | nunca: trata tudo como vídeo solto | **Não testado** |
| Snapchat | `spotlight_container` | sempre | **Não testado** |

Os três últimos aparecem como "Em teste" no app quando estão instalados. "Testado" cobre abrir o feed e ver a cortina. O caminho completo de link, deslize, miniatura e volta foi testado só no YouTube. O link e o deslize também foram conferidos com o YouTube em inglês, em um emulador com Android 16.

## Armadilhas encontradas

- **Kwai**: os identificadores usam o prefixo `com.kwai.video.basis`, e não o nome do pacote. O adesivo "Kwai Bônus" é uma janela separada, acima do app.
- **YouTube**: um Short aberto por link também marca a aba Shorts como selecionada. A diferença é a seta de voltar, mas a própria aba ganha a seta quando há outra página por baixo. Por isso o toque na aba também conta.

## Quando um app mudar

Atualizações podem trocar identificadores. Para descobrir os novos, abra a tela no celular e rode o `ScreenProbe`; para ver o que o Finito conclui, rode o `DetectorCheck`. Veja [Compilar e testar](compilar-e-testar.md).

## Limites conhecidos

- Rótulos são comparados em português, inglês e espanhol. No Instagram e no Kwai isso não importa, porque a regra usa só identificadores.
- A miniatura de um vídeo longo não deve ser fechada. A regra existe, mas o YouTube não criou essa miniatura no aparelho de teste, então falta confirmar.

## Créditos

Parte dos identificadores foi conhecida estudando projetos abertos: Scrolless (GPL-3.0), warden (GPL-3.0) e gillspeak (MIT). Nenhum código foi copiado.
