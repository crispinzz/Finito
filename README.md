<div align="center">

<img src="docs/telas/icone.png" width="96" alt="Finito icon: an infinity sign that ends in a dot">

# Finito

**The endless feed ends here.**

Keep Instagram, YouTube and TikTok. Lose the endless short videos.

[**Download the APK**](https://github.com/crispinzz/Finito/releases/latest) · [Documentation (Portuguese)](docs/README.md) · [Leia em português](README.pt-BR.md)

<img src="docs/telas/en-opening.gif" width="250" alt="Videos scroll faster and faster until a dot falls and ends the sentence: The endless feed ends here."> <img src="docs/telas/en-year.gif" width="250" alt="The days of a year light up, gather into one dot, and fill the screen with the number of days lost.">

</div>

## What it does

Most blockers close the whole app. Finito covers only the short video player, so messages, stories, search and long videos keep working.

- **One video is fine.** Open a Short from a link and it plays. Swipe to the next one and the feed ends.
- **Your limit.** Nothing at all, or some minutes a day per app, eased in over 7 or 14 days if you prefer.
- **A bedtime.** After the hour you choose, the feed stays closed until 5:00.
- **No shortcuts.** A shrunken miniature follows the same rules, and loosening a limit means holding a dot for 8 seconds.
- **English, Portuguese and Spanish.**

| The feed ends | Set the pace | End the day | See your week |
|---|---|---|---|
| <img src="docs/telas/en-cover.png" width="190" alt="A black cover over the video says: You saw what they sent. The app's tabs stay usable below it."> | <img src="docs/telas/en-pace.png" width="190" alt="Chart of dots going down over seven days"> | <img src="docs/telas/en-night.png" width="190" alt="A dot on an arc sets the end of the day to 22:00"> | <img src="docs/telas/en-home.png" width="190" alt="Minutes of short videos today and the last seven days"> |

## Private by design

Finito uses Android's accessibility service to notice a short video player, only in the apps below. It has **no internet permission**, no account, no ads and no tracking. Your choices and daily minutes stay on the phone. [Details](docs/privacidade.md) (Portuguese).

## Supported apps

| App | Status |
|---|---|
| Instagram Reels, YouTube Shorts, TikTok, Kwai | Tested on a real phone |
| Facebook Reels, X, Snapchat Spotlight | Written, not tested yet |

These apps change often. If one stops being recognised, please open an issue.

## Install

1. Download the APK from [Releases](https://github.com/crispinzz/Finito/releases/latest) on Android 8 or later, and open it. Blocked? See [below](#play-protect-blocked-it).
2. Answer a few questions.
3. Turn on Finito under **Settings > Accessibility > Downloaded apps**. Greyed out? See [below](#finito-is-greyed-out-in-accessibility).
4. On Xiaomi phones, also turn on **autostart**. Without it the system can stop Finito in the background.

This is an early version, tested on one phone.

### Finito is greyed out in accessibility

From Android 13 on, the system can lock this switch for apps installed outside a store. To unlock it:

1. In accessibility, **tap the greyed out Finito** and close the warning. The option in step 3 only appears after this.
2. Open **Settings > Apps > Finito**, the app info page.
3. Turn on **Allow restricted settings**. It is under the three dots or, on some Xiaomi phones, at the end of the page.
4. Go back to accessibility and turn on Finito. Xiaomi shows a danger warning with a countdown before you can confirm.

This permission is powerful, because it lets an app read the screen. Only unlock it for apps you trust. See [what Finito sees](docs/privacidade.md) (Portuguese).

### Play Protect blocked it

In some countries, Google [blocks apps downloaded with a browser](https://developers.google.com/android/play-protect/warning-dev-guidance) that ask for accessibility. It happened in our test, in Brazil, and the screen has no way to continue. Don't turn off Play Protect because of this.

You can install from a computer, with [USB debugging](https://developer.android.com/studio/debug/dev-options) on and [adb](https://developer.android.com/tools/releases/platform-tools):

```
adb install Finito.apk
```

Turn USB debugging off afterwards.

## Build

```
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

Kotlin and Jetpack Compose, one module, no network code. See [how to build and test](docs/compilar-e-testar.md) and the [architecture](docs/arquitetura.md) (Portuguese).

## License

[MIT](LICENSE). Use it, change it and share it, as long as you keep the credit to the author. The typeface has its own license, listed below.

## Credits

Typeface: [Familjen Grotesk](docs/licencas/familjen-grotesk-OFL.txt), under the SIL Open Font License. Some view identifiers were learned by studying Scrolless, warden and gillspeak. No code was copied.

Finito is not affiliated with any of the apps it supports.
