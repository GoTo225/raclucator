# Working on Raclucator

An installable web app that works offline. Plain JavaScript, SVG and CSS, no dependencies, no build.
It asks no other server for anything. Only the WhatsApp button opens a page outside (wa.me), when it is tapped.

## Run and test

Needs Node 22 or newer.

    npm start        # http://localhost:8080, other port: npm start 9000
    npm test         # the calculation, the texts, the list of files
    npm run check    # uses the app in Chrome or Edge, pictures in browser/shots

After a visit the browser uses its offline copy. While working on the app, tick "Bypass for network" in Chrome's developer
tools (Application, Service workers).

## Change

- `js/plan.js` is the calculation, `js/text.js` has all texts in both languages.
- `npm run art` takes the drawings from `../design/one-screen-flow.dc.html` into `js/art.js`.
- `npm run icons` makes the icons from `../design/app-icon.svg` (needs Chrome or Edge).
- `npm run screens` retakes the pictures in `screens/`, for the README and the browser's install dialog.
- `npm run stamp` last, after every change: it gives `sw.js` a new version, so installed apps get the update. `npm test` fails if it was forgotten.

## Host

Pushing a tag such as `v1.0.0` runs both tests (`.github/workflows/test.yml`) and puts it on GitHub Pages (`.github/workflows/pages.yml`).
It also publishes the Docker image `ghcr.io/goto225/raclucator` (`Dockerfile`, `nginx.conf`, `.github/workflows/docker.yml`).
To try the image here: `docker build -t raclucator . && docker run --rm -p 8080:8080 raclucator`. To host the app elsewhere:

Copy `index.html`, `style.css`, `sw.js`, `manifest.webmanifest`, `js`, `fonts`, `icons` and `screens` to any static web space. A subfolder is fine.
Installing and offline use need HTTPS. The server should not cache `sw.js` for long. An update shows from the second start on.
