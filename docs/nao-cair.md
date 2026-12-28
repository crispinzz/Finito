# Não cair

O bloqueio só existe enquanto o serviço de acessibilidade está vivo. Em celulares Xiaomi, o sistema encerra apps em segundo plano e não religa o serviço, mesmo com a chave da acessibilidade ligada.

## O que foi observado

Em um Xiaomi com Android 17, em 28/12/2026, pelo registro do próprio Android (`adb shell dumpsys activity exit-info`):

| Motivo registrado | O que é |
|---|---|
| `SwipeUpClean` | Fechar o app pelos recentes |
| `LockScreenClean` | Limpeza ao bloquear a tela. Visto em outro app com acessibilidade, não no Finito |

Com o início automático negado, o processo foi encerrado de propósito e não voltou em 15 segundos.

## O que o Finito faz

1. **Não aparece nos recentes.** Sem cartão, não há como fechá-lo sem querer.
2. **Pede o início automático** no onboarding e nos ajustes, e avisa na tela inicial enquanto ele estiver desligado.
3. **Confere se o serviço está rodando de verdade.** Se parou, a tela inicial diz como religar.

## O que falta confirmar

- Se, com o início automático ligado, o serviço volta sozinho depois de encerrado.
- Como se comportam Samsung, Motorola e outras marcas.

## O que não tem solução

"Forçar parada" nas configurações desliga qualquer app até a pessoa abri-lo e religar a acessibilidade. É uma proteção do Android.
