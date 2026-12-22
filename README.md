<div align="center">

<img src="web/icons/icon.svg" width="112" alt="">

# Raclucator

**Plan your raclette evening: who is coming, what goes into the pan, and how much to buy.**

### [Open the app](https://goto225.github.io/raclucator/)

Free, without an account, in German and English. Works on phones, tablets and computers.

<img src="web/screens/wide.png" width="860" alt="The raclette pan with melted cheese on the left, and the ingredients to pick from on the right">

</div>

## What it does

| Who's coming? | What goes into the pan? | What to buy? |
|:---:|:---:|:---:|
| <img src="web/screens/guests.png" width="250" alt="Guests around a table with a raclette grill, and counters for adults, children, vegetarians and very hungry adults"> | <img src="web/screens/pan.png" width="250" alt="A raclette pan with melted cheese and the picked ingredients, and tiles to pick from"> | <img src="web/screens/list.png" width="250" alt="Shopping list with the amount of each ingredient, two of them ticked"> |
| Adults, children, vegetarians, and those who are really hungry | 54 ingredients, and a pan that melts, steams and fills up as you pick | Amounts for everyone, to tick off in the shop or to share |

| Up to 26 guests, also in the dark | Your own amounts |
|:---:|:---:|
| <img src="web/screens/party.png" width="250" alt="A long table with three grills for 24 guests, in the dark theme"> | <img src="web/screens/settings.png" width="250" alt="Settings for the language and the grams per adult"> |
| The table grows, and so does the number of grills | Change how much an adult, a child or a very hungry adult eats |

**Ask your guests:** the speech bubble puts everything in the pan into a WhatsApp message with numbered choices.

**Private:** your plan stays on your device. The app has no tracking and loads nothing from other servers.

## Install it

The app then starts from your home screen and works without internet.

- **Android, Windows, Mac, Linux** (Chrome or Edge): open [the app](https://goto225.github.io/raclucator/) and tap *Install app*, also found in its settings.
- **iPhone and iPad:** tap *Share* in Safari, then *Add to Home Screen*.

## Host it yourself

With Docker, on Intel, AMD and ARM machines such as a Raspberry Pi:

```
docker run -d --name raclucator -p 8080:8080 --restart unless-stopped ghcr.io/goto225/raclucator
```

Or download [`compose.yaml`](compose.yaml) and run `docker compose up -d`. The app is then at <http://localhost:8080>.

Browsers install apps and keep them offline only over HTTPS (or on `localhost`). For other devices, put the container
behind a reverse proxy with a certificate, such as Caddy or Traefik.

## The amounts

Grams per adult, shared between everything picked of one kind:

| Kind | g |
|---|---:|
| Cheese | 200 |
| Potatoes | 250 |
| Vegetables and fruit | 180 |
| Meat and fish (not for vegetarians) | 120 |
| Meat-free alternatives, such as tofu (only for vegetarians) | 100 |
| Pickles and olives, bread and chips, eggs, sauces and dips | 60 each |
| Salad | 40 |
| Fried onions | 20 |

Children count half, very hungry adults one and a half. One grill is enough for 8 people.

## Work on it

Plain JavaScript, SVG and CSS, without dependencies or a build step. With Node 22 or newer:

```
cd web
npm start
npm test
```

More is in [`web/README.md`](web/README.md).

## License

[MIT](LICENSE). The headline font, Bricolage Grotesque, has its own: the [SIL Open Font License](web/fonts/OFL.txt).
