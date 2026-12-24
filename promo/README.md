# Promo video

Sources of the silent how-to video in the project README. Everything is drawn: no phone, emulator or screen recording is used.

You need Node.js 22 or newer, Google Chrome, `ffmpeg` and a variable Roboto font. No npm packages are needed. On a Mac with Android Studio, the font is found automatically. Otherwise put it here as `Roboto.ttf` or set `ROBOTO`. Set `CHROME` if Chrome is installed somewhere else.

```bash
node render.mjs serve en     # live preview in a browser
node render.mjs stills en    # one PNG per shot
node render.mjs video en     # the finished MP4
node render.mjs screens en   # the app's screens alone, to compare with ../assets
```

The results go to `out/`, which Git ignores. The published videos are in [`../assets`](../assets). The English and Turkish READMEs play copies uploaded through GitHub's web editor, because GitHub does not play a video file from the repository there. After a new render, upload the MP4 again (10 MB at most on a free account) and change the address in the README. For another language, add `texts/<language>.json`. `OUT` sets another folder. `FROM` and `TO` (seconds) render only a part of the video.

| File | Content |
|---|---|
| `scenes.js` | The shots, their timing and the movement |
| `ui.js`, `styles.css` | The app's screens, redrawn from the Compose code |
| `texts/<language>.json` | The texts of the video |
| `icons.js` | Material icons ([Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0)) |

The texts inside the app's screens come from the app's own `strings.xml`. After a change in the app's design, compare `screens` with the app and update `ui.js`. The video names no version on purpose, so a new release does not make it outdated.
