# Raclucator

Native Android app that plans a raclette evening: who is coming, what goes into the pan, and how much to buy.
German and English, light and dark, Kotlin with Compose and Material 3 Expressive.
The same app for the browser, installable and usable offline, is in [`web/`](web/README.md)
and online at <https://goto225.github.io/raclucator/>. The Android app is under [Releases](https://github.com/GoTo225/raclucator/releases).

One screen: the pan in the middle, the guests in a sheet from the top bar, and a bar at the bottom that always shows how
much to buy. Pull that bar up for the shopping list. Once something is ticked, the app opens on the list.

## Screens

| Who's coming? | The pan | Shopping list |
|---|---|---|
| <img src="docs/screens/guests.png" width="240" alt="Guests around a table with a raclette grill, and counters for adults, children, vegetarians and very hungry adults"> | <img src="docs/screens/pan.png" width="240" alt="A raclette pan with melted cheese and the picked ingredients, and tiles to pick from"> | <img src="docs/screens/list.png" width="240" alt="Shopping list with the amount of each ingredient"> |

| Up to 26 guests | Sauces and more | Settings |
|---|---|---|
| <img src="docs/screens/party.png" width="240" alt="A long table with three grills for 24 guests"> | <img src="docs/screens/more.png" width="240" alt="Fried onions, tortilla chips and barbecue sauces in and around the pan"> | <img src="docs/screens/settings.png" width="240" alt="Settings for the language and the grams per adult"> |

## Build

Open the folder in Android Studio, or run:

```
./gradlew testDebugUnitTest assembleDebug
```

The app is then in `app/build/outputs/apk/debug/app-debug.apk`.
`assembleRelease` makes a small build. It is signed when `keystore.properties` in the project folder names a key
(`storeFile`, `storePassword`, `keyAlias`), and unsigned otherwise.

## Quantities

Grams per adult, shared between everything picked of one kind (`model/Food.kt`):

| Kind | g |
|---|---|
| Cheese | 200 |
| Potatoes | 250 |
| Vegetables and fruit | 180 |
| Meat and fish (not for vegetarians) | 120 |
| Meat-free alternatives, such as tofu (only for vegetarians) | 100 |
| Pickles and olives, bread and chips, eggs, sauces and dips | 60 each |
| Salad | 40 |
| Fried onions | 20 |

Children count half. Very hungry adults count one and a half. All of these can be changed in the settings.
One grill is enough for 8 people,
and up to 26 guests can come.
The calculation is in `model/RaclettePlan.kt`, with tests.

## Asking the guests

The speech bubble at the top sends what is in the pan, with the amounts, to WhatsApp as a message with numbered choices. It is not one of
WhatsApp's own polls: WhatsApp has no documented way for another app to fill one in.

## Illustrations

`design/app-design.dc.html` holds the illustrations, `design/app-icon.svg` the app icon, `design/one-screen-flow.dc.html` the screens. `node tools/svg2drawables.js` turns its drawings into the vector
drawables. The animated parts, such as the melting cheese, are drawn in `ui/art/PanScene.kt`.

The headline font is Bricolage Grotesque, under the SIL Open Font License (`design/BricolageGrotesque-OFL.txt`).
