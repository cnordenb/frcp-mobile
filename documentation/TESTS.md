# Tests

This project strives to have sensible testing. The goal is not to have 100% test coverage but to have tests which _sufficiently_ ensure the functional completeness, functional correctness, maintainability, and accessibility of Fresh Random Civ Picker for Android. For more guidelines on software quality and accessibility, see [ISO/IEC 25010:2011](https://cdn.standards.iteh.ai/samples/35733/2ca18b477b7845a5b8cae39d6de0c098/ISO-IEC-25010-2011.pdf), [ISO/IEC 25010:2023](https://cdn.standards.iteh.ai/samples/78176/13ff8ea97048443f99318920757df124/ISO-IEC-25010-2023.pdf) and [WCAG 2.2](https://www.w3.org/TR/WCAG22/).

This document lists each test, its purpose, and in which test file it resides. This document is an effort to mitigate redundant tests and ensure test quality. It is intended as an aid in the trouble-shooting of potential false positives.

Test descriptions must remain brief and parameters (eg. Purpose) may not exceed 120 characters. Tests are ordered in order of their execution.

The test report names each test by its number here, such as "Test 15 failed": a test's number is its place in the order
the tests run. So when a test is added, removed or moved, renumber this document to match.

<!--
Each test has an entry of this form, after the table of contents, in the order the tests run:

## Test N

### File residence:
`path/to/test_file`, lines 24-26

### Purpose:
Verify that ... (Req. 3, 4).

### Assertion expectation:
What must hold for the test to pass.

### Origin:
The test of the web version or the desktop app that this test follows, or "The app only."
-->

Each test makes one check (Rule 25), so one test of the web version is often several tests here. A test's Origin names
the test it follows: in the web version's `tests/` folder (repository `frcp_html`), or in this app's tests as they were
before they were split. The number is also the start of the test's name in the code, such as `t017_`.

## Table of contents per category

Functional completeness & correctness tests:

- [Test 1](#test-1): frozen civs are still there
- [Test 2](#test-2): frozen civs keep their ids
- [Test 3](#test-3): every civ has its id frozen
- [Test 4](#test-4): earlier links still open
- [Test 5](#test-5): earlier links open with their edition
- [Test 6](#test-6): earlier links open with their civs off
- [Test 7](#test-7): earlier links open with their draws
- [Test 8](#test-8): a link can name every civ
- [Test 9](#test-9): civ names are single words
- [Test 10](#test-10): edition ids are single words
- [Test 11](#test-11): civ ids run from zero without gaps or repeats
- [Test 12](#test-12): civ names are unique
- [Test 13](#test-13): every civs dlc exists
- [Test 14](#test-14): every dlcs edition exists
- [Test 15](#test-15): edition ids are unique
- [Test 16](#test-16): edition years are unique
- [Test 17](#test-17): editions name only known dlcs
- [Test 18](#test-18): editions name no dlc of anewer edition
- [Test 19](#test-19): every civ has an icon
- [Test 20](#test-20): every civ has ajingle
- [Test 21](#test-21): every legacy civ has alegacy jingle
- [Test 22](#test-22): random has its icon and jingles
- [Test 23](#test-23): civ icons are of randoms size
- [Test 24](#test-24): dlc atlas has acell for every edition look and dlc icon
- [Test 25](#test-25): banner atlas stacks every editions banner
- [Test 26](#test-26): what is not asaved state reads as nothing
- [Test 27](#test-27): saved state keeps only known civs off
- [Test 28](#test-28): saved state drops broken draws empty past rounds and repeats
- [Test 29](#test-29): saved state of empty rounds gets one empty round
- [Test 30](#test-30): saved state of an older edition has the newer civs off
- [Test 31](#test-31): web versions state saves the same
- [Test 32](#test-32): draws are counted out of the pool and afull round starts anew one
- [Test 33](#test-33): trimmed log keeps256 draws
- [Test 34](#test-34): current round longer than the cap stays whole
- [Test 35](#test-35): mersenne twister gives the reference outputs for aseed array
- [Test 36](#test-36): mersenne twisters range of one gives that number
- [Test 37](#test-37): mersenne twister refuses arange turned around
- [Test 38](#test-38): freshness keeps the newest civs out of the next rounds first draws
- [Test 39](#test-39): without freshness around can start with the last civ
- [Test 40](#test-40): with freshness apool of two civs takes turns
- [Test 41](#test-41): next draw stays an even pick when civs join
- [Test 42](#test-42): next draw stays an even pick when civs drop out
- [Test 43](#test-43): next draw stays put when other civs drop out
- [Test 44](#test-44): the most freshness is half the pool in every edition
- [Test 45](#test-45): older desktop preset still has its old civ names
- [Test 46](#test-46): round start presets earlier history makes around without counts
- [Test 47](#test-47): desktop preset saves back byte for byte
- [Test 48](#test-48): saved preset lists this rounds draws of civs that are on
- [Test 49](#test-49): saved preset has no history with freshness off
- [Test 50](#test-50): saved presets history holds the newest civs that could sit out
- [Test 51](#test-51): preset is read to the first empty line without civs of newer editions
- [Test 52](#test-52): presets repeated and unknown draws are passed over
- [Test 53](#test-53): full pool is all set bits
- [Test 54](#test-54): link opens with or without its address
- [Test 55](#test-55): civs of newer editions are left out
- [Test 56](#test-56): text that is not alink opens as nothing
- [Test 57](#test-57): link leaves out the draws of civs that are off
- [Test 58](#test-58): link leaves out the draws when asked
- [Test 59](#test-59): drawn log lists rounds and draws newest first with counts
- [Test 60](#test-60): drawn log row has its civs icon
- [Test 61](#test-61): empty round leaves no gap and preset civs show without counts
- [Test 62](#test-62): remaining log lists civs left alphabetically without civs that are off
- [Test 63](#test-63): counter counts this rounds draws of civs still on
- [Test 64](#test-64): edition total counts civs that are off too
- [Test 65](#test-65): new settings save as the web versions defaults
- [Test 66](#test-66): settings read back as they were saved
- [Test 67](#test-67): setting of the wrong type keeps its default
- [Test 68](#test-68): freshness reads within one and the most
- [Test 69](#test-69): civ tiles to arow read within three and eight
- [Test 70](#test-70): what is not saved settings reads as the defaults
- [Test 71](#test-71): checkbox setting is saved
- [Test 72](#test-72): checkbox setting sounds the button
- [Test 73](#test-73): freshness slider saves its value
- [Test 74](#test-74): freshness sliders right end means the most
- [Test 75](#test-75): pinched civ tiles to arow are saved
- [Test 76](#test-76): turning jingles on plays the current civs
- [Test 77](#test-77): turning jingles off plays the mute sound
- [Test 78](#test-78): turning ui sounds off plays the mute sound
- [Test 79](#test-79): with ui sounds off the buttons are silent
- [Test 80](#test-80): switching legacy jingles plays the jingle in the new style
- [Test 81](#test-81): switching legacy jingles sounds the view for aciv without alegacy one
- [Test 82](#test-82): every ui sound loads ahead
- [Test 83](#test-83): sounds are let go with the view model
- [Test 84](#test-84): options have the general and interface pages
- [Test 85](#test-85): options open on the general page
- [Test 86](#test-86): next page of the options after general is interface
- [Test 87](#test-87): previous page of the options before interface is general
- [Test 88](#test-88): draw after awhole pool starts asecond round in every edition
- [Test 89](#test-89): swipe left shows the civ it then draws
- [Test 90](#test-90): draw from an empty pool says the pool is empty
- [Test 91](#test-91): draw from an empty pool sounds the error
- [Test 92](#test-92): empty pool message goes when the pool changes
- [Test 93](#test-93): draw without arandom source says why
- [Test 94](#test-94): randoms jingle loads ahead
- [Test 95](#test-95): next draws jingle loads ahead
- [Test 96](#test-96): with jingles off adraw sounds the button
- [Test 97](#test-97): with jingles off no jingle loads
- [Test 98](#test-98): civ plays its legacy jingle while legacy jingles are on
- [Test 99](#test-99): undo takes back areset
- [Test 100](#test-100): undo plays the jingle of the civ it goes back to
- [Test 101](#test-101): redone steps are saved
- [Test 102](#test-102): redo after anew draw sounds the error
- [Test 103](#test-103): undo past two hundred steps changes nothing
- [Test 104](#test-104): swipe right shows the civ undo goes back to
- [Test 105](#test-105): swipe right undoes
- [Test 106](#test-106): swipe right shows random before the first draw
- [Test 107](#test-107): swipe right shows nothing with nothing to undo
- [Test 108](#test-108): swipe up shows the civ it swaps in
- [Test 109](#test-109): reroll counts no other draw
- [Test 110](#test-110): rerolled civ can still come up this round
- [Test 111](#test-111): reroll plays the new civs jingle
- [Test 112](#test-112): redo after areroll sounds the error
- [Test 113](#test-113): swipe up shows nothing before adraw
- [Test 114](#test-114): reroll with no other civ sounds the error
- [Test 115](#test-115): swipe down shows nothing before adraw
- [Test 116](#test-116): reset before adraw is silent
- [Test 117](#test-117): swipe down shows random after adraw
- [Test 118](#test-118): swipe down leaves no draws this round
- [Test 119](#test-119): swipe down plays randoms jingle
- [Test 120](#test-120): clearing the log keeps one round
- [Test 121](#test-121): clearing the log clears undo
- [Test 122](#test-122): opening alink says it loaded
- [Test 123](#test-123): previewed link changes nothing before it is confirmed
- [Test 124](#test-124): confirming the preview closes it
- [Test 125](#test-125): confirming the preview loads the link after the past rounds
- [Test 126](#test-126): confirming the preview says the link loaded
- [Test 127](#test-127): link that is not one says so
- [Test 128](#test-128): link that is not one sounds the error
- [Test 129](#test-129): address without alink opens no dialog
- [Test 130](#test-130): opening the app twice starts one new round
- [Test 131](#test-131): opening the app twice draws once on load
- [Test 132](#test-132): draw on load is silent
- [Test 133](#test-133): share link opens at the same edition in another picker
- [Test 134](#test-134): share link opens at the same pool in another picker
- [Test 135](#test-135): open link dialog turns down text that is not alink
- [Test 136](#test-136): text that is not alink sounds the error
- [Test 137](#test-137): text that is not alink leaves the dialog open
- [Test 138](#test-138): open link dialog takes alink without its address
- [Test 139](#test-139): link taken by the dialog closes it
- [Test 140](#test-140): link taken by the dialog loads
- [Test 141](#test-141): preset loads its draws in place of the sessions
- [Test 142](#test-142): loading apreset clears undo
- [Test 143](#test-143): same message again is anew message
- [Test 144](#test-144): file that is not apreset says so by name
- [Test 145](#test-145): file that is not apreset sounds the error
- [Test 146](#test-146): saving apreset asks for afile named with the version and the time
- [Test 147](#test-147): loading apreset asks the screen for afile
- [Test 148](#test-148): editions banner opens its store page
- [Test 149](#test-149): edition without astore page says why
- [Test 150](#test-150): tech tree opens at its start before adraw
- [Test 151](#test-151): tech tree opens at the current civ
- [Test 152](#test-152): opening an outside link closes the menu
- [Test 153](#test-153): outside link is handed to the screen
- [Test 154](#test-154): link no app can open says so
- [Test 155](#test-155): link no app can open sounds the error
- [Test 156](#test-156): toggling aciv sounds the click
- [Test 157](#test-157): disable all turns every civ off
- [Test 158](#test-158): enable all turns on the editions civs
- [Test 159](#test-159): every dlc toggle has civs in its edition
- [Test 160](#test-160): dlc toggle turns only its own civs off
- [Test 161](#test-161): dlc toggle turns its civs on once they are all off
- [Test 162](#test-162): changing the pool clears undo and redo
- [Test 163](#test-163): changing the pool keeps the rounds draws
- [Test 164](#test-164): change that leaves the pool as it was keeps undo
- [Test 165](#test-165): with auto reset achange of the pool starts anew round
- [Test 166](#test-166): turning auto toggle on turns on the editions older civs
- [Test 167](#test-167): turning auto toggle off turns the older civs off
- [Test 168](#test-168): with auto toggle switching edition turns on its older civs
- [Test 169](#test-169): auto reset is saved
- [Test 170](#test-170): round fits awhole number of tiles along an edge
- [Test 171](#test-171): round keeps at least one tile on ashort edge
- [Test 172](#test-172): repeat keeps the tiles at their own size
- [Test 173](#test-173): page is the size page measures it in
- [Test 174](#test-174): strips are the size page measures them in
- [Test 175](#test-175): strips reach from their top to the pages bottom
- [Test 176](#test-176): each strips top rows are the pages own so it meets the page without aseam
- [Test 177](#test-177): each tabs touch box covers its drawn tab
- [Test 178](#test-178): tabs touch boxes run left to right without overlap
- [Test 179](#test-179): gaps between the tabs are see through
- [Test 180](#test-180): page is opaque all along the edges of the tabs content
- [Test 181](#test-181): crop takes in all of the art that shows
- [Test 182](#test-182): art shows at the crops left edge
- [Test 183](#test-183): art shows at the crops right edge
- [Test 184](#test-184): art shows at the crops top edge
- [Test 185](#test-185): art shows at the crops bottom edge
- [Test 186](#test-186): page scales its left margin to the size it is drawn at
- [Test 187](#test-187): page scales its right margin to the size it is drawn at
- [Test 188](#test-188): page scales its top margin to the size it is drawn at
- [Test 189](#test-189): page scales its bottom margin to the size it is drawn at
- [Test 190](#test-190): page scales the tabs top to the size it is drawn at
- [Test 191](#test-191): slider with asingle value keeps its knob at the start
- [Test 192](#test-192): finger on the knob reads its value for every value and width
- [Test 193](#test-193): finger right of the slider reads the maximum
- [Test 194](#test-194): swipe left draws
- [Test 195](#test-195): swipe right undoes
- [Test 196](#test-196): swipe up rerolls
- [Test 197](#test-197): swipe down resets
- [Test 198](#test-198): axis is unsettled while the finger is within the slop
- [Test 199](#test-199): axis settles sideways when the finger went further sideways
- [Test 200](#test-200): axis settles up and down when the finger went further that way
- [Test 201](#test-201): diagonal swipe settles up and down
- [Test 202](#test-202): draw swipe takes the current civ towards the edge fading it out
- [Test 203](#test-203): other swipes fade the current civ in place
- [Test 204](#test-204): at the end of its travel the new civ is in place
- [Test 205](#test-205): lifted swipe glides on from the fingers speed
- [Test 206](#test-206): stopped finger glides for350 milliseconds
- [Test 207](#test-207): fast finger glides for at least80 milliseconds
- [Test 208](#test-208): grid has as many civs to a row as asked
- [Test 209](#test-209): every civ keeps its place in every edition and newer civs leave theirs empty
- [Test 210](#test-210): hidden dlc toggles are toggles the data has
- [Test 211](#test-211): each editions shown dlc toggles fit in three rows of two
- [Test 212](#test-212): pinch keeps the civ tiles to arow within three and eight
- [Test 213](#test-213): compacted civs of an edition leave no place empty
- [Test 214](#test-214): knob sits halfway when the log is scrolled halfway
- [Test 215](#test-215): knob reaches the bottom once the log cannot scroll further
- [Test 216](#test-216): knob stays at the top of alog that does not scroll
- [Test 217](#test-217): dragging the knob down from the top scrolls in proportion
- [Test 218](#test-218): press on the track pages by at least aline

Accessibility tests:

- [Test 219](#test-219): page text has minimum contrast on the parchment
- [Test 220](#test-220): swipe hints have minimum contrast on the parchment
- [Test 221](#test-221): menu items have minimum contrast
- [Test 222](#test-222): pressed menu item has minimum contrast
- [Test 223](#test-223): log lines have minimum contrast
- [Test 224](#test-224): text field text has minimum contrast
- [Test 225](#test-225): status message has minimum contrast

Maintainability tests:

- [Test 226](#test-226): code has no comments
- [Test 227](#test-227): no function is longer than sixty lines

## Test 1

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 27-31

### Purpose:
Prevent a civ that links and saved data refer to from being removed.

### Assertion expectation:
No ID in `civ-ids.json` is at or past the number of civs; the failure names the civs gone.

### Origin:
frcp.net `tests/compat.test.js`, "civ IDs never change, and every civ has its ID frozen"

## Test 2

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 33-37

### Purpose:
Prevent a civ's ID from changing, as links and saved data refer to civs by ID.

### Assertion expectation:
The civs' names in ID order equal the names in `civ-ids.json`.

### Origin:
frcp.net `tests/compat.test.js`, "civ IDs never change, and every civ has its ID frozen"

## Test 3

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 39-43

### Purpose:
Enforce that every civ is listed in the frozen civ IDs.

### Assertion expectation:
No civ has an ID past the end of `civ-ids.json`; the failure names the civs missing.

### Origin:
frcp.net `tests/compat.test.js`, "civ IDs never change, and every civ has its ID frozen"

## Test 4

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 45-49

### Purpose:
Verify that share links written by earlier versions still open.

### Assertion expectation:
`parseShare` returns a link for every entry of `share-links.json`; the failure names the others.

### Origin:
frcp.net `tests/compat.test.js`, "share links written by earlier versions open as they did"

## Test 5

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 51-54

### Purpose:
Verify that earlier share links open with the edition they had.

### Assertion expectation:
Each opened link's edition equals the entry's `edition`; the failure names the entries.

### Origin:
frcp.net `tests/compat.test.js`, "share links written by earlier versions open as they did"

## Test 6

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 56-64

### Purpose:
Verify that earlier share links open with the same civs off.

### Assertion expectation:
The edition's civs each link has off equal the entry's `off`; the failure names the entries.

### Origin:
frcp.net `tests/compat.test.js`, "share links written by earlier versions open as they did"

## Test 7

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 66-69

### Purpose:
Verify that earlier share links open with the same draws.

### Assertion expectation:
Each opened link's draws equal the IDs of the entry's `draws`; the failure names the entries.

### Origin:
frcp.net `tests/compat.test.js`, "share links written by earlier versions open as they did"

## Test 8

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 71-74

### Purpose:
Prevent more civs than link format 1 can name with one character a draw.

### Assertion expectation:
The number of civs is at most 64, the length of `B64`.

### Origin:
frcp.net `tests/compat.test.js`, "a share link can name every civ"

## Test 9

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 76-80

### Purpose:
Enforce single-word civ names, as preset files split their lines on spaces.

### Assertion expectation:
No civ's name has white space or ends in a colon; the failure names the civs.

### Origin:
frcp.net `tests/compat.test.js`, "civ names and edition IDs are single words"

## Test 10

### File residence:
`app/src/test/java/net/frcp/app/logic/CompatTest.kt`, lines 82-85

### Purpose:
Enforce single-word edition IDs, as preset files split their lines on spaces.

### Assertion expectation:
No edition ID has white space; the failure names the editions.

### Origin:
frcp.net `tests/compat.test.js`, "civ names and edition IDs are single words"

## Test 11

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 19-22

### Purpose:
Verify that `data.json` numbers its civs from 0 without gaps or repeats.

### Assertion expectation:
The civ IDs, sorted, equal 0 to the number of civs less one.

### Origin:
frcp.net `tests/data.test.js`, "civ IDs run from 0 with no gaps or repeats"

## Test 12

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 24-27

### Purpose:
Verify that no two civs in `data.json` share a name.

### Assertion expectation:
The number of distinct civ names equals the number of civs.

### Origin:
frcp.net `tests/data.test.js`, "civ names are unique"

## Test 13

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 29-32

### Purpose:
Verify that every civ's DLC is listed in `data.json`.

### Assertion expectation:
No civ names a DLC that is not among the DLCs; the failure names civ and DLC.

### Origin:
frcp.net `tests/data.test.js`, "every civ's DLC and every DLC's edition exist"

## Test 14

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 34-37

### Purpose:
Verify that every DLC's edition is listed in `data.json`.

### Assertion expectation:
No DLC names an edition that is not among the editions; the failure names DLC and edition.

### Origin:
frcp.net `tests/data.test.js`, "every civ's DLC and every DLC's edition exist"

## Test 15

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 39-42

### Purpose:
Verify that no two editions share an ID.

### Assertion expectation:
The number of distinct edition IDs equals the number of editions.

### Origin:
frcp.net `tests/data.test.js`, "editions have unique IDs and years"

## Test 16

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 44-47

### Purpose:
Verify that no two editions share a year, as an edition's civs go by year.

### Assertion expectation:
The number of distinct edition years equals the number of editions.

### Origin:
frcp.net `tests/data.test.js`, "editions have unique IDs and years"

## Test 17

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 49-53

### Purpose:
Verify that each edition's DLC toggles and older DLCs are DLCs that exist.

### Assertion expectation:
No edition names an unknown DLC; the failure names edition and DLC.

### Origin:
frcp.net `tests/data.test.js`, "each edition's DLC toggles and older DLCs are DLCs it has"

## Test 18

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 55-62

### Purpose:
Verify that no edition names a DLC of a newer edition.

### Assertion expectation:
No DLC an edition names belongs to an edition of a later year; the failure names both.

### Origin:
frcp.net `tests/data.test.js`, "each edition's DLC toggles and older DLCs are DLCs it has"

## Test 19

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 64-67

### Purpose:
Verify that every civ has its icon among the assets.

### Assertion expectation:
`images/civ/<civ>.png` is a file for every civ; the failure names the civs without.

### Origin:
frcp.net `tests/data.test.js`, "every civ has an icon and a jingle, and a legacy jingle"

## Test 20

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 69-72

### Purpose:
Verify that every civ has its jingle among the assets.

### Assertion expectation:
`sounds/civ/<civ>.webm` is a file for every civ; the failure names the civs without.

### Origin:
frcp.net `tests/data.test.js`, "every civ has an icon and a jingle, and a legacy jingle"

## Test 21

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 74-77

### Purpose:
Verify that every civ of an edition with legacy jingles has one.

### Assertion expectation:
`sounds/civ/legacy/<civ>.webm` is a file for every such civ; the failure names the civs without.

### Origin:
frcp.net `tests/data.test.js`, "every civ has an icon and a jingle, and a legacy jingle"

## Test 22

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 79-83

### Purpose:
Verify that random has its icon, its jingle and its legacy jingle.

### Assertion expectation:
`images/civ/random.webp` and both `random.webm` files exist; the failure names those missing.

### Origin:
frcp.net `tests/data.test.js`, "every civ has an icon and a jingle, and a legacy jingle"

## Test 23

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 85-89

### Purpose:
Verify that the civ icons are all of one size, the size of random's icon.

### Assertion expectation:
Every civ's PNG has the width and height of `random.webp`; the failure names the others.

### Origin:
The app only; in place of frcp.net `tests/data.test.js`, "the civ icon atlas has a cell for every civ".

## Test 24

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 91-96

### Purpose:
Verify that the DLC icon atlas has a cell for every icon in it.

### Assertion expectation:
The atlas is 6 cells of 128 wide, with rows for 3 looks an edition and every DLC icon.

### Origin:
frcp.net `tests/data.test.js`, "the DLC icon atlas has cells for every edition's three looks"

## Test 25

### File residence:
`app/src/test/java/net/frcp/app/logic/DataTest.kt`, lines 98-101

### Purpose:
Verify that the banner atlas holds one banner for every edition.

### Assertion expectation:
The atlas is 128 wide and 93 high for each edition.

### Origin:
frcp.net `tests/data.test.js`, "the banner atlas stacks every edition's banner"

## Test 26

### File residence:
`app/src/test/java/net/frcp/app/logic/StateTest.kt`, lines 26-32

### Purpose:
Verify that text that is not a saved state reads as nothing.

### Assertion expectation:
`parseState` is null for null, broken JSON, other JSON and unknown editions; failure lists others.

### Origin:
frcp.net `tests/state.test.js`, "anything that isn't a saved state reads as nothing"

## Test 27

### File residence:
`app/src/test/java/net/frcp/app/logic/StateTest.kt`, lines 34-37

### Purpose:
Verify that a saved state keeps only the IDs of known civs among those off.

### Assertion expectation:
Of `[1,-1,999,2.5,"3",null]` only civ 1 is off.

### Origin:
frcp.net `tests/state.test.js`, "a saved state keeps only the parts that make sense"

## Test 28

### File residence:
`app/src/test/java/net/frcp/app/logic/StateTest.kt`, lines 39-42

### Purpose:
Verify that a saved state's log loses broken draws, empty past rounds and repeats.

### Assertion expectation:
The log read is one round of civ 10 and a current round of civs 13 and 14.

### Origin:
frcp.net `tests/state.test.js`, "a saved state keeps only the parts that make sense"

## Test 29

### File residence:
`app/src/test/java/net/frcp/app/logic/StateTest.kt`, lines 44-47

### Purpose:
Verify that a saved state of only empty rounds keeps one of them.

### Assertion expectation:
A log of `[[],[]]` reads as one empty round.

### Origin:
frcp.net `tests/state.test.js`, "a saved state with no log gets an empty round"

## Test 30

### File residence:
`app/src/test/java/net/frcp/app/logic/StateTest.kt`, lines 49-53

### Purpose:
Verify that a saved state of an older edition has the newer civs off.

### Assertion expectation:
A state of AOK with nothing disabled reads with exactly the civs not in AOK off.

### Origin:
frcp.net `tests/state.test.js`, "a saved state of an older edition has the newer civs off"

## Test 31

### File residence:
`app/src/test/java/net/frcp/app/logic/StateTest.kt`, lines 55-58

### Purpose:
Verify that a state the web version saved is saved again as the same text.

### Assertion expectation:
`serialiseState(parseState(text))` equals the text, character for character.

### Origin:
The app only.

## Test 32

### File residence:
`app/src/test/java/net/frcp/app/logic/StateTest.kt`, lines 60-68

### Purpose:
Verify that draws are counted out of the pool, and a draw after a full round starts a new one.

### Assertion expectation:
In a pool of two: Celts 1/2 and Britons 2/2, then a new round of Britons 1/2.

### Origin:
frcp.net `tests/state.test.js`, "a draw is counted out of the pool"

## Test 33

### File residence:
`app/src/test/java/net/frcp/app/logic/StateTest.kt`, lines 70-73

### Purpose:
Verify that the log keeps no more than its newest 256 draws.

### Assertion expectation:
Six full rounds hold 256 draws after `trimLog`.

### Origin:
frcp.net `tests/state.test.js`, "the log keeps its newest 256 draws"

## Test 34

### File residence:
`app/src/test/java/net/frcp/app/logic/StateTest.kt`, lines 75-81

### Purpose:
Verify that a current round longer than the cap is never trimmed.

### Assertion expectation:
A log of one round of 300 draws still has 300 after `trimLog`.

### Origin:
frcp.net `tests/state.test.js`, "the log keeps its newest 256 draws"

## Test 35

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 66-71

### Purpose:
Verify that the Mersenne Twister matches mt19937ar.c for a seed array.

### Assertion expectation:
Seeded with 0x123, 0x234, 0x345, 0x456, the first five outputs are the reference's.

### Origin:
frcp.net `tests/draw.test.js`, "the Mersenne Twister gives the reference outputs"

## Test 36

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 73-76

### Purpose:
Verify that a range of one number gives that number.

### Assertion expectation:
`int(4, 4)` is 4.

### Origin:
frcp.net `tests/draw.test.js`, "the Mersenne Twister's integers stay in range"

## Test 37

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 78-81

### Purpose:
Verify that a range with its ends turned around is refused.

### Assertion expectation:
`int(5, 4)` throws an `IllegalArgumentException`.

### Origin:
frcp.net `tests/draw.test.js`, "the Mersenne Twister's integers stay in range"

## Test 38

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 83-86

### Purpose:
Verify that continuous freshness keeps the newest civs out of the next round's first draws.

### Assertion expectation:
For freshness 1, 5 and the most, no early draw of 29 rounds repeats a civ still sitting out.

### Origin:
frcp.net `tests/draw.test.js`, "continuous freshness keeps the newest civs out"

## Test 39

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 88-92

### Purpose:
Verify that without continuous freshness a round can start with the civ the last one ended on.

### Assertion expectation:
In 400 draws from two civs, some civ comes up twice in a row.

### Origin:
frcp.net `tests/draw.test.js`, "without continuous freshness, a round can start with the civ"

## Test 40

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 94-98

### Purpose:
Verify that with continuous freshness a pool of two civs takes turns.

### Assertion expectation:
In 400 draws from two civs, no civ comes up twice in a row.

### Origin:
frcp.net `tests/draw.test.js`, "with continuous freshness, a pool of two civs takes turns"

## Test 41

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 100-103

### Purpose:
Verify that the next draw stays an even pick when civs join.

### Assertion expectation:
The chi-square of 30000 picks over civs 0 to 14 is under its 0.999 limit.

### Origin:
frcp.net `tests/draw.test.js`, "the next draw stays an even pick when civs join"

## Test 42

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 105-108

### Purpose:
Verify that the next draw stays an even pick when civs drop out.

### Assertion expectation:
The chi-square of 20000 picks over civs 0 to 9 is under its 0.999 limit.

### Origin:
frcp.net `tests/draw.test.js`, "the next draw stays an even pick when civs drop out"

## Test 43

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 110-113

### Purpose:
Prevent the next draw from changing, and its jingle loading again, when other civs drop out.

### Assertion expectation:
In 200 runs, the pick from 20 civs is the same after half of the other civs are taken out.

### Origin:
frcp.net `tests/draw.test.js`, "the next draw stays put while it can"

## Test 44

### File residence:
`app/src/test/java/net/frcp/app/logic/DrawTest.kt`, lines 115-119

### Purpose:
Verify that the most freshness follows the pool's size.

### Assertion expectation:
For every edition's full pool, `freshLimit` at `FRESH_MOST` is half the pool, rounded down.

### Origin:
The app's former `SettingsTest`, "the freshness slider's right end means the most, which follows the pool's…"

## Test 45

### File residence:
`app/src/test/java/net/frcp/app/logic/PresetTest.kt`, lines 33-37

### Purpose:
Enforce that the older preset fixture keeps the civ names since renamed.

### Assertion expectation:
`desktop-v1.3.2.txt` contains "Incas 1" and "Mayans 1".

### Origin:
frcp.net `tests/preset.test.js`, "a preset from an older desktop app loads"

## Test 46

### File residence:
`app/src/test/java/net/frcp/app/logic/PresetTest.kt`, lines 39-46

### Purpose:
Verify that a preset's freshness history from before the round loads as an earlier round.

### Assertion expectation:
Huns, Franks and Teutons make a round without counts before Celts 1 and Mongols 2.

### Origin:
frcp.net `tests/preset.test.js`, "a desktop preset loads and saves back byte for byte"

## Test 47

### File residence:
`app/src/test/java/net/frcp/app/logic/PresetTest.kt`, lines 48-52

### Purpose:
Verify that a loaded desktop preset is saved again byte for byte.

### Assertion expectation:
`presetText` of the state loaded from `round-start.txt` equals the file's text.

### Origin:
frcp.net `tests/preset.test.js`, "a desktop preset loads and saves back byte for byte"

## Test 48

### File residence:
`app/src/test/java/net/frcp/app/logic/PresetTest.kt`, lines 54-57

### Purpose:
Verify that a saved preset lists this round's draws of civs that are on.

### Assertion expectation:
DrawnCivs is Huns and Franks; Celts, drawn but off, is left out.

### Origin:
frcp.net `tests/preset.test.js`, "a saved preset lists every civ in ID order"

## Test 49

### File residence:
`app/src/test/java/net/frcp/app/logic/PresetTest.kt`, lines 59-62

### Purpose:
Verify that a preset saved with continuous freshness off has no history.

### Assertion expectation:
The text has no ContfreshCivArray section.

### Origin:
frcp.net `tests/preset.test.js`, "a saved preset lists every civ in ID order"

## Test 50

### File residence:
`app/src/test/java/net/frcp/app/logic/PresetTest.kt`, lines 64-71

### Purpose:
Verify that a saved preset's history holds as many of the newest civs as could sit out, oldest first.

### Assertion expectation:
ContfreshCivArray is half the pool: the newest of the last round, then Celts and Franks.

### Origin:
frcp.net `tests/preset.test.js`, "a saved preset's freshness history holds as many of the newest civs"

## Test 51

### File residence:
`app/src/test/java/net/frcp/app/logic/PresetTest.kt`, lines 73-76

### Purpose:
Verify that a preset is read to its first empty line, without draws of civs its edition lacks.

### Assertion expectation:
The log is Britons 1/30: Wu is not in HD, and Franks is past the empty line.

### Origin:
frcp.net `tests/preset.test.js`, "a preset is read from the default edition with every civ on"

## Test 52

### File residence:
`app/src/test/java/net/frcp/app/logic/PresetTest.kt`, lines 78-82

### Purpose:
Verify that repeated and unknown draws in a preset are passed over.

### Assertion expectation:
Celts, Nonsense, Celts, Franks loads as Celts 1 and Franks 2.

### Origin:
frcp.net `tests/preset.test.js`, "a preset with an unknown edition keeps the default one"

## Test 53

### File residence:
`app/src/test/java/net/frcp/app/logic/ShareTest.kt`, lines 54-58

### Purpose:
Verify that a full pool is written as all set bits.

### Assertion expectation:
For each edition with every civ, the link is the address, 1, the edition and only `_`.

### Origin:
frcp.net `tests/share.test.js`, "a full pool is all set bits, and draws follow a dot"

## Test 54

### File residence:
`app/src/test/java/net/frcp/app/logic/ShareTest.kt`, lines 60-69

### Purpose:
Verify that a link opens with or without its address.

### Assertion expectation:
Six forms of one link, one with a %31 escape, open the same; the failure lists the others.

### Origin:
frcp.net `tests/share.test.js`, "a link opens with or without its address"

## Test 55

### File residence:
`app/src/test/java/net/frcp/app/logic/ShareTest.kt`, lines 71-75

### Purpose:
Verify that a link leaves out the civs of editions newer than its own.

### Assertion expectation:
For every edition, an all-bits link opens with exactly that edition's civs on.

### Origin:
frcp.net `tests/share.test.js`, "the civs of newer editions are left out"

## Test 56

### File residence:
`app/src/test/java/net/frcp/app/logic/ShareTest.kt`, lines 77-80

### Purpose:
Verify that text that is not a link opens as nothing.

### Assertion expectation:
`parseShare` is null for 21 broken links; the failure lists those it opened.

### Origin:
frcp.net `tests/share.test.js`, "text that isn't a link opens as nothing"

## Test 57

### File residence:
`app/src/test/java/net/frcp/app/logic/ShareTest.kt`, lines 82-85

### Purpose:
Verify that a link leaves out the draws of civs that are off.

### Assertion expectation:
With Wu off, a round of Celts, Wu, Franks is shared as Celts and Franks.

### Origin:
frcp.net `tests/share.test.js`, "a link leaves out the draws of civs that are off"

## Test 58

### File residence:
`app/src/test/java/net/frcp/app/logic/ShareTest.kt`, lines 87-90

### Purpose:
Verify that a link has no draws when shared without them.

### Assertion expectation:
`shareCode(s, false)` opens with an empty list of draws.

### Origin:
frcp.net `tests/share.test.js`, "a link leaves out the draws of civs that are off"

## Test 59

### File residence:
`app/src/test/java/net/frcp/app/picker/PickerViewTest.kt`, lines 27-31

### Purpose:
Verify that the drawn log lists rounds newest first, each round's draws newest first with counts.

### Assertion expectation:
Two rounds read `Franks (1/56)`, then `Celts (2/56)` and `Huns (1/56)`.

### Origin:
The app's former `PickerViewTest`, "the drawn log lists the rounds newest first, and each round's draws newe…"

## Test 60

### File residence:
`app/src/test/java/net/frcp/app/picker/PickerViewTest.kt`, lines 33-37

### Purpose:
Verify that a row of the drawn log carries its civ's icon.

### Assertion expectation:
The newest row's icon is the path of Franks's PNG in `images/civ/`.

### Origin:
The app's former `PickerViewTest`, "the drawn log lists the rounds newest first, and each round's draws newe…"

## Test 61

### File residence:
`app/src/test/java/net/frcp/app/picker/PickerViewTest.kt`, lines 39-43

### Purpose:
Verify that a round without draws leaves no gap and a preset's earlier civs show without counts.

### Assertion expectation:
A log of two countless draws and an empty round reads as one round, `Celts` and `Huns`.

### Origin:
The app's former `PickerViewTest`, "a round with no draws yet leaves no gap, and a preset's earlier civs sho…"

## Test 62

### File residence:
`app/src/test/java/net/frcp/app/picker/PickerViewTest.kt`, lines 45-51

### Purpose:
Verify that the remaining log lists the civs left this round alphabetically, without civs that are off.

### Assertion expectation:
In AOK with Celts off and Britons drawn, the rows are the other AOK civs' names, sorted.

### Origin:
The app's former `PickerViewTest`, "the remaining log lists the civs left this round in alphabetical order,…"

## Test 63

### File residence:
`app/src/test/java/net/frcp/app/picker/PickerViewTest.kt`, lines 53-56

### Purpose:
Verify that the counter counts only this round's draws of civs that are still on.

### Assertion expectation:
With Huns and Celts drawn and Celts off, `drawn` is 1.

### Origin:
The app's former `PickerViewTest`, "the counter counts this round's draws of civs still on, out of the pool"

## Test 64

### File residence:
`app/src/test/java/net/frcp/app/picker/PickerViewTest.kt`, lines 58-61

### Purpose:
Verify that the edition's total counts every civ of the edition, on or off.

### Assertion expectation:
With Celts off, `editionTotal` equals the number of civs.

### Origin:
The app's former `PickerViewTest`, "the counter counts this round's draws of civs still on, out of the pool"

## Test 65

### File residence:
`app/src/test/java/net/frcp/app/picker/SettingsTest.kt`, lines 16-19

### Purpose:
Verify that new settings are the web version's defaults and save in its format.

### Assertion expectation:
`Settings().toJson()` equals the web version's defaults as JSON, less its web-only ones, with the app's own three.

### Origin:
The app's former `SettingsTest`, "new settings are the web version's defaults, and save as it does"

## Test 66

### File residence:
`app/src/test/java/net/frcp/app/picker/SettingsTest.kt`, lines 21-30

### Purpose:
Verify that settings read back as they were saved.

### Assertion expectation:
Settings with every value changed from its default equal `parse` of their own JSON.

### Origin:
The app's former `SettingsTest`, "settings read back as they were saved"

## Test 67

### File residence:
`app/src/test/java/net/frcp/app/picker/SettingsTest.kt`, lines 32-36

### Purpose:
Verify that a setting that is missing or of the wrong type keeps its default.

### Assertion expectation:
JSON with strings, 0, null, a list and an object for settings reads as the default settings.

### Origin:
The app's former `SettingsTest`, "a setting that's missing or of the wrong type keeps its default"

## Test 68

### File residence:
`app/src/test/java/net/frcp/app/picker/SettingsTest.kt`, lines 38-43

### Purpose:
Verify that a saved freshness below 1 or not whole reads as 1, and above the most as the most.

### Assertion expectation:
7, 1, 0, -3, 2.5, 1000 and 5000 read as 7, 1, 1, 1, 1, 1000 and 1000.

### Origin:
The app's former `SettingsTest`, "freshness below 1 or not whole reads as 1, and above the most as the most"

## Test 69

### File residence:
`app/src/test/java/net/frcp/app/picker/SettingsTest.kt`, lines 45-50

### Purpose:
Verify that a saved number of civ tiles to a row reads within 3 and 8, and one not whole as the default.

### Assertion expectation:
6, 3, 8, 0, 2, 9, 4.5 and "7" read as 6, 3, 8, 3, 3, 8, 5 and 5.

### Origin:
The app only.

## Test 70

### File residence:
`app/src/test/java/net/frcp/app/picker/SettingsTest.kt`, lines 52-56

### Purpose:
Verify that anything that is not saved settings reads as the defaults.

### Assertion expectation:
null, empty text, text that is not JSON, a list, a number, null and a string all read as defaults.

### Origin:
The app's former `SettingsTest`, "anything that isn't saved settings reads as the defaults"

## Test 71

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 34-37

### Purpose:
Verify that a toggled checkbox setting is saved.

### Assertion expectation:
After `toggleSetting` on `showName`, the stored settings read `showName` false.

### Origin:
The app's former `SettingsTest`, "a checkbox setting changes and is saved"

## Test 72

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 39-42

### Purpose:
Verify that toggling a checkbox setting sounds the button.

### Assertion expectation:
The last sound played is `button_sound`.

### Origin:
The app's former `SettingsTest`, "a checkbox setting changes and is saved"

## Test 73

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 44-49

### Purpose:
Verify that the freshness slider saves its value.

### Assertion expectation:
After `setFreshN(5, 28)`, the stored `freshN` is 5.

### Origin:
The app's former `SettingsTest`, "the freshness slider's right end means the most, which follows the pool's…"

## Test 74

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 51-57

### Purpose:
Verify that the freshness slider's right end means the most.

### Assertion expectation:
After `setFreshN(28, 28)`, the stored `freshN` is `FRESH_MOST`.

### Origin:
The app's former `SettingsTest`, "the freshness slider's right end means the most, which follows the pool's…"

## Test 75

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 59-64

### Purpose:
Verify that the number of civ tiles to a row set by a pinch is saved (Req. 35).

### Assertion expectation:
After `setTilesARow(6)`, the saved settings' `tilesARow` is 6.

### Origin:
The app only.

## Test 76

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 66-72

### Purpose:
Verify that turning jingles on plays the current civ's jingle.

### Assertion expectation:
After a draw with jingles off, `setJingles(true)` plays the drawn civ's jingle.

### Origin:
The app's former `SettingsTest`, "turning jingles on plays the current civ's, and turning them off plays the…"

## Test 77

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 74-77

### Purpose:
Verify that turning jingles off plays the mute sound.

### Assertion expectation:
After `setJingles(false)`, the last sound played is `mute`.

### Origin:
The app's former `SettingsTest`, "turning jingles on plays the current civ's, and turning them off plays the…"

## Test 78

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 79-84

### Purpose:
Verify that turning UI sounds off plays the mute sound.

### Assertion expectation:
After `setUiSounds(false)`, the last sound played is `mute`.

### Origin:
The app's former `SettingsTest`, "with UI sounds off, the buttons are silent"

## Test 79

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 86-95

### Purpose:
Verify that with UI sounds off, the buttons are silent.

### Assertion expectation:
A civ toggle, a tab change and an undo with nothing to undo play no further sound.

### Origin:
The app's former `SettingsTest`, "with UI sounds off, the buttons are silent"

## Test 80

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 97-100

### Purpose:
Verify that switching legacy jingles off plays the current civ's jingle in the new style.

### Assertion expectation:
With Britons drawn, `setLegacyJingles(false)` plays `sounds/civ/britons.webm`.

### Origin:
The app's former `SettingsTest`, "switching legacy jingles plays the civ's jingle in the new style, or the v…"

## Test 81

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 102-105

### Purpose:
Verify that switching legacy jingles sounds the view for a civ without a legacy jingle.

### Assertion expectation:
With Wu drawn, `setLegacyJingles(false)` plays `view_sound`.

### Origin:
The app's former `SettingsTest`, "switching legacy jingles plays the civ's jingle in the new style, or the v…"

## Test 82

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 107-111

### Purpose:
Verify that every UI sound loads ahead when the view model is made.

### Assertion expectation:
No `UiSound` is missing from the sounds loaded.

### Origin:
The app's former `SettingsTest`, "every UI sound loads ahead, and the sounds are let go with the view model"

## Test 83

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 113-118

### Purpose:
Verify that the sounds are let go with the view model.

### Assertion expectation:
After the `ViewModelStore` holding the view model is cleared, `released` is true.

### Origin:
The app's former `SettingsTest`, "every UI sound loads ahead, and the sounds are let go with the view model"

## Test 84

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 120-123

### Purpose:
Verify that the options have two pages, General and Interface (Req. 46).

### Assertion expectation:
`OptionsPage.entries` are named General and Interface, in that order.

### Origin:
Requirement 46

## Test 85

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 125-130

### Purpose:
Verify that the options open on the General page (Req. 50).

### Assertion expectation:
After `openOptions()`, the dialog is `Dialog.Options(General)`.

### Origin:
Requirement 50

## Test 86

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 132-138

### Purpose:
Verify that the options' next page after General is Interface (Req. 51).

### Assertion expectation:
After `openOptions()` and `turnOptionsPage(1)`, the dialog is `Dialog.Options(Interface)`.

### Origin:
Requirement 51

## Test 87

### File residence:
`app/src/test/java/net/frcp/app/picker/VmSettingsActionsTest.kt`, lines 140-146

### Purpose:
Verify that the options' previous page before Interface is General (Req. 51).

### Assertion expectation:
After `openOptions(Interface)` and `turnOptionsPage(-1)`, the dialog is `Dialog.Options(General)`.

### Origin:
Requirement 51

## Test 88

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/DrawingTest.kt`, lines 31-34

### Purpose:
Verify that the draw after a whole pool starts a new round, in every edition.

### Assertion expectation:
After one draw more than the pool holds, every edition's log has 2 rounds.

### Origin:
The app's former `DrawingTest`, "drawing a whole pool draws every civ once, in every edition, and the next d…"

## Test 89

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/DrawingTest.kt`, lines 36-47

### Purpose:
Verify that a swipe left shows the civ it then draws.

### Assertion expectation:
Over two pools of swipes, `swipeCell(Draw)` before each equals the current civ after it.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following the fi…"

## Test 90

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/DrawingTest.kt`, lines 49-52

### Purpose:
Verify that a draw from an empty pool says so.

### Assertion expectation:
The view's `flash` is `Empty pool!`.

### Origin:
The app's former `DrawingTest`, "an empty pool draws nothing, says so and sounds the error, until the pool c…"

## Test 91

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/DrawingTest.kt`, lines 54-57

### Purpose:
Verify that a draw from an empty pool sounds the error.

### Assertion expectation:
The last sound played is `error_sound`.

### Origin:
The app's former `DrawingTest`, "an empty pool draws nothing, says so and sounds the error, until the pool c…"

## Test 92

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/DrawingTest.kt`, lines 59-64

### Purpose:
Verify that the empty pool message goes when the pool changes.

### Assertion expectation:
After Celts is toggled on, the view's `flash` is null.

### Origin:
The app's former `DrawingTest`, "an empty pool draws nothing, says so and sounds the error, until the pool c…"

## Test 93

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/DrawingTest.kt`, lines 66-69

### Purpose:
Verify that a draw without a random source says why nothing is drawn.

### Assertion expectation:
With no random source, the view's `flash` is `No random source`.

### Origin:
The app's former `DrawingTest`, "without a random source, nothing is drawn and the screen says why"

## Test 94

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmDrawSoundTest.kt`, lines 22-25

### Purpose:
Verify that random's jingle loads ahead.

### Assertion expectation:
A new view model has loaded `sounds/civ/legacy/random.webm`.

### Origin:
The app's former `DrawingTest`, "the next draw's jingle and random's load ahead, and a draw plays the one lo…"

## Test 95

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmDrawSoundTest.kt`, lines 27-37

### Purpose:
Verify that the next draw's jingle loads ahead.

### Assertion expectation:
Before each of 10 draws, the jingle of the civ `swipeCell(Draw)` shows is among the loaded.

### Origin:
The app's former `DrawingTest`, "the next draw's jingle and random's load ahead, and a draw plays the one lo…"

## Test 96

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmDrawSoundTest.kt`, lines 39-42

### Purpose:
Verify that with jingles off, a draw sounds the button.

### Assertion expectation:
The last sound played is `button_sound`.

### Origin:
The app's former `DrawingTest`, "with jingles off, a draw sounds the button and no jingle loads"

## Test 97

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmDrawSoundTest.kt`, lines 44-48

### Purpose:
Prevent jingles from loading while they are off.

### Assertion expectation:
After a draw with jingles off, no loaded sound is under `sounds/civ/`.

### Origin:
The app's former `DrawingTest`, "with jingles off, a draw sounds the button and no jingle loads"

## Test 98

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmDrawSoundTest.kt`, lines 50-53

### Purpose:
Verify that a civ with a legacy jingle plays it while legacy jingles are on.

### Assertion expectation:
Drawing Britons plays `sounds/civ/legacy/britons.webm`.

### Origin:
The app's former `DrawingTest`, "a civ plays its legacy jingle while legacy jingles are on, and its new one…"

## Test 99

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmUndoTest.kt`, lines 32-39

### Purpose:
Verify that undo takes back a reset.

### Assertion expectation:
After 3 draws, a reset and an undo, the round is the 3 draws again.

### Origin:
The app's former `DrawingTest`, "undo takes back draws and resets one at a time, and redo brings them back"

## Test 100

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmUndoTest.kt`, lines 41-47

### Purpose:
Verify that undo plays the jingle of the civ it goes back to.

### Assertion expectation:
After 3 draws and an undo, the last sound is the second civ's jingle.

### Origin:
The app's former `DrawingTest`, "undo takes back draws and resets one at a time, and redo brings them back"

## Test 101

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmUndoTest.kt`, lines 49-53

### Purpose:
Verify that the state redo brings back is saved.

### Assertion expectation:
The saved log is the round of 3 draws followed by an empty round.

### Origin:
The app's former `DrawingTest`, "undo takes back draws and resets one at a time, and redo brings them back"

## Test 102

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmUndoTest.kt`, lines 55-60

### Purpose:
Verify that a new draw clears what redo would bring back.

### Assertion expectation:
After an undo and a new draw, redo plays `error_sound`.

### Origin:
The app's former `DrawingTest`, "a new draw clears what redo would bring back"

## Test 103

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmUndoTest.kt`, lines 62-65

### Purpose:
Prevent an undo past the 200 kept steps from changing the log.

### Assertion expectation:
After 210 draws and 201 undos, the log still holds 10 draws.

### Origin:
The app's former `DrawingTest`, "undo goes back up to 200 steps"

## Test 104

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmUndoTest.kt`, lines 67-71

### Purpose:
Verify that a swipe right shows the civ undo goes back to.

### Assertion expectation:
After 2 draws, `swipeCell(Undo)` is the first civ drawn.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following the fi…"

## Test 105

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmUndoTest.kt`, lines 73-79

### Purpose:
Verify that a swipe right undoes.

### Assertion expectation:
After 2 draws and `swipe(Undo)`, the current civ is the first civ drawn.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following the fi…"

## Test 106

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmUndoTest.kt`, lines 81-85

### Purpose:
Verify that a swipe right shows random when undo goes back to before the first draw.

### Assertion expectation:
After 1 draw, `swipeCell(Undo)` is `randomCell`.

### Origin:
The app's former `DrawingTest`, "a swipe right shows the civ undo goes back to, and random before the first…"

## Test 107

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmUndoTest.kt`, lines 87-90

### Purpose:
Verify that a swipe right shows nothing when nothing is left to undo.

### Assertion expectation:
On a new picker, `swipeCell(Undo)` is null.

### Origin:
The app's former `DrawingTest`, "a swipe right shows the civ undo goes back to, and random before the first…"

## Test 108

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmRerollTest.kt`, lines 39-45

### Purpose:
Verify that a swipe up shows the civ the re-roll swaps in.

### Assertion expectation:
After 3 draws, `swipeCell(Reroll)` equals the current civ after `swipe(Reroll)`.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following the fi…"

## Test 109

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmRerollTest.kt`, lines 47-51

### Purpose:
Prevent a re-roll from counting another draw.

### Assertion expectation:
The last draw's count `k` is the same before and after the re-roll.

### Origin:
The app's former `DrawingTest`, "a swipe up swaps the civ it shows for the current one, without counting ano…"

## Test 110

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmRerollTest.kt`, lines 53-57

### Purpose:
Verify that the civ a re-roll swaps out can still come up this round.

### Assertion expectation:
The swapped-out civ is in the view's `remaining`.

### Origin:
The app's former `DrawingTest`, "a swipe up swaps the civ it shows for the current one, without counting ano…"

## Test 111

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmRerollTest.kt`, lines 59-63

### Purpose:
Verify that a re-roll plays the jingle of the civ it swaps in.

### Assertion expectation:
The last sound played is the current civ's jingle.

### Origin:
The app's former `DrawingTest`, "a swipe up swaps the civ it shows for the current one, without counting ano…"

## Test 112

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmRerollTest.kt`, lines 65-70

### Purpose:
Verify that a re-roll clears redo, which would otherwise undo it.

### Assertion expectation:
After an undo and a re-roll, redo plays `error_sound`.

### Origin:
The app's former `DrawingTest`, "a re-roll clears redo, which would otherwise undo it"

## Test 113

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmRerollTest.kt`, lines 72-75

### Purpose:
Verify that a swipe up shows nothing before the round's first draw.

### Assertion expectation:
On a new picker, `swipeCell(Reroll)` is null.

### Origin:
The app's former `DrawingTest`, "a re-roll needs a draw to swap and another civ to swap in"

## Test 114

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmRerollTest.kt`, lines 77-80

### Purpose:
Verify that a re-roll with no other civ to swap in sounds the error.

### Assertion expectation:
With a pool of Celts alone, drawn, `reroll` plays `error_sound`.

### Origin:
The app's former `DrawingTest`, "a re-roll needs a draw to swap and another civ to swap in"

## Test 115

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmResetTest.kt`, lines 23-26

### Purpose:
Verify that a swipe down shows nothing on a round with no draws.

### Assertion expectation:
On a new picker, `swipeCell(Reset)` is null.

### Origin:
The app's former `DrawingTest`, "a swipe down closes the round with random's jingle, and does nothing on a r…"

## Test 116

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmResetTest.kt`, lines 28-31

### Purpose:
Prevent a reset of a round with no draws from making a sound.

### Assertion expectation:
On a new picker, no sound has played after `reset`.

### Origin:
The app's former `DrawingTest`, "a swipe down closes the round with random's jingle, and does nothing on a r…"

## Test 117

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmResetTest.kt`, lines 33-37

### Purpose:
Verify that a swipe down shows random once the round has a draw.

### Assertion expectation:
After 1 draw, `swipeCell(Reset)` is `randomCell`.

### Origin:
The app's former `DrawingTest`, "a swipe down closes the round with random's jingle, and does nothing on a r…"

## Test 118

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmResetTest.kt`, lines 39-42

### Purpose:
Verify that a swipe down leaves the round without draws.

### Assertion expectation:
After 1 draw and `swipe(Reset)`, the view's `drawn` is 0.

### Origin:
The app's former `DrawingTest`, "a swipe down closes the round with random's jingle, and does nothing on a r…"

## Test 119

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmResetTest.kt`, lines 44-47

### Purpose:
Verify that a swipe down plays random's jingle.

### Assertion expectation:
After 1 draw and `swipe(Reset)`, the last sound is random's jingle.

### Origin:
The app's former `DrawingTest`, "a swipe down closes the round with random's jingle, and does nothing on a r…"

## Test 120

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmResetTest.kt`, lines 49-52

### Purpose:
Verify that clearing the log keeps this round only.

### Assertion expectation:
After 2 draws more than the pool holds and `clearLog`, the log has 1 round.

### Origin:
The app's former `DrawingTest`, "clearing the log keeps this round only, and clears undo as the web page does"

## Test 121

### File residence:
`app/src/test/java/net/frcp/app/picker/draws/VmResetTest.kt`, lines 54-59

### Purpose:
Verify that clearing the log clears undo, as the web page does.

### Assertion expectation:
After `clearLog`, undo plays `error_sound`.

### Origin:
The app's former `DrawingTest`, "clearing the log keeps this round only, and clears undo as the web page does"

## Test 122

### File residence:
`app/src/test/java/net/frcp/app/picker/links/LinkTest.kt`, lines 36-39

### Purpose:
Verify that opening a share link says it loaded.

### Assertion expectation:
The toast reads `Loaded the shared link`.

### Origin:
The app's former `LinkTest`, "a share link opens the app at the shared pool and its draws"

## Test 123

### File residence:
`app/src/test/java/net/frcp/app/picker/links/LinkTest.kt`, lines 41-44

### Purpose:
Prevent a previewed link from changing anything before it is confirmed.

### Assertion expectation:
The log is still the one round with Huns 1/56.

### Origin:
The app's former `LinkTest`, "a link over a picker with draws shows what it loads first, and loads once that…"

## Test 124

### File residence:
`app/src/test/java/net/frcp/app/picker/links/LinkTest.kt`, lines 46-49

### Purpose:
Verify that confirming the preview closes it.

### Assertion expectation:
After `loadPreviewedLink`, the dialog is null.

### Origin:
The app's former `LinkTest`, "a link over a picker with draws shows what it loads first, and loads once that…"

## Test 125

### File residence:
`app/src/test/java/net/frcp/app/picker/links/LinkTest.kt`, lines 51-54

### Purpose:
Verify that confirming the preview loads the link's round after the past rounds.

### Assertion expectation:
The log is the round with Huns, then the link's Celts and Britons.

### Origin:
The app's former `LinkTest`, "a link over a picker with draws shows what it loads first, and loads once that…"

## Test 126

### File residence:
`app/src/test/java/net/frcp/app/picker/links/LinkTest.kt`, lines 56-59

### Purpose:
Verify that confirming the preview says the link loaded.

### Assertion expectation:
The toast reads `Loaded the shared link`.

### Origin:
The app's former `LinkTest`, "a link over a picker with draws shows what it loads first, and loads once that…"

## Test 127

### File residence:
`app/src/test/java/net/frcp/app/picker/links/LinkTest.kt`, lines 61-65

### Purpose:
Verify that a link that is not a valid one says so.

### Assertion expectation:
The dialog is the message `Link not recognised` with its explanation.

### Origin:
The app's former `LinkTest`, "a link that isn't one says so and changes nothing"

## Test 128

### File residence:
`app/src/test/java/net/frcp/app/picker/links/LinkTest.kt`, lines 67-70

### Purpose:
Verify that a link that is not a valid one sounds the error.

### Assertion expectation:
Launching with `#p=nonsense` plays `error_sound`.

### Origin:
The app's former `LinkTest`, "a link that isn't one says so and changes nothing"

## Test 129

### File residence:
`app/src/test/java/net/frcp/app/picker/links/LinkTest.kt`, lines 72-75

### Purpose:
Verify that an address without a link opens no dialog.

### Assertion expectation:
No address, the site's address and `#about` all leave the dialog null.

### Origin:
The app's former `LinkTest`, "an address without a link opens the app as the launcher does"

## Test 130

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 44-47

### Purpose:
Verify that opening the app is one visit, which starts one new round with that setting.

### Assertion expectation:
With new round on visit, two calls of `onLaunch` leave 2 rounds in the log.

### Origin:
The app's former `LinkTest`, "opening the app is one visit, which starts a new round with that setting and d…"

## Test 131

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 49-52

### Purpose:
Verify that draw on load draws once a visit.

### Assertion expectation:
With draw on load, two calls of `onLaunch` leave 1 draw in the round.

### Origin:
The app's former `LinkTest`, "opening the app is one visit, which starts a new round with that setting and d…"

## Test 132

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 54-57

### Purpose:
Verify that the draw on load is silent.

### Assertion expectation:
No sound has played after `onLaunch`.

### Origin:
The app's former `LinkTest`, "opening the app is one visit, which starts a new round with that setting and d…"

## Test 133

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 59-62

### Purpose:
Verify that a picker's share link opens at the same edition in another picker.

### Assertion expectation:
A link shared from HD opens a new picker at edition `HD`.

### Origin:
The app's former `LinkTest`, "a picker's share link opens as the same pool and round in another"

## Test 134

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 64-68

### Purpose:
Verify that a picker's share link opens at the same pool in another picker.

### Assertion expectation:
The new picker's pool equals the sharing picker's, with every fourth HD civ off.

### Origin:
The app's former `LinkTest`, "a picker's share link opens as the same pool and round in another"

## Test 135

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 70-73

### Purpose:
Verify that the Open Link dialog turns down text that is not a link.

### Assertion expectation:
`openLinkText("hello")` returns false.

### Origin:
The app's former `LinkTest`, "the Open Link dialog takes a link, and turns down other text"

## Test 136

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 75-78

### Purpose:
Verify that text that is not a link sounds the error in the Open Link dialog.

### Assertion expectation:
After `openLinkText("hello")`, the last sound is `error_sound`.

### Origin:
The app's former `LinkTest`, "the Open Link dialog takes a link, and turns down other text"

## Test 137

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 80-83

### Purpose:
Verify that text that is not a link leaves the Open Link dialog open.

### Assertion expectation:
After `openLinkText("hello")`, the dialog is still `OpenLink`.

### Origin:
The app's former `LinkTest`, "the Open Link dialog takes a link, and turns down other text"

## Test 138

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 85-88

### Purpose:
Verify that the Open Link dialog takes a link without its address.

### Assertion expectation:
`openLinkText("1B__________.KF")` returns true.

### Origin:
The app's former `LinkTest`, "the Open Link dialog takes a link, and turns down other text"

## Test 139

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 90-93

### Purpose:
Verify that a link taken by the Open Link dialog closes it.

### Assertion expectation:
After the link is taken, the dialog is null.

### Origin:
The app's former `LinkTest`, "the Open Link dialog takes a link, and turns down other text"

## Test 140

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmLaunchTest.kt`, lines 95-98

### Purpose:
Verify that a link taken by the Open Link dialog loads.

### Assertion expectation:
The log is one round: Celts 1/31, then Britons 2/31.

### Origin:
The app's former `LinkTest`, "the Open Link dialog takes a link, and turns down other text"

## Test 141

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmPresetTest.kt`, lines 30-33

### Purpose:
Verify that a preset's draws replace the session's.

### Assertion expectation:
After `round-start.txt` loads over a round with a draw, the round is Celts, Mongols.

### Origin:
The app's former `LinkTest`, "a preset file loads its pool and draws in place of the session, and clears undo"

## Test 142

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmPresetTest.kt`, lines 35-40

### Purpose:
Verify that loading a preset clears undo.

### Assertion expectation:
After a draw and a loaded preset, undo plays `error_sound`.

### Origin:
The app's former `LinkTest`, "a preset file loads its pool and draws in place of the session, and clears undo"

## Test 143

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmPresetTest.kt`, lines 42-48

### Purpose:
Verify that the same message shown again is a new message, so it shows again.

### Assertion expectation:
The toast after a second load of the preset differs from the first.

### Origin:
The app's former `LinkTest`, "a preset file loads its pool and draws in place of the session, and clears undo"

## Test 144

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmPresetTest.kt`, lines 50-55

### Purpose:
Verify that a file that is not a preset, or could not be read, says so by its name.

### Assertion expectation:
For the text `hello` and for none, the dialog is `Preset not recognised`, naming `notes.txt`.

### Origin:
The app's former `LinkTest`, "a file that isn't a preset, or couldn't be read, says so by name and changes n…"

## Test 145

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmPresetTest.kt`, lines 57-60

### Purpose:
Verify that a file that is not a preset, or could not be read, sounds the error.

### Assertion expectation:
For the text `hello` and for none, the last sound is `error_sound`.

### Origin:
The app's former `LinkTest`, "a file that isn't a preset, or couldn't be read, says so by name and changes n…"

## Test 146

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmPresetTest.kt`, lines 62-70

### Purpose:
Verify that saving a preset asks for a file named with the app's version and the time.

### Assertion expectation:
The file name matches `FRCP Preset v<version>a @yyyy.mm.dd hhmmss.txt`.

### Origin:
The app's former `LinkTest`, "saving a preset asks for a file named with the app's version and the time"

## Test 147

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmPresetTest.kt`, lines 72-77

### Purpose:
Verify that loading a preset asks the screen for a file.

### Assertion expectation:
After `loadPreset`, the effect is `LoadPreset`.

### Origin:
The app's former `LinkTest`, "saving a preset asks for a file named with the app's version and the time"

## Test 148

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmOutLinkTest.kt`, lines 25-30

### Purpose:
Verify that the edition's banner opens its store page.

### Assertion expectation:
In DE, `openEditionPage` asks the screen to open DE's `url` from `data.json`.

### Origin:
The app's former `LinkTest`, "the edition's banner opens its store page, or says why it has none"

## Test 149

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmOutLinkTest.kt`, lines 32-39

### Purpose:
Verify that an edition without a store page says why.

### Assertion expectation:
In AOK, `openEditionPage` shows a message with AOK's short name and store note.

### Origin:
The app's former `LinkTest`, "the edition's banner opens its store page, or says why it has none"

## Test 150

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmOutLinkTest.kt`, lines 41-46

### Purpose:
Verify that the tech tree opens at its start before a draw.

### Assertion expectation:
The effect is to open `https://aoe2techtree.net/`.

### Origin:
The app's former `LinkTest`, "the tech tree opens at the current civ, or at its start before a draw"

## Test 151

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmOutLinkTest.kt`, lines 48-54

### Purpose:
Verify that the tech tree opens at the current civ.

### Assertion expectation:
After a draw, the effect is to open the address with `#` and the civ's tech tree name.

### Origin:
The app's former `LinkTest`, "the tech tree opens at the current civ, or at its start before a draw"

## Test 152

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmOutLinkTest.kt`, lines 56-59

### Purpose:
Verify that opening a link out of the app closes the menu.

### Assertion expectation:
With the menu open, `openExternal` leaves `menuOpen` false.

### Origin:
The app's former `LinkTest`, "a link no app can open says so"

## Test 153

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmOutLinkTest.kt`, lines 61-64

### Purpose:
Verify that a link out of the app is handed to the screen to open.

### Assertion expectation:
`openExternal` with the GitHub address gives the effect `OpenUrl` of that address.

### Origin:
The app's former `LinkTest`, "a link no app can open says so"

## Test 154

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmOutLinkTest.kt`, lines 66-69

### Purpose:
Verify that a link no app can open says so.

### Assertion expectation:
After `linkFailed`, the toast reads `No app here can open that`.

### Origin:
The app's former `LinkTest`, "a link no app can open says so"

## Test 155

### File residence:
`app/src/test/java/net/frcp/app/picker/links/VmOutLinkTest.kt`, lines 71-74

### Purpose:
Verify that a link no app can open sounds the error.

### Assertion expectation:
After `linkFailed`, the last sound is `error_sound`.

### Origin:
The app's former `LinkTest`, "a link no app can open says so"

## Test 156

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/PoolTest.kt`, lines 25-28

### Purpose:
Verify that toggling a civ sounds the click.

### Assertion expectation:
The last sound played is `click_sound`.

### Origin:
The app's former `PoolTest`, "a civ toggles off and on again"

## Test 157

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/PoolTest.kt`, lines 30-35

### Purpose:
Verify that Disable All turns every civ off.

### Assertion expectation:
In HD, the pool is empty after `disableAll`.

### Origin:
The app's former `PoolTest`, "Enable All turns on the edition's civs, and Disable All turns them all off"

## Test 158

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/PoolTest.kt`, lines 37-43

### Purpose:
Verify that Enable All turns on the edition's civs and no newer ones.

### Assertion expectation:
In HD, after `disableAll` and `enableAll`, the pool is HD's civs.

### Origin:
The app's former `PoolTest`, "Enable All turns on the edition's civs, and Disable All turns them all off"

## Test 159

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmDlcToggleTest.kt`, lines 26-29

### Purpose:
Verify that every DLC toggle of every edition has civs to toggle.

### Assertion expectation:
No DLC toggle in `data.json` is without civs in its edition.

### Origin:
The app's former `PoolTest`, "a DLC toggle turns its civs off while any is on, and on once they're all off"

## Test 160

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmDlcToggleTest.kt`, lines 31-35

### Purpose:
Verify that a DLC toggle turns off its own civs and no others.

### Assertion expectation:
For every toggle, the pool after one `toggleDlc` is the edition's civs less the DLC's.

### Origin:
The app's former `PoolTest`, "a DLC toggle turns its civs off while any is on, and on once they're all off"

## Test 161

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmDlcToggleTest.kt`, lines 37-40

### Purpose:
Verify that a DLC toggle turns its civs on once they are all off.

### Assertion expectation:
For every toggle, the pool after two `toggleDlc` is the edition's civs again.

### Origin:
The app's former `PoolTest`, "a DLC toggle turns its civs off while any is on, and on once they're all off"

## Test 162

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmPoolRoundTest.kt`, lines 38-41

### Purpose:
Verify that changing the pool clears undo and redo.

### Assertion expectation:
After a change of the pool, an undo and a redo play `error_sound` twice.

### Origin:
The app's former `PoolTest`, "changing the pool clears undo and redo"

## Test 163

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmPoolRoundTest.kt`, lines 43-46

### Purpose:
Prevent undo and redo from changing the round after the pool changed.

### Assertion expectation:
The round still has its 1 draw.

### Origin:
The app's former `PoolTest`, "changing the pool clears undo and redo"

## Test 164

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmPoolRoundTest.kt`, lines 48-55

### Purpose:
Prevent a change that leaves the pool as it was from clearing undo.

### Assertion expectation:
After a draw and `enableAll` on a full pool, undo empties the round.

### Origin:
The app's former `PoolTest`, "a change that leaves the pool as it was keeps undo"

## Test 165

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmPoolRoundTest.kt`, lines 57-61

### Purpose:
Verify that with auto-reset, a change of the pool starts a new round.

### Assertion expectation:
After Wu is toggled off, the log is the round of 2 draws and an empty round.

### Origin:
The app's former `PoolTest`, "with auto-reset, a change of the pool starts a new round"

## Test 166

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmPoolRoundTest.kt`, lines 63-66

### Purpose:
Verify that turning auto-toggle on turns on the edition's older civs.

### Assertion expectation:
From an empty pool in DE, the pool becomes the civs of DE's `olderDlcs`.

### Origin:
The app's former `PoolTest`, "turning auto-toggle on turns on the edition's older civs, and turning it off t…"

## Test 167

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmPoolRoundTest.kt`, lines 68-71

### Purpose:
Verify that turning auto-toggle off turns the edition's older civs off.

### Assertion expectation:
After two `toggleAutoToggle` from an empty pool, the pool is empty again.

### Origin:
The app's former `PoolTest`, "turning auto-toggle on turns on the edition's older civs, and turning it off t…"

## Test 168

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmPoolRoundTest.kt`, lines 73-78

### Purpose:
Verify that with auto-toggle, switching edition turns on its older civs.

### Assertion expectation:
From an empty pool, `setEdition("HD")` makes the pool the civs of HD's `olderDlcs`.

### Origin:
The app's former `PoolTest`, "with auto-toggle, switching edition turns on its older civs"

## Test 169

### File residence:
`app/src/test/java/net/frcp/app/picker/pool/VmPoolRoundTest.kt`, lines 80-85

### Purpose:
Verify that auto-reset is saved.

### Assertion expectation:
After `toggleAutoReset`, the stored `autoReset` is true.

### Origin:
The app's former `PoolTest`, "auto-reset is saved"

## Test 170

### File residence:
`app/src/test/java/net/frcp/app/ui/UiTileTest.kt`, lines 10-13

### Purpose:
Verify that a rounded nine-slice edge fits a whole number of tiles.

### Assertion expectation:
A 100 px edge of 38 px tiles gets tiles 100/3 px long.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "round fits a whole number of tiles"

## Test 171

### File residence:
`app/src/test/java/net/frcp/app/ui/UiTileTest.kt`, lines 15-18

### Purpose:
Verify that a rounded edge shorter than a tile still gets one tile.

### Assertion expectation:
A 10 px edge of 38 px tiles gets one tile 10 px long.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "round fits a whole number of tiles"

## Test 172

### File residence:
`app/src/test/java/net/frcp/app/ui/UiTileTest.kt`, lines 20-23

### Purpose:
Verify that a repeated nine-slice edge keeps its tiles at their own size.

### Assertion expectation:
A 100 px edge of 38 px tiles keeps tiles 38 px long.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "repeat keeps the tiles at their own size"

## Test 173

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 59-62

### Purpose:
Verify that background.png has the size that Page's places are measured in.

### Assertion expectation:
The PNG is Page.ART_WIDTH by Page.ART_HEIGHT pixels.

### Origin:
The app's former `PageArtTest`, "the page and its strips are the sizes Page measures them in"

## Test 174

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 64-68

### Purpose:
Verify that the three tab strips have the size that Page measures them in.

### Assertion expectation:
Each strip PNG is Page.ART_WIDTH by Page.STRIP_HEIGHT pixels.

### Origin:
The app's former `PageArtTest`, "the page and its strips are the sizes Page measures them in"

## Test 175

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 70-73

### Purpose:
Verify that a strip placed at its top ends at the bottom of the page art.

### Assertion expectation:
Page.STRIP_TOP + Page.STRIP_HEIGHT equals Page.ART_HEIGHT.

### Origin:
The app's former `PageArtTest`, "the page and its strips are the sizes Page measures them in"

## Test 176

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 75-80

### Purpose:
Verify that each tab strip meets the page without a visible seam.

### Assertion expectation:
In every strip's top 40 rows, no channel differs from the page's by more than 2.

### Origin:
The app's former `PageArtTest`, "each strip's top rows are the page's own, so it meets the page..."

## Test 177

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 82-91

### Purpose:
Verify that each tab's touch box lies over its drawn tab.

### Assertion expectation:
On every strip, at least 95 % of each Page.TABS box is opaque on the labels' row.

### Origin:
The app's former `PageArtTest`, "each tab's touch box covers its drawn tab, and leaves out the gaps..."

## Test 178

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 93-97

### Purpose:
Verify that the tabs' touch boxes do not overlap.

### Assertion expectation:
Each box in Page.TABS ends left of where the next one starts.

### Origin:
The app's former `PageArtTest`, "each tab's touch box covers its drawn tab, and leaves out the gaps..."

## Test 179

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 99-107

### Purpose:
Verify that the tabs' touch boxes leave out the gaps between the drawn tabs.

### Assertion expectation:
On every strip, the pixel midway between two tab boxes is not opaque.

### Origin:
The app's former `PageArtTest`, "each tab's touch box covers its drawn tab, and leaves out the gaps..."

## Test 180

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 109-123

### Purpose:
Verify that the tabs' content lies wholly on the parchment.

### Assertion expectation:
With every strip, the art is at least 250/255 opaque all along the content's edges.

### Origin:
The app's former `PageArtTest`, "the tabs' content lies on the page, which is opaque all along..."

## Test 181

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 125-131

### Purpose:
Verify that Page's crop cuts off none of the art that shows.

### Assertion expectation:
With every strip, no pixel outside the crop is half opaque or more.

### Origin:
The app's former `PageArtTest`, "the crop takes in all of the art that shows"

## Test 182

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 133-136

### Purpose:
Verify that Page's crop leaves no empty margin on the left.

### Assertion expectation:
Some pixel in the crop's leftmost column is half opaque or more.

### Origin:
The app's former `PageArtTest`, "the crop leaves no margin of its own, as the art shows at each..."

## Test 183

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 138-141

### Purpose:
Verify that Page's crop leaves no empty margin on the right.

### Assertion expectation:
Some pixel in the crop's rightmost column is half opaque or more.

### Origin:
The app's former `PageArtTest`, "the crop leaves no margin of its own, as the art shows at each..."

## Test 184

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 143-146

### Purpose:
Verify that Page's crop leaves no empty margin at the top.

### Assertion expectation:
Some pixel in the crop's top row is half opaque or more.

### Origin:
The app's former `PageArtTest`, "the crop leaves no margin of its own, as the art shows at each..."

## Test 185

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 148-151

### Purpose:
Verify that Page's crop leaves no empty margin at the bottom.

### Assertion expectation:
Some pixel in the crop's bottom row is half opaque or more.

### Origin:
The app's former `PageArtTest`, "the crop leaves no margin of its own, as the art shows at each..."

## Test 186

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 153-156

### Purpose:
Verify that Page scales the content's left margin with the drawn size.

### Assertion expectation:
At half size, left is (INNER_LEFT - CROP_LEFT) / 2 dp.

### Origin:
The app's former `PageArtTest`, "Page scales the crop to the size it's drawn at"

## Test 187

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 158-161

### Purpose:
Verify that Page scales the content's right margin with the drawn size.

### Assertion expectation:
At half size, right is (CROP_RIGHT - INNER_RIGHT) / 2 dp.

### Origin:
The app's former `PageArtTest`, "Page scales the crop to the size it's drawn at"

## Test 188

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 163-166

### Purpose:
Verify that Page scales the content's top margin with the drawn size.

### Assertion expectation:
At half size, top is (INNER_TOP - CROP_TOP) / 2 dp.

### Origin:
The app's former `PageArtTest`, "Page scales the crop to the size it's drawn at"

## Test 189

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 168-171

### Purpose:
Verify that Page scales the content's bottom margin with the drawn size.

### Assertion expectation:
At half size, bottom is (CROP_BOTTOM - PAGE_BOTTOM) / 2 dp.

### Origin:
The app's former `PageArtTest`, "Page scales the crop to the size it's drawn at"

## Test 190

### File residence:
`app/src/test/java/net/frcp/app/ui/PageArtTest.kt`, lines 173-176

### Purpose:
Verify that Page scales the top of the tabs with the drawn size.

### Assertion expectation:
At half size, tabTop is (TAB_TOP - CROP_TOP) / 2 dp.

### Origin:
The app's former `PageArtTest`, "Page scales the crop to the size it's drawn at"

## Test 191

### File residence:
`app/src/test/java/net/frcp/app/ui/widgets/UiSliderTest.kt`, lines 12-15

### Purpose:
Prevent a division by zero placing the knob of a slider with one value.

### Assertion expectation:
sliderKnobAt(5, 5, 5) is 32/340.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "a slider with a single value keeps its knob..."

## Test 192

### File residence:
`app/src/test/java/net/frcp/app/ui/widgets/UiSliderTest.kt`, lines 17-24

### Purpose:
Verify that a finger on the knob reads the knob's value at any slider width.

### Assertion expectation:
For widths 240, 340 and 1000 px, each value 1 to 28 reads back from its knob's place.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "a finger on the knob reads its value"

## Test 193

### File residence:
`app/src/test/java/net/frcp/app/ui/widgets/UiSliderTest.kt`, lines 26-29

### Purpose:
Verify that a finger dragged off the slider's right end reads the maximum.

### Assertion expectation:
sliderValueAt(1000, 340, 1, 28) is 28.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "a finger past the groove's ends reads as th..."

## Test 194

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 15-18

### Purpose:
Verify that a swipe left on the Draw tab draws.

### Assertion expectation:
swipeKind(horizontal, -50) is Draw.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following..."

## Test 195

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 20-23

### Purpose:
Verify that a swipe right on the Draw tab undoes.

### Assertion expectation:
swipeKind(horizontal, 50) is Undo.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following..."

## Test 196

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 25-28

### Purpose:
Verify that a swipe up on the Draw tab re-rolls.

### Assertion expectation:
swipeKind(vertical, -50) is Reroll.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following..."

## Test 197

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 30-33

### Purpose:
Verify that a swipe down on the Draw tab resets.

### Assertion expectation:
swipeKind(vertical, 50) is Reset.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following..."

## Test 198

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 35-38

### Purpose:
Verify that a touch that has barely moved is not yet a swipe.

### Assertion expectation:
swipeAxis(6, -8, slop 10) is null.

### Origin:
The app's former `SwipeTest`, "the axis settles once the finger is past the slop"

## Test 199

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 40-43

### Purpose:
Verify that a swipe is sideways when the finger went further sideways.

### Assertion expectation:
swipeAxis(-12, 5, slop 10) is true.

### Origin:
The app's former `SwipeTest`, "the axis settles once the finger is past the slop"

## Test 200

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 45-48

### Purpose:
Verify that a swipe is up-and-down when the finger went further that way.

### Assertion expectation:
swipeAxis(4, 15, slop 10) is false.

### Origin:
The app's former `SwipeTest`, "the axis settles once the finger is past the slop"

## Test 201

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 50-53

### Purpose:
Verify that an exactly diagonal swipe counts as up-and-down.

### Assertion expectation:
swipeAxis(11, -11, slop 10) is false.

### Origin:
The app's former `SwipeTest`, "the axis settles once the finger is past the slop"

## Test 202

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 55-60

### Purpose:
Verify that a swipe left moves the current civ's icon with the finger, fading it.

### Assertion expectation:
At 0, 30 and 90 px of 120, the icon is at that distance with alpha 1 - distance/120.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following..."

## Test 203

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 62-66

### Purpose:
Verify that undo, re-roll and reset swipes fade the current civ where it is.

### Assertion expectation:
At 30 px of 120, the icon is at distance 0 with alpha 0.75 for all three.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following..."

## Test 204

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 68-72

### Purpose:
Verify that every swipe ends with the new civ in place and fully shown.

### Assertion expectation:
For all four kinds at full travel, the icon is at distance 0 with alpha 1.

### Origin:
frcp.net `tests/swipe.test.js`, "phone swipes draw, undo, re-roll and reset, with the icons following..."

## Test 205

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 74-77

### Purpose:
Verify that a lifted swipe glides on at the finger's speed.

### Assertion expectation:
glideMillis(100 px, 1 px/ms) is 200 ms.

### Origin:
The app's former `SwipeTest`, "a lifted swipe glides on from the finger's speed, taking 80 to 350 ms"

## Test 206

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 79-82

### Purpose:
Prevent a division by zero when the finger stopped before lifting.

### Assertion expectation:
glideMillis(100 px, 0 px/ms) is 350 ms.

### Origin:
The app's former `SwipeTest`, "a lifted swipe glides on from the finger's speed, taking 80 to 350 ms"

## Test 207

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/SwipeTest.kt`, lines 84-87

### Purpose:
Verify that a fast finger's glide still takes 80 ms, so it can be seen.

### Assertion expectation:
glideMillis(100 px, 10 px/ms) is 80 ms.

### Origin:
The app's former `SwipeTest`, "a lifted swipe glides on from the finger's speed, taking 80 to 350 ms"

## Test 208

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/PoolTabTest.kt`, lines 14-18

### Purpose:
Verify that the Pool tab's civ grid has as many places to a row as it is asked for.

### Assertion expectation:
For 3 to 8 to a row, every row but the last of the newest edition's grid holds that many places.

### Origin:
The app's former `PoolTabTest`, "the newest edition's grid holds every civ in alphabetical order..."

## Test 209

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/PoolTabTest.kt`, lines 20-28

### Purpose:
Verify that civs never move in the grid, and newer civs leave their places empty.

### Assertion expectation:
In each edition, place i holds displayOrder[i] if it is in the edition, else null.

### Origin:
The app's former `PoolTabTest`, "every civ keeps its place in every edition, and newer civs leave..."

## Test 210

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/PoolTabTest.kt`, lines 30-34

### Purpose:
Prevent a hidden DLC toggle that data.json no longer has from going unnoticed.

### Assertion expectation:
Every key in HIDDEN_DLC_TOGGLES is among some edition's dlcToggles.

### Origin:
The app's former `PoolTabTest`, "the DLC toggles left out are toggles data json has..."

## Test 211

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/PoolTabTest.kt`, lines 36-40

### Purpose:
Verify that the shown DLC toggles leave the civ tiles their room.

### Assertion expectation:
For each edition, shownDlcToggles needs at most 3 rows of 2.

### Origin:
The app's former `PoolTabTest`, "each edition's DLC toggles fit in three rows of two..."

## Test 212

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/PoolTabTest.kt`, lines 42-46

### Purpose:
Verify that a pinch never leaves fewer than 3 civ tiles to a row nor more than 8.

### Assertion expectation:
From 3 to a row a zoom of 10 gives 3, and from 8 a zoom of 0.1 gives 8.

### Origin:
The app only.

## Test 213

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/PoolTabTest.kt`, lines 48-52

### Purpose:
Verify that compacted civs of an edition leave no place empty (Req. 52).

### Assertion expectation:
For every edition, the compacted `civGrid` is exactly the edition's civs in display order, with no null.

### Origin:
Requirement 52

## Test 214

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/UiScrollBarTest.kt`, lines 13-16

### Purpose:
Verify that the scrollbar knob moves in proportion to the scroll.

### Assertion expectation:
scrollKnobTop(300 of 600, free 354) is 177.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "the scrollbar's knob starts at the top of i..."

## Test 215

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/UiScrollBarTest.kt`, lines 18-21

### Purpose:
Verify that the knob reaches the bottom when the list says it is at its end.

### Assertion expectation:
scrollKnobTop(590 of 600, at end, free 354) is 354.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "the knob reaches the bottom once the log ca..."

## Test 216

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/UiScrollBarTest.kt`, lines 23-26

### Purpose:
Prevent a division by zero placing the knob of a log that does not scroll.

### Assertion expectation:
scrollKnobTop(0 of 0, free 354) is 0.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "the knob reaches the bottom once the log ca..."

## Test 217

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/UiScrollBarTest.kt`, lines 28-31

### Purpose:
Verify that dragging the knob scrolls the log in proportion.

### Assertion expectation:
scrollForKnobDrag(from 0, 177 px, range 600, free 354) is 300.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "dragging the knob scrolls the log in propor..."

## Test 218

### File residence:
`app/src/test/java/net/frcp/app/ui/tabs/UiScrollBarTest.kt`, lines 33-36

### Purpose:
Verify that a press on the track of a very short log still moves a line.

### Assertion expectation:
scrollPage(viewport 30, line 20) is 20.

### Origin:
Desktop app's `ParchmentGeometryTest`; former `ControlsTest`, "a press on the track pages by a line short..."

## Test 219

### File residence:
`app/src/test/java/net/frcp/app/ui/UiContrastTest.kt`, lines 42-45

### Purpose:
Verify that the page's text can be read against its background (WCAG 1.4.3).

### Assertion expectation:
Ink.Text on the page art's average colour has a contrast of at least 4.5 to 1.

### Origin:
frcp.net `tests/wcag.test.js`, "1.4.3, 1.4.6 Contrast (Enhanced): all text is at least 7:1, ..."

## Test 220

### File residence:
`app/src/test/java/net/frcp/app/ui/UiContrastTest.kt`, lines 47-50

### Purpose:
Verify that the swipe hints can be read against its background (WCAG 1.4.3).

### Assertion expectation:
Ink.Brown on the page art's average colour has a contrast of at least 4.5 to 1.

### Origin:
frcp.net `tests/wcag.test.js`, "1.4.3, 1.4.6 Contrast (Enhanced): all text is at least 7:1, ..."

## Test 221

### File residence:
`app/src/test/java/net/frcp/app/ui/UiContrastTest.kt`, lines 52-55

### Purpose:
Verify that a menu's items can be read against its background (WCAG 1.4.3).

### Assertion expectation:
Ink.Cream on Ink.Menu has a contrast of at least 4.5 to 1.

### Origin:
frcp.net `tests/wcag.test.js`, "1.4.3, 1.4.6 Contrast (Enhanced): all text is at least 7:1, ..."

## Test 222

### File residence:
`app/src/test/java/net/frcp/app/ui/UiContrastTest.kt`, lines 57-60

### Purpose:
Verify that a pressed menu item can be read against its background (WCAG 1.4.3).

### Assertion expectation:
Ink.Text on Ink.Gold has a contrast of at least 4.5 to 1.

### Origin:
frcp.net `tests/wcag.test.js`, "1.4.3, 1.4.6 Contrast (Enhanced): all text is at least 7:1, ..."

## Test 223

### File residence:
`app/src/test/java/net/frcp/app/ui/UiContrastTest.kt`, lines 62-65

### Purpose:
Verify that the logs' lines can be read against its background (WCAG 1.4.3).

### Assertion expectation:
Ink.LogText on Ink.LogBack has a contrast of at least 4.5 to 1.

### Origin:
frcp.net `tests/wcag.test.js`, "1.4.3, 1.4.6 Contrast (Enhanced): all text is at least 7:1, ..."

## Test 224

### File residence:
`app/src/test/java/net/frcp/app/ui/UiContrastTest.kt`, lines 67-70

### Purpose:
Verify that a text field's text can be read against its background (WCAG 1.4.3).

### Assertion expectation:
White on Ink.Field has a contrast of at least 4.5 to 1.

### Origin:
frcp.net `tests/wcag.test.js`, "1.4.3, 1.4.6 Contrast (Enhanced): all text is at least 7:1, ..."

## Test 225

### File residence:
`app/src/test/java/net/frcp/app/ui/UiContrastTest.kt`, lines 72-75

### Purpose:
Verify that a status message can be read against its background (WCAG 1.4.3).

### Assertion expectation:
White on Ink.Toast has a contrast of at least 4.5 to 1.

### Origin:
frcp.net `tests/wcag.test.js`, "1.4.3, 1.4.6 Contrast (Enhanced): all text is at least 7:1, ..."

## Test 226

### File residence:
`app/src/test/java/net/frcp/app/rules/CodeRulesTest.kt`, lines 24-32

### Purpose:
Enforce that no Kotlin file or Gradle script has a comment (Rule 10).

### Assertion expectation:
No `*.kt` or `*.kts` file has `//` or `/*` outside a string; the failure lists each file and line.

### Origin:
The app only.

## Test 227

### File residence:
`app/src/test/java/net/frcp/app/rules/CodeRulesTest.kt`, lines 34-42

### Purpose:
Enforce that no function is longer than 60 lines (Rule 11).

### Assertion expectation:
Every `fun` in `*.kt` and `*.kts` spans at most 60 lines; the failure lists file, line, name and length.

### Origin:
The app only.
