# Decisions

- [Rules, and how they are read](#rules-and-how-they-are-read)
- [Requirements, and how they are read](#requirements-and-how-they-are-read)
- [Code and files](#code-and-files)
- [Tests](#tests)
- [Documents](#documents)

The decisions recorded in the development log in [DEVLOG/](DEVLOG/DEVLOG1.md), by subject (Rule 23). Each ends with the
day it was made, and the time where the log has one, as a link to its entry in the log. Where a later decision replaced
an earlier one, the earlier one is named after it, with its own link.

## Rules, and how they are read

- **Game data is kept in `data.json`** (Rule 27), not in the code: the editions, the DLCs and the civs.
  [2026-11-20 05:12:50](DEVLOG/DEVLOG1.md#051250-game-data-ruled-into-datajson-and-a-script-that-renumbers-the-tests)

- **The main folder may hold 11 files** (Rule 14), which Gradle, Git and the template's own files need.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **Assets and resources are exempt from Rule 14.** `app/src/main/assets/` and `app/src/main/res/` keep the web
  version's layout, whatever the number of files.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **Two exemptions from Rule 15.** `build.gradle.kts`, which Gradle needs twice, and the legacy jingles, which keep
  the names of the jingles they stand in for.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **Code is Kotlin and the Gradle scripts** (Rule 26), with the template's shell and YAML files. XML, `.toml`, `.pro`,
  `.properties`, `.gitignore`, `.gitattributes` and the Gradle wrapper's scripts are not code.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **A function's length counts every line** (Rule 11), from `fun` to its closing brace, blank lines too.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)

## Requirements, and how they are read

- **Requirement 27 is rescinded.** The Pool tab's civs may scroll. `REQUIREMENTS.md` keeps its number.
  [2026-12-09 12:38:14](DEVLOG/DEVLOG1.md#123814-the-pool-tabs-civs-as-scrolling-civ-tiles)
  [2026-12-09 20:45:52](DEVLOG/DEVLOG1.md#204552-the-civ-tiles-names-in-cinzel-under-its-own-licence)

- **New requirements are drafted in `documentation/draft_REQUIREMENTS.md`**, for the chief developer to copy into
  `REQUIREMENTS.md` or not.
  [2026-12-15 10:59:46](DEVLOG/DEVLOG1.md#105946-a-slider-for-the-civ-tiles-to-a-row-five-at-first-and-radio-buttons-from-an-image)

- **Tests name no requirement yet.** `REQUIREMENTS.md` is not written, so each test's purpose is in words only.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)

## Code and files

- **Every function stays under a CRAP score of 10**, by splitting it or by a test that a requirement or a bug
  asks for; no test is written for the score. A `when` over the kinds of a sealed type or an enum is kept whole.
  [2026-12-17 11:01:18](DEVLOG/DEVLOG1.md#110118-every-function-under-a-crap-score-of-10-but-three-and-the-tests-still-each-the-only-catcher-of-a-fault)
- **A look chosen by one condition is one object**, such as `ButtonLook` and `MenuLook`, and small choices made in
  many places are shared helpers: `Boolean.bit()`, `pressShift`, `enabledLook`.
  [2026-12-17 11:01:18](DEVLOG/DEVLOG1.md#110118-every-function-under-a-crap-score-of-10-but-three-and-the-tests-still-each-the-only-catcher-of-a-fault)
- **Whether a DLC counts as on is decided in `Logic.dlcOn`**, for the Pool tab and the view model alike; the Draw
  tab's shown name is `PickerView.name`.
  [2026-12-17 11:01:18](DEVLOG/DEVLOG1.md#110118-every-function-under-a-crap-score-of-10-but-three-and-the-tests-still-each-the-only-catcher-of-a-fault)
- **The DLC toggles' section is as tall in every edition** as the Definitive Edition's three rows, an edition's rows
  centred in it, so no civ moves when the edition changes. It is no requirement and has no test.
  [2026-12-18 12:01:30](DEVLOG/DEVLOG1.md#120130-the-dlc-toggles-section-as-tall-in-every-edition-so-the-civs-start-at-one-height)
- **The options are on two options pages, General and Interface**, opened on General every time. The arrow button
  with no page to go to is greyed out. Both pages are laid out at once, so the dialog keeps one height.
  [2026-12-18 17:39:30](DEVLOG/DEVLOG1.md#173930-the-options-on-two-pages-and-civs-of-older-editions-that-can-compact)
- **An older edition's civs can compact**, in list view and tile view alike, by `compactCivs` in the settings; a new
  installation keeps them in their places.
  [2026-12-18 17:39:30](DEVLOG/DEVLOG1.md#173930-the-options-on-two-pages-and-civs-of-older-editions-that-can-compact)
- **The Pool tab has a list view and a tile view**, chosen by radio buttons in the options, tile view at first. List
  view is three columns that shrink to fit; tile view is civ tiles in the look of `aoe2civexplorer`'s, and only the
  civ tiles scroll. Replaced: civ tiles only, four to a row; before that, the list only.
  [2026-12-09 12:38:14](DEVLOG/DEVLOG1.md#123814-the-pool-tabs-civs-as-scrolling-civ-tiles)
  [2026-12-15 09:56:12](DEVLOG/DEVLOG1.md#095612-the-pool-tab-in-list-view-or-tile-view-with-a-pinch-for-the-civ-tiles-to-a-row)
- **A pinch sets the civ tiles to a row**, from 3 to 8, 5 at first; the number is saved with the settings. A slider
  in the options does the same without a pinch. Replaced: 4 at first, and the pinch as the only way.
  [2026-12-15 09:56:12](DEVLOG/DEVLOG1.md#095612-the-pool-tab-in-list-view-or-tile-view-with-a-pinch-for-the-civ-tiles-to-a-row)
  [2026-12-15 10:59:46](DEVLOG/DEVLOG1.md#105946-a-slider-for-the-civ-tiles-to-a-row-five-at-first-and-radio-buttons-from-an-image)
- **A civ tile keeps its name at every size**, also where it is too small to read.
  [2026-12-15 10:59:46](DEVLOG/DEVLOG1.md#105946-a-slider-for-the-civ-tiles-to-a-row-five-at-first-and-radio-buttons-from-an-image)
- **The app has settings of its own**, `poolTiles` and `tilesARow`, saved beside the web version's in the same JSON.
  [2026-12-15 09:56:12](DEVLOG/DEVLOG1.md#095612-the-pool-tab-in-list-view-or-tile-view-with-a-pinch-for-the-civ-tiles-to-a-row)
- **The radio buttons are drawn from `radio_button.webp`**, off on the left and on on the right. Replaced: radio
  buttons drawn in code.
  [2026-12-15 09:56:12](DEVLOG/DEVLOG1.md#095612-the-pool-tab-in-list-view-or-tile-view-with-a-pinch-for-the-civ-tiles-to-a-row)
  [2026-12-15 10:59:46](DEVLOG/DEVLOG1.md#105946-a-slider-for-the-civ-tiles-to-a-row-five-at-first-and-radio-buttons-from-an-image)
- **Four DLC toggles are hidden** to make room for the civ tiles: Lords of the West, Dawn of the Dukes, Dynasties of
  India and The Last Khans. Their civs still toggle one by one. Replaced: the first three only.
  [2026-12-17 10:14:22](DEVLOG/DEVLOG1.md#101422-last-khans-toggle-hidden-and-the-jingle-type-chosen-by-radio-buttons)
- **The jingle type is chosen by radio buttons**, greyed out while jingles are off, each pair of radio buttons on a
  line under its label. Replaced: a dropdown, now deleted with its image.
  [2026-12-17 10:14:22](DEVLOG/DEVLOG1.md#101422-last-khans-toggle-hidden-and-the-jingle-type-chosen-by-radio-buttons)
- **A civ tile that is off is grey, with the cross over its icon.**
  [2026-12-09 12:38:14](DEVLOG/DEVLOG1.md#123814-the-pool-tabs-civs-as-scrolling-civ-tiles)
- **The civ tiles' names are in bold Cinzel**, under the SIL Open Font License 1.1, with its licence beside it in
  `app/src/main/assets/fonts/`, as in `aoe2civexplorer`. Replaced: Trajan Pro Bold in `app/src/main/res/font/`.
  [2026-12-09 12:38:14](DEVLOG/DEVLOG1.md#123814-the-pool-tabs-civs-as-scrolling-civ-tiles)
  [2026-12-09 20:45:52](DEVLOG/DEVLOG1.md#204552-the-civ-tiles-names-in-cinzel-under-its-own-licence)
- **Civs keep their places in older editions** also now that the civ tiles scroll, for now.
  [2026-12-09 20:45:52](DEVLOG/DEVLOG1.md#204552-the-civ-tiles-names-in-cinzel-under-its-own-licence)
- **The civ tiles have no scrollbar.** A finger is enough on a phone.
  [2026-12-09 20:45:52](DEVLOG/DEVLOG1.md#204552-the-civ-tiles-names-in-cinzel-under-its-own-licence)

- **Python counts as code** in `.github/scripts/`, with the shell and YAML files.
  [2026-11-20 05:12:50](DEVLOG/DEVLOG1.md#051250-game-data-ruled-into-datajson-and-a-script-that-renumbers-the-tests)

- **The code's folders.** `logic/`, `picker/`, `device/` and `ui/` with `tabs/`, `menu/` and `widgets/`, none over 7
  files.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **The view model is two files.** `PickerViewModel` extends `PickerCore`; what it offers the screen is unchanged.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **What comments said is in `MAINTAINER.md`.** Only what a maintainer needs was kept; the rest went.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **GitHub runs the tests** with JDK 17, by `bash gradlew testDebugUnitTest`.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)

## Tests

- **Coverage is written only when asked**, by `-PfrcpCoverage`, with the Android Gradle plugin's own JaCoCo; Kover
  was not added.
  [2026-12-17 11:01:18](DEVLOG/DEVLOG1.md#110118-every-function-under-a-crap-score-of-10-but-three-and-the-tests-still-each-the-only-catcher-of-a-fault)
- **PIT stands in for mutator** while mutator cannot run here; a kill that differs between two runs is dropped.
  [2026-12-17 11:01:18](DEVLOG/DEVLOG1.md#110118-every-function-under-a-crap-score-of-10-but-three-and-the-tests-still-each-the-only-catcher-of-a-fault)
- **A test is kept only if it alone catches some fault**, by a kill matrix of PIT's mutants, or checks what PIT
  does not mutate: data, assets, fixtures, colours and the source.
  [2026-12-15 11:39:55](DEVLOG/DEVLOG1.md#113955-the-tests-pruned-to-those-that-alone-catch-a-fault)
- **Tests are renumbered by a script**, `.github/scripts/renumber-tests.py`, in the order of `AllTests.kt`.
  [2026-11-20 05:12:50](DEVLOG/DEVLOG1.md#051250-game-data-ruled-into-datajson-and-a-script-that-renumbers-the-tests)
- **A test sits with the code it checks.** The test of `freshLimit` is among the tests of the picker's rules.
  [2026-11-20 05:12:50](DEVLOG/DEVLOG1.md#051250-game-data-ruled-into-datajson-and-a-script-that-renumbers-the-tests)

- **One assertion a test** (Rules 5 and 25). A test over many civs or files gathers what is wrong and asserts once.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **Each test keeps its origin.** `TESTS.md` has a fourth field, Origin, naming the test of the web version or of the
  app's earlier tests that it follows.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **A test's number starts its name**, such as `t017_`, and `AllTests.kt` runs the classes in the order of
  `TESTS.md`: functional, accessibility, maintainability.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **Rules 10 and 11 are tested in Kotlin**, by `CodeRulesTest`, as `check-rules.sh` cannot check them.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)

## Documents

- **The accessibility checklist is gone through by a person**, with the app on a phone and TalkBack.
  [2026-11-20 05:12:50](DEVLOG/DEVLOG1.md#051250-game-data-ruled-into-datajson-and-a-script-that-renumbers-the-tests)

- **README.md has the template's chapters**, and Microsoft's assets as a last chapter; building is in `MAINTAINER.md`.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **"Adding a new civ" is the most common maintenance task**, and so the first chapter of `MAINTAINER.md`.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **The licence is MIT**, as the template's.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **The log starts on 2026-11-20**, with a short account of what was built before it.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
- **The security contact is left open** until the first release.
  [2026-11-20 04:17:16](DEVLOG/DEVLOG1.md#041716-the-project-set-up-from-the-template-and-brought-under-its-rules)
