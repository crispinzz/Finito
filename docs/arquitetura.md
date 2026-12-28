# Arquitetura

Kotlin e Jetpack Compose, um módulo só. Sem Material, sem banco de dados, sem rede.

```
app/src/main/kotlin/io/github/crispinzz/finito/
  engine/      regras puras, sem Android, testadas no computador
  service/     acessibilidade, cortina e saídas
  data/        escolhas, uso diário e idioma
  ui/          tema, peças, onboarding, início e ajustes
```

## O caminho de uma decisão

1. O Android avisa o `FinitoService` de que algo mudou em um dos apps suportados.
2. O serviço acha a janela em uso. Adesivos flutuantes são ignorados (`inUse`).
3. O `Detector` procura o player nessa janela e devolve um `Sighting`: qual app, qual área e se é o feed ou um vídeo solto.
4. O `Gatekeeper` responde `Allow` ou `End`, com base no plano, no tempo usado e na visita atual.
5. A `Curtain` cobre exatamente a área do player e pede o foco de áudio, para o app de trás silenciar.

## Decisões que não são óbvias

- **O serviço continua olhando enquanto um app suportado está na frente**, a cada 700 ms. O Kwai manda um único evento ao abrir, antes de o vídeo existir, então só reagir a eventos não basta. O ciclo para quando outro app assume a tela.
- **Deslizar é uma rajada de rolagens, não uma só** (`SwipeSense`). Um vídeo carregando também gera rolagem, mas isolada.
- **O serviço pode morrer com a chave ligada.** A tela inicial confere se ele está rodando de verdade e avisa. Veja [Não cair](nao-cair.md).
- **`Gatekeeper` não conhece relógio nem Android.** Recebe o momento como parâmetro, e por isso toda regra tem teste.
