# Development log, part 1

Part 1 of the development log. The decisions made in the log are listed in [DECISIONS.md](../DECISIONS.md).

- [2026-11-20](#2026-11-20)
- [2026-12-09](#2026-12-09)
- [2026-12-15](#2026-12-15)
- [2026-12-17](#2026-12-17)
- [2026-12-18](#2026-12-18)

## 2026-11-20

### 04:17:16: the project set up from the template and brought under its rules

#### What changed

- **Why.** The project is the app version of frcp.net: it draws a fresh random civ for Age of Empires II, each civ of
  the civ pool once a round. It was to follow the repository template at github.com/cnordenb/repo_template: its
  documents, its procedures for AI agents, its checks, and its rules for code and tests.
- **Before this log.** The repository had four commits from 2026-10-17 and 2026-10-18 and no log. By then the app had
  a port of the web version's `logic.js` and of its tests, a view model following the web version's `script.js`, the
  three tabs, the menu and dialogs in the web version's phone layout, share links and presets shared with the web
  version and the desktop app, the sync tasks, civ icons and page art of its own, and 146 tests.
- **Template files.** `AGENTS.md`, `CLAUDE.md`, `LICENSE`, `.claude/`, `.github/` and `documentation/` were copied
  from the template. The project's name, description, owner, chief developer, test command, stack and the model named
  in the README were filled in. `.github/FUNDING.yml` names one Ko-fi account. `.gitignore` and `.gitattributes` keep
  the project's lines and gain the template's.
- **README.md.** It has the template's chapters. Building, the sync tasks and the overview of the tests moved to
  `MAINTAINER.md`; the chapter on Microsoft's assets stays, last.
- **Folders.** The Kotlin files were moved so that no folder holds more than 7: `picker/` (the view model),
  `device/` (storage, sounds, files, asset paths), and under `ui/` the folders `tabs/`, `menu/` and `widgets/`.
- **The view model in two files.** `PickerViewModel.kt` had 485 lines of code. Its state, saving, sound, draws, undo
  and civ pool are now `PickerCore.kt`, which `PickerViewModel` extends; the factory is `PickerFactory.kt`. What the
  view model offers the screen is unchanged.
- **The screen's long functions.** `DrawTab`, `PoolTab`, the logs' scrollbar and the dropdown were split into smaller
  functions; the swipe's code is in `SwipeGesture.kt` and the scrollbar's in `LogScrollBar.kt`. The longest function
  is now 50 lines.
- **Comments.** All were removed from the Kotlin files and the Gradle scripts, 463 lines in the Kotlin files. What a
  maintainer needs of them is in `MAINTAINER.md`.
- **Lines.** Every line of code over 120 characters was wrapped.
- **Tests.** 352, up from 146. Each test now makes one check, so most of the old tests became several; ten checks
  that another test already made, or that followed from one, were dropped. Tests 1 to 343 are functional, 344 to 350
  check the contrast of text, and 351 and 352 are new: no comments in the code, and no function over 60 lines. Each
  test's name starts with its number, and `AllTests.kt` runs the test classes in the order of `TESTS.md`.
- **Checked.** All 352 tests passed, and the debug build, the release build and lint ran without error. Eleven tests
  were shown to fail when the code they protect was broken on purpose: the cap of the log, closing a round twice, a
  share link without draws, the cap of undo, the sound of a reset, the preview of a share link, the longest glide, a
  page of the scrollbar, the least number of tiles, a planted comment and a planted function of 62 lines. Each
  breakage was undone. `bash .github/scripts/check-rules.sh` passed.
- **Documents.** `MAINTAINER.md`: written, with "Adding a new civ" first. `TESTS.md`: all 352 tests, each with an
  Origin field naming the test of the web version or of the app's earlier tests that it follows. `TERMINOLOGY.md`: 28
  terms of the app, from "web version" to "sync task". `DECISIONS.md`. `AGENTS.md`: the stack.
- **Rules.** Rule 14: the main folder may hold 11 files, and `app/src/main/assets/` and `app/src/main/res/` are
  exempt. Rule 15: `build.gradle.kts` and the legacy jingles are exempt. Rule 26: `*.xml`, `*.toml`, `*.pro`,
  `*.properties`, `.gitignore`, `.gitattributes`, `gradlew` and `gradlew.bat` are not code. `check-rules.sh` follows
  all three, and checks `*.kt` and `*.kts` for the lengths of lines and files.
- **The workflow.** `.github/workflows/checks.yml` selects JDK 17 and runs `bash gradlew testDebugUnitTest`.

#### How the rules were read

- **Rule 11** was read as counting every line from a function's `fun` to its closing brace, blank lines too.
- **Rules 5 and 25** were read as one assertion in each test. A test that goes through many civs or files gathers
  what is wrong and asserts once that nothing is.
- **Rule 10** was applied to `.github/FUNDING.yml` as well, a YAML file, by leaving only its one line in use.

#### Not done

- `REQUIREMENTS.md` is still the template's, to be written by the chief developer. Until then no test's purpose
  names a requirement.
- The placeholder for the security contact in `.github/SECURITY.md` is left, so the `project-setup` skill stays.
- The app was not tried on a phone or an emulator after the screen's functions were split; only the tests, the
  builds and lint ran.
- The workflow was not run: it runs on GitHub at the first push. Whether the runner has what the build needs is not
  known.
- `.github/ACCESSIBILITY.md` is the template's checklist with nothing marked.
- `gradlew` is not marked executable in Git, which is why the workflow starts it with `bash`.
- Renumbering 352 tests by hand after a change is long work; no tool for it is in the project.

#### Questions

1. **Data in `data.json`.** The earlier practice that what belongs to the game lives in `data.json`, not in the code,
   is not among the rules. Should it become a rule? Proposal: yes, as a new rule after Rule 26.
2. **A tool for renumbering.** Should the project hold a script that renumbers the tests and rewrites the numbers in
   `TESTS.md`? Proposal: yes, in `.github/scripts/`, since Rule 3 asks for as few steps as possible.
3. **One test of the rules among the view model's.** Test 125 checks `freshLimit`, a function of `Logic.kt`, from the
   view model's tests. Should it move to the tests of the rules? Proposal: yes, at the next change of the tests.
4. **The accessibility checklist.** Should the 55 items of `.github/ACCESSIBILITY.md` be gone through for the app
   now? Proposal: yes, by a person with the app on a phone and TalkBack.

### 05:12:50: game data ruled into data.json, and a script that renumbers the tests

#### What changed

- **Answers.** Of the questions of 04:17:16, in
  [the project set up from the template and brought under its rules](#041716-the-project-set-up-from-the-template-and-brought-under-its-rules):
  game data in `data.json` becomes a rule (1); the project holds a script that renumbers the tests (2); the test of
  `freshLimit` moves to the tests of the picker's rules (3); the accessibility checklist is to be gone through by a
  person with the app on a phone (4).
- **Rules.** Rule 27, new: what belongs to the game is kept in `data.json`, not in the code.
- **Renumbering.** `.github/scripts/renumber-tests.py` goes through the test classes in the order of `AllTests.kt`,
  numbers every test in its name, and rewrites the numbers, files and lines of `TESTS.md`. An entry follows its test
  by the old number; a new test gets an entry to fill in, and a removed test loses its entry.
- **The test of `freshLimit`** moved from `VmSettingsActionsTest.kt` to the end of `DrawTest.kt`, where it uses that
  file's own value for "the most" instead of the view model's setting.
- **Tests.** 352, as before. Test 125 became Test 71, and Tests 71 to 124 became 72 to 125; 55 were renumbered, by
  the script.
- **Checked.** All 352 tests passed after the renumbering, and `bash .github/scripts/check-rules.sh` passed. The
  script's handling of a new test and of a removed test was not tried.
- **Documents.** `MAINTAINER.md`: how to renumber, the script in the table of files, and Rule 27 among the rules for
  changing the code. `TESTS.md`: the numbers, and Test 71's file and lines. `check-rules.sh`: `*.py` is checked as
  code. `DECISIONS.md`.

#### Not done

- The accessibility checklist is still unmarked: it needs a person, a phone and TalkBack.
- `REQUIREMENTS.md` is still to be written; a draft of requirements was given outside the project's files.
- The code was not checked against Rule 27 by reading; no test checks it.

## 2026-12-09

### 12:38:14: the Pool tab's civs as scrolling civ tiles

#### What changed

- **Why.** The Pool tab was to show its civs as tiles instead of a list, as the repository `aoe2civexplorer` shows
  its civilisations while its "Civ view:" is "Tile".
- **Civ tiles.** `CivRows` in `PoolTab.kt` lays the civs out four to a row (`TILES_A_ROW`), 6 dp apart. `CivTile`,
  new, draws one: the box `civ_box.webp`, the civ's icon, and its name in the box's red band, each placed and sized
  as a share of the tile's side by the numbers of `css/pictures.css` in `aoe2civexplorer`. The name is in Trajan Pro
  Bold, white running to orange, with a shadow, and ends in an ellipsis when it is too long. `CivToggle` and
  `CIV_ROW` are gone.
- **Off.** A civ tile that is off has its box and icon grey, the cross over the icon as before, and its name running
  from white to grey. The name is no longer struck through.
- **Scrolling.** The civ tiles scroll on their own, between the DLC toggles and the buttons; they no longer shrink to
  fit. Requirement 27 was said to be dropped when this was asked; `REQUIREMENTS.md` still has it, see Questions.
- **Places.** `civGrid` still keeps every civ's place, now in rows of four, so civs newer than the chosen edition
  leave empty places.
- **Assets.** `app/src/main/assets/images/ui/civ_box.webp` is a copy of `assets/images/ui/panels/civ_box_4k.webp`
  of `aoe2civexplorer`, and `app/src/main/res/font/trajan_pro_bold.ttf` of its `assets/fonts/TrajanPro-Bold.ttf`.
  Both were copied by hand; the sync tasks do not bring them.
- **Colours.** `Ink` in `Theme.kt` gains `TileName`, `TileNameOff` and `TileShadow`.
- **Tests.** 352, as before. Test 329 now checks four places to a row instead of three, and is named so.
- **Checked.** Test 329 was changed first and failed against the rows of three. After the change all 352 tests
  passed, the debug build, the release build and lint ran without error, and `bash .github/scripts/check-rules.sh`
  passed.
- **Documents.** `TESTS.md`: Test 329, and the purpose of Test 333. `TERMINOLOGY.md`: "civ tile". `MAINTAINER.md`:
  step 6 of "Adding a new civ", the table of files, what is not copied from the web version, the departures from the
  web version, and "The Pool tab". `DECISIONS.md`.

#### Not done

- The app was not tried on a phone or an emulator: how the civ tiles look, how the names read at about 8 sp, and how
  the scrolling feels were not seen.
- `REQUIREMENTS.md` was not changed (Rule 2): Requirement 27 still stands in it, and the app now breaks it.
- crapper, dryer and mutator were not run: they do not support Kotlin.
- No test checks the look of a civ tile; it is drawn by Compose, which the tests cannot run without a phone.
- The civ tiles have no scrollbar of the game's look, as the logs have.
- `README.md` does not name the font among the assets.

#### Questions

1. **Requirement 27.** "The Pool tab will show all its civs without scrolling" was said to be dropped. Should it be
   removed from `REQUIREMENTS.md`, or reworded? Proposal: remove it, which renumbers Requirements 28 to 38, or
   reword it to "The Pool tab will show its civs as civ tiles" and keep the numbers.
2. **Empty places.** In The Age of Kings 13 of the civs are shown, so most places of the scrolling grid are empty.
   Should the civs of an edition close up now that the grid scrolls? Proposal: keep the places until the tab has
   been seen on a phone, since closing up reverses an earlier departure from the web version.
3. **The font's licence.** Trajan Pro is a commercial font of Adobe's and is now shipped inside the app. Should
   `README.md` name it, and is its licence in order for an app? Proposal: check the licence before the first
   release, and name the font in the README's last chapter.
4. **A scrollbar.** Should the civ tiles get the game's scrollbar, as the logs have? Proposal: no, a finger is
   enough on a phone.

### 20:45:52: the civ tiles' names in Cinzel, under its own licence

#### What changed

- **Answers.** Of the questions of 12:38:14, in
  [the Pool tab's civs as scrolling civ tiles](#123814-the-pool-tabs-civs-as-scrolling-civ-tiles): Requirement 27
  is rescinded in `REQUIREMENTS.md`, its number kept (1); civs keep their places in older editions for now (2); the
  font and its licence are those `aoe2civexplorer` now has (3); the civ tiles get no scrollbar (4).
- **The font.** `aoe2civexplorer` no longer holds Trajan Pro: `Cinzel.ttf` stands in for it, under the SIL Open
  Font License 1.1. `app/src/main/res/font/trajan_pro_bold.ttf` was removed. `app/src/main/assets/fonts/` now holds
  copies of `Cinzel.ttf` and of its licence, `OFL-Cinzel.txt`. The font is in the assets because `res/font/` may
  hold only fonts, and the licence must be beside the font.
- **Loading it.** `Cinzel.ttf` holds every weight in one file, so `tileFont` in `PoolTab.kt` asks for its bold
  weight, 700. `Assets.TILE_FONT` says where the font is.
- **Replaced.** The civ tiles' names in Trajan Pro Bold, of
  [12:38:14](#123814-the-pool-tabs-civs-as-scrolling-civ-tiles).
- **Tests.** 352, as before; none changed.
- **Checked.** All 352 tests passed, the debug build, the release build and lint ran without error, and the release
  app was seen to hold `assets/fonts/Cinzel.ttf` and `assets/fonts/OFL-Cinzel.txt`.
  `bash .github/scripts/check-rules.sh` passed.
- **Documents.** `README.md`: a last chapter, "Fonts", naming Cinzel and its licence. `MAINTAINER.md`: the table of
  files, the font and its licence among what is not copied from the web version, and "The Pool tab". `DECISIONS.md`.

#### Not done

- The app was still not tried on a phone or an emulator, so the names in Cinzel were not seen, nor whether the bold
  weight shows.
- crapper, dryer and mutator were not run: they do not support Kotlin.
- No test checks that the font's licence stays beside the font.

## 2026-12-15

### 09:56:12: the Pool tab in list view or tile view, with a pinch for the civ tiles to a row

#### What changed

- **Why.** The user was to choose between the Pool tab's civs as a list and as civ tiles, by radio buttons in the
  options, and in tile view to pinch between 3 and 8 civ tiles to a row.
- **Settings.** `Settings.kt` has two new settings, the app's own: `poolTiles`, on at first, and `tilesARow`, 4 at
  first, with `TILES_FEWEST` 3 and `TILES_MOST` 8. Both are saved with the others. A saved `tilesARow` outside 3 to 8
  reads as the nearer end, and one that is not a whole number as 4.
- **List view.** `CivList` and `CivToggle` in `PoolTab.kt` are the list as it was before
  [2026-12-09 12:38:14](#123814-the-pool-tabs-civs-as-scrolling-civ-tiles): three columns of icons and names whose
  rows shrink until all fit, without scrolling, a civ that is off struck through.
- **Tile view.** The civ tiles moved from `PoolTab.kt` to `CivTiles.kt`, new: `CivTiles`, `CivTile`, `tileFont` and
  `tileName`. `PoolTab` shows `CivTiles` or `CivList` by `poolTiles`. `TILES_A_ROW` is gone; `civGrid` takes the
  number of places to a row.
- **The pinch.** `pinch` in `CivTiles.kt` follows two fingers on the tile view. `pinchedTilesARow` divides the number
  the pinch started from by how far the fingers have moved apart, rounds it, and keeps it within 3 and 8. While two
  fingers are down their moves are taken before the scrolling and the civ tiles see them, so a pinch neither scrolls
  nor switches a civ. `setTilesARow` in `PickerViewModel.kt` saves each new number at once, without a sound.
- **The options.** Under "Display", "Pool tab view" has two radio buttons, "List" and "Tiles" (`PoolViewOption` in
  `OptionsDialog.kt`). `RadioRow`, new in `Controls.kt`, draws a radio button in code: a cream disc with a brown
  ring, gold while pressed, with a brown dot when chosen. Choosing sounds the button, as a checkbox does.
- **Replaced.** The Pool tab showing its civs as civ tiles only, four to a row, of
  [2026-12-09 12:38:14](#123814-the-pool-tabs-civs-as-scrolling-civ-tiles).
- **Tests.** 356, up from 352. New: Test 120, a saved `tilesARow` reads within 3 and 8; Test 127, `setTilesARow`
  saves; Test 336, a pinch changes the civ tiles to a row in step; Test 337, a pinch stays within 3 and 8. Changed:
  Test 115 expects the two new settings among the defaults, Test 116 changes them too, and Test 331, formerly 329,
  checks rows of 3 to 8 places instead of 4. 237 tests were renumbered, by the script.
- **Checked.** All 356 tests passed, the debug build, the release build and lint ran without error, and
  `bash .github/scripts/check-rules.sh` passed. Each new or changed test but Test 115 was shown to fail when the
  code it protects was broken on purpose: the pinch multiplying instead of dividing (Tests 336 and 337), its bounds
  moved to 4 and 7 (Tests 336 and 337), a saved `tilesARow` read without bounds (Test 120), `setTilesARow` not
  saving (Test 127), `civGrid` always four to a row (Test 331), and `poolTiles` always saved as on (Test 116). Each
  breakage was undone.
- **Documents.** `TESTS.md`: the six entries, and the numbers. `TERMINOLOGY.md`: "list view", "tile view" and
  "pinch". `MAINTAINER.md`: step 6 of "Adding a new civ", the table of files, the departures from the web version,
  the settings, "The Pool tab" and the options. `DECISIONS.md`.

#### Not done

- The app was not tried on a phone or an emulator; none was connected. How the pinch feels, whether it and the
  scrolling keep out of each other's way, and how the radio buttons look were not seen. The civ tiles themselves
  have still not been seen either.
- No test checks the pinch's gesture, the radio buttons or which view the Pool tab shows: Compose draws them, which
  the tests cannot run without a phone. Only the numbers behind them are tested.
- At 8 to a row a civ tile is about 40 dp wide and its name about 4 sp, too small to read. Nothing was done about
  it.
- The pinch has no other way to do the same: no button, slider or action for a screen reader. See Questions.
- `REQUIREMENTS.md` was not changed (Rule 2) and has no requirement for the two views or the pinch, so of the new
  tests only Test 127 names one (Requirement 35).
- crapper, dryer and mutator were not run: they do not support Kotlin.
- The tile view does not keep its place when the civ tiles to a row change: the same rows stay scrolled to, not the
  same civs.

#### Questions

1. **Another way than the pinch.** A pinch needs two fingers, and success criterion 2.5.1 Pointer Gestures asks for
   a way with one. Should the options get a control for the civ tiles to a row? Proposal: yes, a slider from 3 to 8
   under the radio buttons, enabled in tile view.
2. **Requirements.** Should `REQUIREMENTS.md` gain requirements for the two views and the pinch, so that Tests 120,
   336 and 337 can name them? Proposal: yes, three: the choice of view, the pinch, and its bounds of 3 and 8.
3. **The first view.** A new installation starts in tile view, 4 to a row. Should it start in list view, as the web
   version looks? Proposal: keep tile view.
4. **The radio buttons' look.** They are drawn in code, as no image of the game's radio button is among the assets.
   Should an image be made? Proposal: keep the drawn ones until they have been seen on a phone.
5. **Names at 8 to a row.** Should a civ tile drop its name, or show it larger, when the tiles are small? Proposal:
   decide after seeing it on a phone.

### 10:59:46: a slider for the civ tiles to a row, five at first, and radio buttons from an image

#### What changed

- **Answers.** Of the questions of 09:56:12, in
  [the Pool tab in list view or tile view, with a pinch for the civ tiles to a row](#095612-the-pool-tab-in-list-view-or-tile-view-with-a-pinch-for-the-civ-tiles-to-a-row):
  the options get a control for the civ tiles to a row (1); requirements are drafted in a file of their own (2); a
  new installation starts in tile view with 5 civ tiles to a row (3); the radio buttons are drawn from
  `radio_button.webp` (4); a civ tile keeps its name at every size (5).
- **The slider.** Under "Display" in `OptionsDialog.kt`, below the radio buttons, a line "Civ tiles per row: N" and
  a `ParchmentSlider` from 3 to 8 call `setTilesARow`, as the pinch does. The slider is dimmed and still in list
  view.
- **The first number.** `TILES_DEFAULT` in `Settings.kt` is 5, was 4. A saved number stays as it was saved.
- **The radio buttons.** `RadioRow` in `Controls.kt` draws a cell of `app/src/main/assets/images/ui/radio_button.webp`,
  an atlas of two cells of 30 x 30 pixels: off on the left, on on the right. It has no pressed look, so a radio
  button looks the same while pressed. The image is the app's own; the sync tasks do not bring it.
- **Draft requirements.** `documentation/draft_REQUIREMENTS.md`, new, proposes Requirements 39 to 45: the two
  views, the radio buttons, the pinch, its bounds, a way without a pinch, the first view and number, and the name
  on every civ tile. `REQUIREMENTS.md` was not changed (Rule 2).
- **Replaced.** The radio buttons drawn in code, and 4 civ tiles to a row at first, of
  [09:56:12](#095612-the-pool-tab-in-list-view-or-tile-view-with-a-pinch-for-the-civ-tiles-to-a-row).
- **Tests.** 356, as before. Test 115 expects 5 civ tiles to a row among the defaults. Test 120 expects 5 for a
  saved number that is not whole or is text, and its text is now "7" so that it differs from the default.
- **Checked.** All 356 tests passed, the debug build, the release build and lint ran without error, and
  `bash .github/scripts/check-rules.sh` passed. Tests 115 and 120 failed against the default of 4 before it was
  changed.
- **Documents.** `TESTS.md`: Test 120. `MAINTAINER.md`: the table of files, the radio button among what is not
  copied from the web version, "The Pool tab" and the options. `DECISIONS.md`.

#### Not done

- The app was still not tried on a phone or an emulator: the slider, the radio buttons' image at 16 dp, and the
  pinch were not seen.
- No test checks that `radio_button.webp` exists or has two cells.
- No test names the drafted requirements; they are not requirements yet.
- The tile view still does not keep the same civs in sight when the civ tiles to a row change.
- crapper, dryer and mutator were not run: they do not support Kotlin.

### 11:39:55: the tests pruned to those that alone catch a fault

#### What changed

- **Why.** Every test that catches no fault which another test does not already catch was to be deleted, with the
  helpers only such tests use, without letting through a fault the tests catch today. The aim was a tenth of the
  tests and of their runtime.
- **The kill matrix.** PIT 1.31.0, a mutation tool for the JVM, was run from outside the project on the compiled
  classes of `app/src/main/java/`, with all its mutators and `fullMutationMatrix`, so every mutant was run against
  every test that reaches it. It made 24020 mutants: 20377 in code no test reaches (the Compose screen), 2805
  killed, 806 survived and 32 timed out. A timeout was not counted as a kill. The matrix was built twice, and the two
  agreed on every mutant, so no kill came from a flaky test. A run with PIT's default mutators only (7337 mutants,
  762 killed) was made first and set aside as too weak: it leaves constants alone.
- **The cover.** The tests were chosen as a weighted set cover of the 2805 killed mutants, each test's runtime its
  cost, solved exactly as an integer programme. 153 tests are each the only killer of some mutant.
- **Out of scope, kept.** 53 tests check what PIT does not mutate, so the matrix cannot judge them: all of
  `DataTest` (`data.json`, the icons, atlases and jingles), `CompatTest` (the fixtures of frozen civ IDs and share
  links), `PageArtTest` (the page art), `UiContrastTest` (the colours), `CodeRulesTest` (the source), and the test
  of `PresetTest` that the older desktop preset still has its old civ names.
- **Deleted.** 134 tests, in 22 of the test classes: `DrawTest` 15, `PresetTest` 14, `StateTest` 12, `ShareTest` 8,
  `PoolTest` 8, `SwipeTest` 8, `DrawingTest` 7, `LinkTest` 7, `VmRerollTest` 7, `VmUndoTest` 7, `UiSliderTest` 7,
  `VmLaunchTest` 6, `UiScrollBarTest` 5, `VmResetTest` 4, `VmPresetTest` 4, `VmSettingsActionsTest` 4,
  `PoolTabTest` 3, `VmPoolRoundTest` 3, `VmDrawSoundTest` 2, `PickerViewTest` 1, `SettingsTest` 1 and
  `VmDlcToggleTest` 1. No test was rewritten and no test class emptied. With them went 12 helpers that nothing else
  used, among them `namesOf` in `TestData.kt`, and 16 imports.
- **Tests.** 222, down from 356: 169 chosen by the cover and the 53 out of scope. 197 were renumbered, by the
  script. Of the tests of 09:56:12 and 10:59:46, the test that a pinch changes the civ tiles to a row in step went;
  the test of its bounds kills the same mutants.
- **Checked.** PIT was run again on the 222 tests over the same 24020 mutants: the same 2805 were killed, none
  fewer, with 801 surviving, 32 timing out and 20382 unreached. The runtime of the tests themselves went from 3.60
  to 2.98 seconds. The 222 tests passed in three random orders in one JVM, and each alone in a JVM of its own. All
  222 passed under Gradle, and `bash .github/scripts/check-rules.sh` passed.
- **Documents.** `TESTS.md`: 134 entries removed and the rest renumbered. `DECISIONS.md`.

#### Not done

- A tenth was not reached: the tests went from 356 to 222 and their runtime from 3.60 to 2.98 seconds. Rules 5 and
  25 give each test one check, so 153 tests are the only killer of some mutant, and the slow tests are the 18 of
  `PageArtTest` and the others that read images, which are out of scope and kept.
- PIT cannot tell a failed assertion from an exception thrown inside a test: both count as a kill. Only timeouts and
  crashes of its own JVMs were left out.
- The 801 surviving mutants are gaps; no test was written for them. 387 are changed constants and many of the rest
  are in Kotlin's generated code, where a mutant often behaves as the original; they were not gone through one by
  one. Most are in `Logic.kt` (341), `PickerViewModel.kt` (156) and `PickerCore.kt` (139).
- The fixture `presets/desktop-log.txt` is no longer read by any test. It was left, since `syncWebTestFixtures`
  copies the whole folder and would bring it back.
- The requirements were not gone through to see which now have no test that names them; a deleted test's fault is
  still caught, but by a test with another purpose.
- PIT, the matrices and the lists of the 153 tests' mutants and of the surviving mutants are outside the project,
  in a temporary folder. Nothing of PIT was added to the build.
- crapper, dryer and mutator were not run: they do not support Kotlin.

#### Questions

1. **The unread fixture.** Should `syncWebTestFixtures` leave out `presets/desktop-log.txt`, so that it can be
   deleted? Proposal: leave it; it is the web version's and costs nothing.
2. **Pruning again.** Should PIT become part of the project, as a Gradle task, so that the pruning can be repeated?
   Proposal: no, until it is needed a second time.

## 2026-12-17

### 10:14:22: Last Khans' toggle hidden, and the jingle type chosen by radio buttons

#### What changed

- **Last Khans.** `khans` joined `HIDDEN_DLC_TOGGLES` in `PoolTab.kt`, beside `west`, `dukes` and `india`, so the
  Pool tab no longer shows its DLC toggle in DE. Its civs still toggle one by one. DE now shows 5 DLC toggles, in
  3 rows of 2.
- **Jingle type.** The options choose Definitive Edition or Legacy jingles by two radio buttons instead of a
  dropdown. They are greyed out and cannot be pressed while jingles are off, as the dropdown was. `RadioRow` in
  `Controls.kt` gained `enabled` for this.
- **Radio buttons under their label.** `RadioOption` in `OptionsDialog.kt` draws a label with its radio buttons on a
  line beneath it, for the jingle type and the Pool tab view alike, since "Jingle type", "Definitive Edition" and
  "Legacy" do not fit on one line of a phone. `PoolViewOption` went.
- **The dropdown.** With nothing left using it, `ParchmentDropdown` and `DropdownOption` were deleted from
  `Inputs.kt`, `dropdown_button` from `uiImages` in `app/build.gradle.kts`, and
  `app/src/main/assets/images/ui/dropdown_button.webp`.
- **Tests.** 222, unchanged. Tests 206 and 207 still hold: `khans` is a toggle the data has, and every edition's shown
  DLC toggles fit in three rows of two. No test was written for which toggles are hidden or for the radio buttons:
  no requirement names either.
- **Checked.** All 222 tests passed; the release build and its lint ran without error; `bash
  .github/scripts/check-rules.sh` passed.
- **Documents.** `MAINTAINER.md`: the table of files, the hidden DLC toggles and the options. `DECISIONS.md`.

#### Not done

- The app was not tried on a phone or an emulator: the radio buttons' look on their own line, and greyed out, are
  unseen.
- `draft_REQUIREMENTS.md` was not changed; it names the radio buttons only for the Pool tab view.


### 11:01:18: every function under a CRAP score of 10 but three, and the tests still each the only catcher of a fault

#### What changed

- **Why.** ub-mode's tools, crapper, dryer and mutator, now read Kotlin. The code was to have an acceptable CRAP
  score, no duplication, mutation testing, and then the tests pruned again.
- **Coverage.** `app/build.gradle.kts` turns on the Android Gradle plugin's unit-test coverage when Gradle is run with
  `-PfrcpCoverage`, so `./gradlew -PfrcpCoverage createDebugUnitTestCoverageReport` writes the coverage that crapper
  and mutator read. Without the property the build and the tests run as before.
- **CRAP scores.** 64 functions had a CRAP score of 10 or more; 3 have now. 57 of the 64 were code the tests cannot run
  on a computer: the screen, the swipes, the sounds, the preset files and `MainActivity`, with `renumber-tests.py`.
  Untested, a function stays under 10 only with at most one decision, so these were split into small functions, each
  named for what it does. No test was written for a score's sake (Rule 25).
- **Choices as data.** A look chosen by one condition is now one object: `ButtonLook` for the parchment button and
  `MenuLook` for a menu item. `Boolean.bit()` in `Images.kt`, `pressShift` and `enabledLook` in `Controls.kt` replace
  the same small choices made in many places; the slider and the radio buttons share `enabledLook`.
- **One decision in one place.** Whether a DLC counts as on is decided by `Logic.dlcOn`, which the Pool tab and
  `toggleDlc` both use. The Draw tab's shown name and its icon's label are `name` and `iconLabel` of `PickerView`, and
  `currentCell` of the view model gives the current civ's icon cell.
- **Tested code.** `parseState`, `parseShare`, `parsePreset`, `decodeUriComponent`, `Picker.next`, `Settings.parse`
  and `swipeCell` were split; the tests pinned what they did.
- **The three left.** `Dialogs` (7), `perform` in `AppScreen.kt` (5) and `travel` in `SwipeGesture.kt` (4) are each
  one `when` over the kinds of dialog, effect or swipe. Split, they would read worse, so they were kept.
- **Duplication.** dryer found no pair at a similarity of 0.8 or more, before the changes and after.
- **Dead code.** Seven imports that nothing used were taken out of `Dialogs.kt`, `MainMenu.kt` and
  `OptionsDialog.kt`.
- **Mutator.** It could not run: on Windows without Developer Mode it links its workers' copies of the project with
  junctions, and Gradle refuses to read `app/src/main/res` through one. No mutant was run. PIT 1.31.0 was used in
  its place, from outside the project, as on 2026-12-15.
- **Pruning.** PIT built the kill matrix twice, with all its mutators: 25030 mutants. 155 of them were killed or
  timed out differently in the two runs; 147 of those are in `GameData`'s companion, where the game data is read once
  and kept, so which test reads it first decides who kills them. Those kills were dropped. 2837 mutants were killed
  in both runs. With the 53 tests of data, assets, fixtures, colours and source kept as out of scope, as on
  2026-12-15, the cover needs every one of the other 169 tests: each is the only killer of some mutant. No test was
  deleted.
- **Tests.** 222, unchanged.
- **Checked.** All 222 tests passed under Gradle, in three random orders in one JVM, and each alone in a JVM of its
  own. `renumber-tests.py` gave byte for byte the same `TESTS.md` and test files before and after its split, on a
  copy of the tests with a number taken off, a test added and a test removed. The debug and release builds and lint
  ran without error; lint's warnings on two of the new functions were mended. `bash .github/scripts/check-rules.sh`
  passed.
- **Documents.** `MAINTAINER.md`: how to write coverage and run the tools. `TERMINOLOGY.md`: coverage, CRAP score,
  mutant. `DECISIONS.md`.

#### Not done

- The app was not tried on a phone or an emulator. The screen's code was split without a test that runs it, so a
  mistake there would show only on a phone: the menu, the dialogs, the swipes, the toast, the log's scrollbar, the
  slider, the Pool tab and the sounds are worth a look.
- No mutant survivor was killed and no uncovered code was covered: 853 mutants survived and 21219 were reached by no
  test. Of the survivors, 179 are in Kotlin's generated functions, such as `copy` and `equals`, and many more change
  a constant; they were not gone through one by one. Most are in `Logic.kt` (373), `PickerViewModel.kt` (156) and
  `PickerCore.kt` (122). Rule 25 lets a test be written only for a requirement or a bug.
- mutator was not run, see above. PIT, its matrices and the lists of survivors are in a temporary folder outside
  the project.
- The two questions of 11:39:55 on 2026-12-15 are still open.

#### Obstacles met, and how they were solved

- In the first pass of the cover, five tests seemed to catch nothing that others did not, and were deleted. The cause
  was a fault in the script that read PIT's report: it keyed mutants without the instruction they change, so 25030
  mutants became 19151 and kills were lost. With the key mended, the five each catch a fault of their own, and they
  were put back as they were; the tests and `TESTS.md` are as committed.

#### Questions

1. **ub-mode for Kotlin.** `AGENTS.md` lists the languages in which code is always written by ub-mode, and Kotlin is
   not among them. crapper and dryer now work for this project; mutator would need Developer Mode on Windows, for
   symlinks in place of junctions. Should Kotlin join the list? Proposal: yes for crapper and dryer, with mutator
   named as not working here until Developer Mode is on.
2. **The survivors.** Should tests be written for surviving mutants where a requirement covers the behaviour they
   change? Proposal: not now; go through them when a requirement is next worked on.

## 2026-12-18

### 12:01:30: the DLC toggles' section as tall in every edition, so the civs start at one height

#### What changed

- **Why.** The DLC toggles' section was as tall as its rows: three rows in the Definitive Edition, two larger in the
  HD Edition, one in Age of Kings. The civs below it started higher in the two older editions, 17 and 49 pixels on a
  screenshot 720 wide, and in list view their rows stood further apart, so a civ moved when the edition changed.
- **The section.** `DlcToggles` in `PoolTab.kt` now has the height `DLC_SECTION`, that of three rows of 22 dp with
  their gaps of 2 dp, which is the Definitive Edition's. An edition's rows are centred in it. The DLC toggles
  themselves are as before. The list view and the tile view both start below it.
- **Tests.** 222, unchanged. This is not a requirement, so no test was written for it (Rule 25).
- **Checked.** All 222 tests passed; the release build and lint ran without error. The tallest section of the three
  editions, by the sizes in `data.json`, is the Definitive Edition's 70 dp, against 62 dp and 45 dp, so none is cut.
  dryer found no duplication, and crapper no new function at a CRAP score of 10 or more.
- **Documents.** `MAINTAINER.md`: the Pool tab. `DECISIONS.md`.
- **Tools' leftovers.** `target/`, `.metrics/` and the mutation testing files of 2026-12-17 were moved to
  `deletion/`, which git ignores, and that folder was then emptied. The lists of survivors named at 11:01:18 on
  2026-12-17 are gone with it; a new run of PIT would write them again.

#### Not done

- The app was not tried on a phone or an emulator, so the civs' height against the line was not seen.
- The questions of 11:01:18 on 2026-12-17 and of 11:39:55 on 2026-12-15 are still open.

### 12:49:14: requirements 46 to 54 drafted, on two pages of options and on civs that compact

#### What changed

- **Draft.** `documentation/draft_REQUIREMENTS.md` holds nine drafted requirements, 46 to 54: the options on two
  pages, General and Interface, each fitting on the screen, with buttons between them; and a choice, by radio
  buttons, of whether the civs of the Pool tab keep their places or compact when an older edition is chosen. They
  say what the app does, not how it looks. The earlier draft, now Requirements 39 to 45, was no longer in the file.
- **Not built.** Nothing in the code changed. How the buttons look is not drafted: square, as high as the OK
  button, of `button_9slice` with `arrow-left.png` and `arrow-right.png`, left of the OK button.

#### Questions

1. **First page.** The draft opens the options on General (50). Should they open there every time, or on the page
   last shown? Proposal: General every time.
2. **The ends.** On the last page, does the button to the next page go round to the first, or is it greyed?
   Proposal: greyed, as only two pages exist.
3. **The default.** The draft keeps the civs in their places on a new installation (54), as the app does now.
   Proposal: so.
4. **Which views compact.** Does the choice hold for the list view and the tile view alike? Proposal: both.
5. **When the app opens.** "Every other setting" puts the two settings under "When the app opens" on Interface
   with the display settings. Is that meant? Proposal: yes, as drafted.

### 17:39:30: the options on two pages, and civs of older editions that can compact

#### What changed

- **Why.** Requirements 46 to 54, drafted at 12:49:14, are now in `REQUIREMENTS.md`, and were built.
- **Options pages.** `OptionsPage` in `PickerView.kt` has General and Interface. The page shown is part of the
  dialog, `Dialog.Options(page)`. `openOptions` opens on General; `turnOptionsPage` in the view model goes one page
  on or back and does nothing at the ends.
- **The dialog.** `OptionsDialog.kt` shows General with sound and continuous freshness, and Interface with display
  and "When the app opens". Its title names the page, as "Options: General". Both pages are laid out and only the
  one shown is placed, so the dialog is as tall on both and its buttons do not move.
- **Arrow buttons.** `ArrowButton` in `Controls.kt` is square, 34 dp like the OK button's height, of
  `button_9slice` with `arrow-left.png` or `arrow-right.png` on it, greyed out when there is no page to go to. The
  two sit left of the OK button. `ShareButton` and it share `ButtonIcon`. `placed` moved from `AppScreen.kt` to
  `Controls.kt`, where the tabs and the options pages both use it.
- **Compacting.** `compactCivs` is a new setting, off at first, chosen by two radio buttons, "Keep places" and
  "Compact", under display on the Interface page. With it on, `civGrid` leaves out the places of civs newer than
  the edition, in list view and tile view alike.
- **Tests.** 227, up from 222. Tests 84 to 87 check the two pages, the page the options open on, and the next and
  previous page; Test 213 checks that compacted civs leave no place empty. Tests 65 and 66 now carry
  `compactCivs`, so Test 65 covers Requirement 54. Tests after 83 were renumbered.
- **Checked.** All 227 tests passed. With the default page, the turn's direction and the compacting each turned
  round on purpose, Tests 85, 86, 87 and 213 failed, and Test 209 with them; the code was put back. The release
  build and lint ran without error. crapper found no new function at a CRAP score of 10 or more, dryer no
  duplication. `bash .github/scripts/check-rules.sh` passed.
- **Answers.** The five questions of 12:49:14, in
  [requirements 46 to 54 drafted](#124914-requirements-46-to-54-drafted-on-two-pages-of-options-and-on-civs-that-compact),
  were not answered before the build, so their proposals were built: General every time (1), a greyed button at
  the ends (2), places kept at first (3), both views compact (4), "When the app opens" on Interface (5).
- **Documents.** `TESTS.md`: Tests 84 to 87 and 213, Test 65, and the numbers after 83. `MAINTAINER.md`: the
  settings, the Pool tab, the options. `TERMINOLOGY.md`: options page, compact. `DECISIONS.md`.

#### Not done

- The app was not tried on a phone or an emulator. That each page fits on the screen without scrolling
  (Requirement 49) was not seen and has no test; by the screenshot of the old options, 360 dp wide and 800 dp
  high, both pages fit with room to spare. A page too tall for a small screen would still scroll.
- Which setting is on which page (Requirements 47 and 48) and the radio buttons' place (53) have no test: they are
  in the screen's code, which the tests cannot run.
- mutator was not run; it still cannot here, see 11:01:18 on 2026-12-17.

#### Questions

1. **The five proposals.** They are built as listed under Answers. Should any be otherwise?
2. **The words.** The radio buttons read "Civs of older editions: Keep places / Compact", and the title "Options:
   General". Are these the words wanted?
