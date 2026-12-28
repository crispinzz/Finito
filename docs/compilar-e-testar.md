# Compilar e testar

Precisa do Android Studio (que já traz o Java) e do SDK 36. Funciona a partir do Android 8.

```
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Depois, ligue o Finito em Configurações > Acessibilidade. Se ele estiver cinza, siga [estes passos](../README.pt-BR.md#o-finito-está-cinza-na-acessibilidade).

## Testes das regras

```
./gradlew :app:testDebugUnitTest
```

Cobrem detector, limites, noite, visitas, deslize e afrouxamento. Medidas e tempos vêm de apps reais.

## Conferir no celular

Com o app a investigar aberto na tela:

```
./gradlew :app:assembleDebugAndroidTest
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -e class io.github.crispinzz.finito.DetectorCheck io.github.crispinzz.finito.test/androidx.test.runner.AndroidJUnitRunner
```

- `DetectorCheck` mostra as janelas e o que o Finito conclui de cada uma.
- `ScreenProbe` mostra a estrutura da tela, sem os textos.

**Atenção:** rodar qualquer um dos dois encerra o processo do Finito, e o bloqueio para. Reinstale o app ou desligue e ligue a acessibilidade.

## Roteiro manual

1. Abrir a aba de vídeos de cada app: a cortina cobre só o vídeo e as abas funcionam.
2. Tocar no botão da cortina: leva para mensagens ou início.
3. Abrir um Short por link: toca. Deslizar: acaba.
4. Tocar em "Voltar": nenhuma miniatura continua. Reabrir o app: a cortina ainda está lá.
5. Aumentar o limite nos ajustes: pede para segurar o ponto.
