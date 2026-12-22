# Raclucator

A web app (PWA) in `web/` that plans a raclette evening. The web app is the only product; the Android version was dropped on purpose.
Before running, changing or hosting it, read [`web/README.md`](web/README.md).

## Every change

1. Edit in `web/`, or in `design/` for drawings: `js/art.js`, `icons/*` and the first lines of `sw.js` are generated.
2. In `web/`: `npm run stamp`, `npm test`, then `npm run check`. Done when all pass.
3. If it shows on screen, look at the pictures that `npm run check` leaves in `web/browser/shots/`: it notices broken behaviour,
   not ugly pictures. German words are longer. New behaviour gets a check in `web/browser/checks.js`.
4. If it changes the pictures in `web/screens/`, run `npm run screens` and commit only the ones that look different: every run changes a few pixels in all of them.

## Changes that touch several places

**A new ingredient**
- Drawing: `<g id="i-name">` in `design/one-screen-flow.dc.html`, then `npm run art`. The ID has only lowercase letters, and
  the group is on one line that starts with it; `art.js` silently skips anything else.
- `FOODS` in `js/plan.js`, at its place in the shopping list, and its name in both languages in `js/text.js`.
- `BESIDE` in `js/pan.js`, if it stands next to the pan instead of lying in it.
- The number of ingredients in `README.md`.

**A new file or folder that the browser loads** goes into each of these, or it is missing online while it works here:
`web/tools/stamp.js` (offline copy), `.github/workflows/pages.yml`, `web/Dockerfile`, `web/.dockerignore`, and the list in `web/README.md`.

## Reasons that the code does not show

- Everything the app needs is in `web/`. It sends nothing to other servers, and the README promises that.
- The manifest has no `id` on purpose. A relative `id` resolves against the domain, so `./` would claim all of `goto225.github.io`.
- Paths are relative, because the app runs in the subfolder `/raclucator/` on GitHub Pages and at `/` in Docker.
- Saved plans in `localStorage` outlive updates: `planFrom` in `js/plan.js` has to keep reading the older ones. The keys of `FOODS` are part of them.

## Git and releases

- Commit as `GoTo225 <10572430+GoTo225@users.noreply.github.com>`. Messages say only what changed, without AI attribution or co-author lines.
- The repository is public: keep private names, addresses, local paths and keys out of files and messages.
- Pushing to `main` only tests the app and the Docker image. A tag such as `v1.2.0` releases: it updates the live app and publishes the image.
  The GitHub release with its notes is made by hand (`gh release create`).
