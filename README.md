<div align="center">

<img src="src/main/resources/META-INF/pluginIcon.svg" width="88" alt="Clean View icon">

# Clean View

**A distraction-free reading panel for the file you have open.**

![IntelliJ IDEA 2023.3+](https://img.shields.io/badge/IntelliJ%20IDEA-2023.3%2B-3574F0)
![Kotlin 2.2](https://img.shields.io/badge/Kotlin-2.2-7F52FF)
![Version 0.1.4](https://img.shields.io/badge/version-0.1.4-2E7D32)
[![License: Apache 2.0](https://img.shields.io/badge/license-Apache%202.0-D22128)](LICENSE)

</div>

## About

Clean View shows the current file, or any text you paste, in a plain panel: one font, one
color, a white background, and nothing else. No syntax colors, no squiggly underlines, no
inlay hints, no gutter icons, no indent guides, no sticky headers, no caret-line highlight.
Just the text, large and even, so it is easy to read, present, or share a screen of.

It is useful when you want to:

- **Read without noise:** step through a long file as plain, evenly spaced text.
- **Present code:** fill the screen with one keystroke, in a large and consistent font.
- **Show console output:** paste it in and read it in the same clean panel.

## Screenshots

The active file in the side panel, as plain single-color text:

<img src="docs/images/side-panel.png" width="420" alt="The Clean View tool window showing a Java file as plain monospace text on a white background">

Full screen, with one keystroke — no title bar, tabs, toolbar or status bar, just the code:

<img src="docs/images/full-screen.png" width="820" alt="The full-screen Clean View reader filling the screen with code on a white background">

Pasted console output, shown just as cleanly:

<img src="docs/images/console.png" width="420" alt="The Clean View tool window showing pasted console output">

## Features

| Area | What you get |
| --- | --- |
| **Side panel or full screen** | Read in the tool window, or fill the whole screen with one keystroke |
| **Any source** | Load the active editor's file, or paste text such as console output |
| **Clean pages** | Reads a page at a time — whole lines only, no line shown twice, the last page just the remainder |
| **Plain and even** | A single text color on white, fixed line height, tabs shown as spaces |
| **Clear font** | IBM Plex Mono, bundled with the plugin, so the text is easy to read and the same everywhere |
| **Zoom and wide lines** | Make the text larger or smaller, and scroll sideways so long lines fit in full screen |
| **One size, remembered** | The size you pick is shared by the side panel and the full screen, and kept between sessions |

## Shortcuts

Only two global shortcuts, both on the `Ctrl+Alt+Shift` modifier that the IDE leaves free:

| Shortcut | Action |
| --- | --- |
| `Ctrl+Alt+Shift+Z` | Open or close the full-screen reader (loads the active file) |
| `Esc` | Close the full-screen reader |
| `Ctrl+Alt+Shift+R` | Open or close the side panel (loads the active file) |

Full screen is also on the editor's **right-click menu** and under **Tools → Clean View**, which never
clash with anything. Loading from the clipboard is on that same menu and the toolbar button. Everything
else is a plain key while the view has focus (the full-screen view is focused the moment it opens;
in the side panel, click it once):

| Key | Action |
| --- | --- |
| `PageDown` / `PageUp` | Next / previous page (whole lines, never overlapping) |
| `Ctrl+Home` / `Ctrl+End` | Go to the first / last page |
| `↑` / `↓` | Line up / down |
| `←` / `→` | Scroll left / right (for long lines) |
| `+` / `-` | Zoom in / out |
| `Space` | Page down |
| `0` | Reset the zoom |
| `Ctrl` + mouse wheel | Zoom; `Shift` + wheel scrolls sideways |

The size you set (with the spinner, the `+` / `-` keys or `Ctrl`+wheel) is shared by the side panel
and the full screen and is remembered next time. The `Ctrl+Alt+Shift+…` shortcuts can be changed in
**Settings → Keymap** (search for "Clean View").

## Install

Build the plugin, then install it from disk:

1. Run `./gradlew buildPlugin` (on Windows, `.\gradlew.bat buildPlugin`).
2. In the IDE, open **Settings → Plugins → ⚙ → Install Plugin from Disk…**
3. Choose `build/distributions/clean-view-0.1.4.zip`.

The plugin is compiled against IntelliJ IDEA 2025.3 and uses only stable platform APIs, so it
declares support for 2023.3 and later and loads on every JetBrains IDE. If you need a guarantee
for a specific older IDE, run `./gradlew verifyPlugin` against it.

## Getting started

1. Open the **Clean View** tool window on the right side of the IDE.
2. Click **Load active file**, or **Load from clipboard** for pasted text.
3. Press `Ctrl+Alt+Shift+Z` (or right-click → **Clean View: Toggle Full Screen**) for a full-screen, distraction-free view; `Esc` closes it.

## Privacy

Clean View only reads text that is already open in the IDE or on the clipboard, and only when
you ask it to. It keeps nothing and sends nothing anywhere.

## Development

You need JDK 21.

| Command | What it does |
| --- | --- |
| `./gradlew runIde` | Starts a separate IDE with the plugin installed |
| `./gradlew buildPlugin` | Creates the installable ZIP |
| `./gradlew verifyPlugin` | Checks compatibility against other IDE versions |

```
src/main/kotlin/io/github/furkankayam/cleanview
├── CleanTextView.kt               the self-painting, scrollable text view
├── CleanView.kt                   the service, full-screen reader and actions
├── CleanViewSettings.kt           the shared, remembered font size
└── CleanViewToolWindowFactory.kt  the tool window
```

## License

Copyright 2026 furkankayam. Licensed under the [Apache License 2.0](LICENSE).

The bundled font is [IBM Plex Mono](https://github.com/IBM/plex), © IBM Corp., under the
[SIL Open Font License 1.1](src/main/resources/fonts/OFL.txt).
