# Morgenblatt

Persönliche Morgenzeitung als Android-App: holt RSS/Atom-Feeds zu Daniels
Themen, stellt daraus eine feste Morgenausgabe mit Rubriken zusammen und
lernt auf dem Gerät aus 👍/👎. Reine Web-App in einer Datei
(`web/index.html`), die per [apk-builder](../apk-builder) zur APK wird.
Erste App im Workspace mit INTERNET-Berechtigung, nur für den Feed-Abruf.
Details zu Rubriken, Quellen und Bewertung in [README.md](README.md),
Versionen in [CHANGELOG.md](CHANGELOG.md).

## Build & Test

Kein Bundler. Testserver `morgenblatt` aus der Workspace-`.claude/launch.json`
(Port 8290, `node tools/serve.mjs`), dann `http://localhost:8290/web/`.
Der Server hat `/proxy?url=https://…`, der im Browser die native Brücke
ersetzt (CORS). `?nofetch=1` verhindert den automatischen Abruf beim Start.
Selbsttest in der Konsole: `mbTests()` muss `0 Fehler` zeigen.
Ohne Browserfenster: `node tools/selftest.mjs` (Playwright, Zeitzone Europe/Berlin,
kein Netz). Läuft auch als GitHub Action `.github/workflows/selftest.yml` bei jedem Push.

Nach jedem Test `localStorage.clear()` im Testtab (Schlüssel
`morgenblatt.*.v1`). Achtung, der Browser-Pane hat mehrere Tabs: erst
prüfen, dass der Tab auf Port 8290 steht.

Seit 2.5 braucht die App das Bedeutungsmodell: `web/models/` und `web/vendor/` sind
gitignored und werden aus `..\second-brain\web\` kopiert (dort per `tools/fetch-ai.mjs`
geholt). `build.ps1` bricht ab, wenn sie fehlen.

APK bauen über den Wrapper (Brücke `MbAndroid`, Schalter `-Online`):

```powershell
cd "D:\claude code projects\morgenblatt"
.\build.ps1 -VersionName "2.18.1" -VersionCode 31 -Release   # signiert -> dist\morgenblatt-<v>.apk
```

Release auf GitHub (`guushansen-pixel/morgenblatt`) danach mit
`node ..\apk-builder\tools\gh-release.mjs`.

### Gerätetest am Pixel (seit 2026-12-23)

Immer mit `..\apk-builder\tools\pixel.mjs`, keine eigenen adb- oder uiautomator-Skripte.

1. Logik am PC prüfen (Selbsttest, Browser).
2. Testversion bauen (`.\build.ps1` ohne `-Release`) und aus `..\apk-builder` testen:
   `node tools\pixel.mjs test out\Morgenblatt-debug-<Stempel>.apk ..\morgenblatt\tools\geraetetest.mjs --shots <Ordner>`.
   Nur prüfen, was der PC nicht kann. Sie liegt mit eigenen, leeren Daten neben der echten App und wird danach gelöscht.
3. Echte App: `node tools\pixel.mjs update <release.apk>` (Update, Start, Absturz-Log).

Auch Kurz- und Nachtests laufen so: neue Prüfpunkte als Schritte in `geraetetest.mjs`, nicht als einzelne
adb-Taps mit Screenshots. In der echten App nur prüfen, was deren Daten oder Signatur braucht. Wer einen
Test beauftragt (Koordinator), schreibt das in den Auftrag.

Fehlt `tools/geraetetest.mjs`, beim ersten Gerätetest anlegen (Muster: `..\zirkus\tools\geraetetest.mjs`)
und vorher mit `pixel.mjs pc` ohne Handy proben. Vor jedem Lauf Daniel fragen, App und Umfang nennen;
ein Ja gilt für genau diesen Lauf. Cloud-Sitzungen erreichen das Handy nicht: Ablauf schreiben, Lauf offen melden.
HealthLog-Übergabe, Sicherung und Datenumzug nur an der Release-App prüfen. Details: `..\apk-builder\CLAUDE.md`.

## Konventionen

- Alles in `web/index.html`, kein Framework. Netz nur über
  `MbAndroid.fetchUrl(url, id)` → `window.mbFetched(id, status)` →
  `takeFetched(id)` (Text, Zeichensatz schon dekodiert). Nur https.
- Bezahlartikel (`isPaywalled`) werden beim Abruf verworfen, außer bei
  mainpost.de (Daniels Wunsch). 👍/ok/👎: `ok` lernt nichts (`rv()` = 0).
- Keine Google- oder YouTube-Feeds, kein X (kostet), kein eigener Server,
  keine Cloud-KI. Daten nur in localStorage auf dem Gerät.
- Quellen in `SEED_SOURCES` sind von Hand geprüft (HTTP 200, aktuelle
  Einträge). `need` = nur Meldungen mit einem dieser Wörter (z. B. tz-Feeds
  oder Lokalsport, die breit sind). Neue Quellen vorher per Proxy probieren.
- `parseFeed` kann RSS 2.0, RDF und Atom; HTML-Entities in kaputtem XML
  (`&uuml;` bei wuerzburg.de) repariert `fixEntities`.
- Bewertung `scoreItem` ist rein und erklärt sich selbst (`why`, in der App
  als „weil: …“). Lernen `learn` verschiebt Thema/Quelle/Titelwörter, `decay`
  lässt alles 3 % pro Tag verblassen. `FLUFF` drückt Beiwerk nach unten.
- `makeEdition(mode)`: fresh / refresh (Aktualisieren, Marke „Neu“ über `prevAt`) /
  other (Andere Auswahl, heute Gezeigtes in `seen` bleibt draußen).
- `buildEdition`: je Rubrik erst die beste Meldung, dann auffüllen bis
  `perTopic` (höchstens `PER_SOURCE` = 2 je Quelle), dann `surpriseCount()`
  Überraschungen aus verschiedenen Quellen; der Rest ist „Nachschlag“.
- Neue Seed-Quellen: `SEED_VER` erhöhen, `migrate()` ergänzt fehlende.
- Native Klassen in `android-src/` (vom Wrapper kopiert): `MbBridge`
  (Abruf, Teilen, Fundus, Vorab-Cache `prefetched`), `MbMorning`
  (7-Uhr-Alarm, Vorab-Abruf nach `cacheDir/prefetch`, Benachrichtigung),
  `MbAi` (Gemini Nano über ML Kit, Rückrufe `mbAi`/`mbAiStatus`).
  Nano und Benachrichtigung lassen sich nur auf dem Gerät testen.
- Zahlen des Morgens (2.1): `fetchNumbers` läuft parallel zu `fetchAll`; Parser
  `parseYahoo`, `parseCoingecko`, `bayernGames`, `nbaLine`, `basketsLine` sind rein
  und getestet. NBA-Spieler über ESPN-IDs in `NBA_IDS` (bei Wechseln/neuen Deutschen
  per ESPN-Suche nachtragen). Speicher `morgenblatt.numbers.v1`.
- Briefing `makeBrief` (Nano, `ed.brief`), Verfolgen `followMatch`/`db.follow`,
  Fortsetzung `prevStory` (in `buildEdition` über `opt.prevItems`), Lesetexte
  `texts`/`prefetchTexts` (`morgenblatt.texts.v1`, nur die letzten 2 Ausgaben),
  Abschluss `doneHtml`/`watchDone`/`readStreak`.
- Stilles Lernen (2.2): `signal(it, type)` mit Gewichten `SIG`, `signalStep` (rein),
  `db.sig` (`morgenblatt.signals.v1`); `settleSkips` in `makeEdition` für fertig
  gelesene Ausgaben früherer Tage (`e.done`, markiert `e.settled`).
- Freie Sender (2.18, vorher `matches.json` des stillgelegten Stream-Kalenders): `fetchTv` holt `LOS_DE` und an Spieltagen `LOS_EU` von liveonsat.com
  (`losPages(Tag)`, je Seite höchstens alle 6 h, keine Umgehung bei 403), Speicher `morgenblatt.tv.v1` {Adresse: {at, f, no = letzte Ablehnung}}.
  Seit 2.18.1 zählt die Pause auch nach HTTP-Fehler oder Wartungsseite (`tvDue`/`tvPut`, rein; der alte Stand bleibt), Versuche ohne Netz zählen nicht. `losUrls` nimmt nur, was zum
  nächsten Vorab-Abruf (`nextMorn`) fällig ist, `fetchTv` ruft dafür `syncMorning`. Scheitert der Vorab-Abruf selbst, versucht es die App beim Öffnen einmal neu (Java meldet den Grund nicht). `parseLos` (rein) kennt beide
  Schreibweisen (`class = x` vom Server, `class="x"` aus dem Browser). Frei ist nur, was in `LOS_FREE` steht. `primeTue` = Dienstags-Topspiel, gilt bis 2026/27.
  `tvGames(free, games, now)` macht die Zeilen in den Zahlen, `sportTv` nutzt `tvFree()`. Browser: `mbDebug.tvT`. Kein OpenLigaDB-/EuroLeague-Abruf
  mehr nötig, die Spiele kommen von sportschau.de. Europapokal-Seiten noch nicht mit echten Daten geprüft (nächste Spieltage im Januar).
- Health-OS (2.2): `healthText` (rein) / `sendHealth` über `window.HealthOS`
  (`android-src/HealthOsBridge.java`, Kopie aus health-logger). Format an den
  Debrief-Skill gekoppelt (Abschnitt „Morgenzeitung“), nur gemeinsam ändern.
- Wochen-Dossier (2.2): `weekStories`, `dossierPrompt`, `dossiers`
  (`morgenblatt.dossiers.v1`, 14 Tage).
- Wetter (2.3): `parseWeather`/`parseAlerts` (rein) auf `OM_URL` (Open-Meteo) und `BS_URL`
  (Bright Sky = DWD), Ort `WX`; landet als `db.nums.w`. Einstellungen `weather`, `quotes`.
- Wochenend-Magazin (2.3): `magBonus`/`MAG_SRC`, `opt.mag` in `buildEdition`, `ed.mag`.
- Quellen-Hausmeister (2.3): `janitor` (rein) auf `db.health` (`since`, `lastNew`,
  `failSince`) und `W.source`; `keepUntil` an der Quelle.
- KOSPI (2.4) in `QUOTES`. Warum (2.4): `WHY_KW`, `whyHit`, `whyItems`/`whyPrompt` (rein), `whyHtml`, `makeWhy`, `whyOpen`.
- Termine (2.4): `parseEvents` (ForexFactory, `EV_DE` uebersetzt), `parseEarnings` (Nasdaq), `calLines` -> `db.nums.cal`;
  `fetchFF` cacht in `morgenblatt.ffcal.v1` (ForexFactory drosselt mit 429 / HTML-Seite).
- Tagesform (2.4): `MbBridge.ouraMorning` fragt `content://com.daniel.healthlog.inbox/oura` (HealthLog 2.5),
  Antwort `window.mbOura`, Speicher `morgenblatt.oura.v1`; `formFacts` (rein), `formHtml`, `askOura`.
  Seit 2.11.3 hängt `markLoose` (MbBridge) `schlaf_unvollstaendig` aus `.../history` (HealthLog 2.18, `row`) an die Tage; `formFacts` lässt sie weg.
- Gedächtnis (2.5): `embed-worker.js` (aus Fundus), `EMB`/`embInit`/`embed`, IndexedDB `morgenblatt`
  Store `mem` (int8-Vektoren der gezeigten Meldungen, 14 Tage), `deepen(ed)` nach dem Rendern
  -> `ed.deep` {known, nothing, neu, also, view, fundus, fit}. Reine Teile: `sameStories`,
  `knownMatch`, `interestOf`, `fundusBest`, `parseNovelty`. Schwellen `MEM_SAME` 0,115 /
  `MEM_NEAR` 0,17 (am 2026-12-11 mit 160 echten Meldungen geeicht), `MEM_FU` 0,06 (seit 2.5.1 CSLS-Wert in `fundusAssign`, ohne seltenes gemeinsames Wort + `FU_NOWORD` 0,05, Karte max. 1x).
  Test im Browser: `window.MB_FAKE_NANO` (Funktion Text -> Antwort), `window.MB_FAKE_FUNDUS`.
- Wochen-Geschichten (2.6): `memStories` (rein, Paare >= `MEM_STORY` 0,10 mit Mittelwert-Bremse gegen
  Ketten, mind. 2 Tage), `allWeekStories` (verfolgte + Gedächtnis + Stichwort-Fortsetzungen),
  `autoDossiers` (Nano, ohne Knopf). Meldungsliste: `newsJson`/`publishNews` nach `deepen` ->
  `MbAndroid.publishNews` -> `MbNews.java` (`content://com.daniel.morgenblatt.news/items`, Signatur-Check).
  Browser: `window.mbDebug.newsJson()`. Achtung Browser-Test: IndexedDB unter localhost kann nach
  abgebrochenem `deleteDatabase` haengen - dann unter 127.0.0.1:8290 testen.
- 2.8: Stummwoerter `muteHit`/`parseWordList` (`settings.muteWords`, in `buildEdition` via `opt.muteWords`);
  Waechter `watchSpecs`/`watchHit` (rein) -> `syncWatch` -> `MbAndroid.setWatch` -> `MbWatch.java` (10/13/16/19 Uhr,
  max. 2 Benachrichtigungen/Tag, gleiche Regeln in Java `hit`/`fold`, nur gemeinsam aendern), Treffer `watchHits()`
  (Browser: `window.MB_FAKE_WATCH`); Was dir entgeht `blindspots`/`pushWhy` (rein), `blindNow`, `morgenblatt.blind.v1`;
  Erklaeren `w5Prompt`/`parseW5`, `bgItems`/`bgPrompt` (rein), `explain(it, 'w5'|'bg')` -> `it.w5`/`it.bg`;
  Vorlesen `speechParts`/`speakClean` (rein), `Speak`, `MbSpeak.java` (Rueckrufe `mbSpeak`/`mbSpeakStatus`, Browser:
  Web Speech API). Webseiten ohne Feed: `discoverFeed`/`parsePage` (rein, `PAGE_SKIP`), Quelle `page: true` (+ `sel`),
  erster Abruf datiert alles 40 h zurueck. `window.mbDebug.edition()/explain()/tab()/page(html, url)` fuer Browser-Tests. Vorlesen und Waechter nur am Geraet testbar.
- Lagebilder (2.9): `lage` (`morgenblatt.lage.v1` {list, skip}), je Lagebild {id, t, at, last, state on/rest, x Stand, q Fragen,
  tl [{d, x, ids, raw?, old?/d2}], ids, m (letzte `LAGE_M` 10 mit gepacktem Vektor `q`), w Stichwoerter, no}. Reine Teile:
  `lageAssign` (`LAGE_THR` 0,10), `lageCandidates` (`LAGE_DAYS` 3), `lagePrompt`/`parseLage` (NEU/STAND/FRAGEN oder NICHTS),
  `lageApply`, `lageFold` (`LAGE_TL` 8), `lageTidy` (`LAGE_REST` 21 Tage, `LAGE_MAX` 8), `lageNew`, `lageLines`, `lageSpeech`.
  Lauf: `lageStep` in `deepen` (Schritt 7) -> `ed.lage` {by, k, todo, neu, still, sug}, `lageNano` nach dem Rendern.
  Browser-Test ohne Bedeutungsmodell: `window.mbDebug.lageT.{create, step, nano}` mit eigenen Vektoren und `MB_FAKE_NANO`.
- Bild des Tages (2.10): `parseApod` (RSS `APOD_URL`, og:image aus content:encoded, Videos -> null), `parseWikiPotd`
  (`wikiPotdUrl(Tag)`, Feld `image`), `potdSource` (mix/nasa/wiki, 👍/👎 in `potd.w`), `potdPrompt`/`parsePotdDe` (Nano TITEL/TEXT),
  `potdText` – alle rein. `fetchPotd` in `refresh` parallel, `potdUrls` fuer den Vorab-Abruf, Speicher `morgenblatt.potd.v1`, Einstellung `potd`.
- Text des Tages (2.10): Thema `lesen` mit `read: true` (keine Rubrik: `buildEdition` und Claude-Auftrag lassen es aus), dazu `LONG_SRC`.
  `todCandidates` (rein, Bewertung unter der Rubrik mit den meisten Stichwort-Treffern, `TOD_DAYS` 9), `pickTod` (`TOD_MIN` 5 Min),
  `readMin`; `textOfDay(ed)` nach dem Rendern holt die Texte der besten 5 (`TOD_PAY` = Paywall), Speicher `morgenblatt.tod.v1`
  {days, seen}, `todGerman` (Nano). Neue Seed-Themen fuegt `addSeedTopics` in `migrate()` ein. Browser: `mbDebug.potdT`, `mbDebug.tod()`.
- Termin-Radar (2.11): `radarDates`/`radarFind`/`radarMerge`/`radarDay` (rein, `RADAR_KW`, `RADAR_DAYS` 60), `radarScan` nach
  `makeEdition`, Speicher `morgenblatt.radar.v1` {list, no}. Feierabend (2.11): `eveCands`/`eveGroup`/`eveSpecs`/`eveKnown` (rein),
  `evening(force)` -> `ed.eve` {at, since, ids, lage, top, meta, n}, eigene Ansicht `renderEvening` (`eveView`), `ed.first`, Zuordnung ueber `lageTake` (aus `lageStep` geloest) + `lageNano`; `syncEvening` ->
  `MbAndroid.setEvening` -> `MbEvening.java` (Wecker `eHour`, Regeln/Faltung wie MbWatch, Termine morgen). Sonntag (2.11):
  `sundayLagen`/`sundayReads`/`quizItems`/`clozeTok`/`numAlts`/`quizCloze`/`parseQuiz` (rein), `morgenblatt.sunday.v1`.
  Browser: `mbDebug.eve()`, `mbDebug.radar()`, `mbDebug.sunday()`. Benachrichtigung nur am Geraet testbar.
- 2.11.2: `words()` merkt sich Ergebnisse (geteiltes Array, nie veraendern), `clusterItems` sucht ueber einen Wortindex. `makeEdition` gibt
  `eve`, `was` (vor dem Aktualisieren schon durch) und `lagePrev` weiter. `trimItems` (rein) begrenzt den Vorrat. `deepNano(ed)` ist der
  wiederaufnehmbare Nano-Teil von `deepen` (`NANO_TRY`, `el.err`). `MbWatch.clean`/`unescape` muss zu `stripHtml` passen (Bekanntes-Abgleich).
- 2.12, Lagebilder lernen: `L.log` [{id, k, y}] -> `lageThr` (eigene Schwelle, `LAGE_THR` ist nur der Ausgangswert), `L.neg` (Gegenbeispiele mit Vektor),
  `m.pin` (bestätigt), `lageWords` (statt `L.w` direkt, auch in `eveSpecs`), `lageScore`, `lageAskPick` -> `el.ask`/`lage.ask` (1x am Tag). Korrekturen
  immer über `lageYes`/`lageNoUi`: sie erhöhen `L.rev` (laufende Nano-Antwort wird verworfen) und setzen `L.redo` (`lageRedo` schreibt den Stand neu).
  Nano-Läufe hintereinander über `lageQ`. Rein: `lageThr`, `lageWords`, `lageScore`, `lageAskPick`, `lageLearn`, `lageDrop`, `lageElDrop`, `lagePending`.
- 2.12, Wissensspeicher: IndexedDB `morgenblatt` Version 2, Store `arch` ohne Frist, getrennt von `mem` (14 Tage). `archSeed` (einmalig in `memLoad`, vor
  dem Löschen), `archSync` (entprellt über `archSoon`), `archRec` (rein; Text `x` nur von Gelesenem). Browser: `mbDebug.arch()`.
- 2.13, Kurzausgabe: `settings.quick` (0/2/5/15), `quickPick`/`oneLine`/`quickText` (rein), `quickOf(ed, items)`, `quickBar`, `quickArt`, `quickSpeech`. Nur eine
  Ansicht, `ed.ids` bleibt. `ed.qk` = Gezeigtes, wenn nur die Kurzausgabe zu Ende gelesen wurde (`settleSkips`, `shownMap`, `unseenIds` in `deepen`, `sendHealth`).
- 2.13, Lesezeit: `readStep` (rein) -> `readSignal`; Lesemodus `readStart`/`readStop` (in `closeModal`), Browser `outStart`/`outBack` (`morgenblatt.open.v1`).
  `db.sig[id]` {k, t, at, tp Thema, ms, rk aus Lesezeit, b sofort zu, u vom Daumen verdrängt}. `readStats` (rein) für die Anzeige.
- 2.13, Warum für dich: `fyLinks`/`fyPick`/`fyPrompt`/`parseFy` (rein), `makeFy` in `deepNano` -> `ed.fy` {id: Satz, '' = kein Bezug}; `deep.like` aus Schritt 5b.
- 2.14, Wissensspeicher befragen: `askPool(Tage)` = `archAll()` (Store `arch` ohne Texte, 5 Min im Arbeitsspeicher, nach jedem Schreiben `archDrop()`) + `mem`.
  `askScore` (rein; Schwelle ab 600 Meldungen `sd * sqrt(2 ln n)`, 0,07 bis 0,09, am Gerät noch ungeeicht) -> `askRank`/`themePick`, `askOrder`, `askRead`, `askSnip`,
  `askAnswer` (Quellen-Nummern), `themeMonths`/`themeText`, `archStats`/`archLabel`, `archClear` (Gelöschtes in `morgenblatt.arch.v1` `no`). Browser: `mbDebug.askT`.
- 2.15, Sport heute: `SPORT` (Wettbewerbe: Grundwert, Höchstzahl, Sender nach Rechtelage, **jede Saison prüfen**), `SPORT_SLUG`. Quellen: Tagesseite
  `hsDay(Tag)` von sportschau.de (seit 2.17 alle Sportarten) (HTML, `parseHs`), `BBL_URL` (nächstes Würzburg-Spiel), ESPN `NFL_URL` (`parseNfl`), freie Sender aus `tvFree()`
  (seit 2.18). Rein: `sportTv`, `sportScore`, `sportLearn`, `sportPick`, `sportLearned`. `fetchSport` in `refresh` und `evening`, `sportHtml` (Auswahl `sportPaper`: 3 Spiele, dazu Baskets, 👍 und mind. 2 Ergebnisse, ohne Daumen) vor dem Abschluss,
  `renderSport` füllt den Tab „Sport“ (alles, Daumen), `sportLoad` lädt dort nach (beim Öffnen ab 15 Min Alter), `sportTab` blendet ihn mit der Einstellung aus.
  Speicher `morgenblatt.sport.v1` {g, w gelernt, pw = Stand beim Abruf (Auswahl), v Daumen}. Browser: `mbDebug.sport()`.
- 2.16, Einordnung: `g.rd` Runde (Kopfzeilen in `parseHs`, `nflRound`), `g.rec` NFL-Bilanz, `sport.tb` {Wettbewerb: {at, t}} aus `parseTab` (`HS_URL` + `SPORT_TAB` + `/tabelle`,
  Pokale über `SPORT_CUP` aus der Liga, K.-o.-Runden ohne Tabelle: `SPORT_KO`). `sportInfo` (rein) -> {rec, mark}, `sportMark` setzt `g.sp` für `sportScore`; `fetchTabs` läuft nach `fetchSportNow` nebenher.
  Nationalmannschaften: `SPORT_NAT` (WM/EM ganz, mit `de` nur Deutschland; Fußball und Basketball nur Männer, Handball auch Frauen mit `g.f`), ohne Tabelle; Sender der WM 2030 offen.
- 2.17, mehr Sport: `SPORT`-Felder `few` (nur Auswahl zeigen, Rest faellt weg), `race` (Rennen ohne Gegner: `g.h` Titel, `g.p` Podium), `fde` (frei nur mit Deutschland); `SPORT_RACE` (Sportart in der Adresse),
  `SPORT_TEN` (Turnier -> Sender), `parseDarts` (Spielplan-Artikel, nur 10.12. bis 4.1.: `dartsTime`). `parseNfl(j, 'nba')` liest auch die NBA (`nbaUrl(US-Tag)`). Zeitung: `sportPaper` (rein; 👍 und Baskets fest, 👎 raus).
  Statistik: `sportStat` (rein) aus `g.q` (Abschnitte), `g.st` (NFL/NBA) und `sport.st` {Spiel: {t Zeilen, b BBL-Spielnummer, at, full}}; `fetchStats` laeuft nebenher: `parseGoals` (ESPN je Wettbewerb und Tag,
  `SPORT_ESPN`), `parseBbl`/`bblStat`/`parseBblGame` (`__NEXT_DATA__` von easycredit-bbl.de). `sport.bf` = freie BBL-Spiele. Am PC mit echten Seiten geprueft, EuroLeague-Topscorer offen. Handball-WM frei bei ProSieben/Sat.1/Joyn bis 2031, EM bei ARD/ZDF, je Männer und Frauen.
- Adresse (2.5): Seite unter `https://appassets.androidplatform.net/www/` (`AssetHost.java`),
  erster Start über `www/migrate.html` (`MbMigrate.java`) – localStorage hängt an der Adresse.
  Fundus: `MbAndroid.fundusIndex` -> `content://com.daniel.fundus.index/cards`, `openFundus`.
- Zurück-Geste: das Template ruft `webView.goBack()`, die App legt deshalb
  eigene `history.pushState`-Einträge für Tabs und Dialoge an.
- Links öffnen per `<a href>` im externen Browser (Template:
  `shouldOverrideUrlLoading` → `ACTION_VIEW`).

## Ausbaustufen

1. Feeds, Rubriken, Morgenausgabe (1.0)
2. Daumen-Lernen (1.0)
3. Claude-Ausgabe einfügen, Auftrag/Profil exportieren (1.0)
4. 7-Uhr-Morgenausgabe mit Vorab-Abruf, „In Fundus merken“, Gemini-Nano-
   Kurzfassungen, 3 adaptive Überraschungen, Wochenrückblick (2.0)
5. Zahlen des Morgens, Nano-Briefing, Fortsetzung/Verfolgen, Lesemodus, Du bist durch (2.1)
6. Lernen ohne Daumen, Free-TV/Prime, Health-OS-Anschluss, Geschichten der Woche (2.2)
7. Wetter mit DWD-Warnungen, Prime-Topspiel, Wochenend-Magazin, Quellen-Hausmeister (2.3)
8. KOSPI, Warum bewegt sich das?, Termine des Tages, Tagesform aus HealthLog (2.4)
9. Gedächtnis (nur was neu ist), Fundus-Verbindung, Blickwinkel (2.5)
10. Wochen-Geschichten aus dem Gedächtnis, Meldungsliste für Fundus (2.6)
11. Frag deine Zeitung (2.7)
12. Vorlesen, Stummwörter, Wächter tagsüber, Was dir entgeht, 5 W / Was bisher geschah, Webseiten ohne Feed (2.8)
13. Lagebilder (2.9)
14. Bild des Tages, Text des Tages (2.10)
15. Termin-Radar, Feierabend-Ausgabe, Sonntagsausgabe (2.11)
16. Lagebilder lernen aus Korrekturen, Wissensspeicher sammelt (2.12)
17. Kurzausgabe, Lernen durch Lesen, Warum für dich (2.13)
18. Wissensspeicher befragen, Themenseite (2.14)
19. Sport-Tab mit Uhrzeit, Sender und Daumen, das Wichtigste in der Ausgabe (2.15), Bilanz und Runde je Spiel (2.16), mehr Sportarten und Statistik (2.17), freie Sender direkt (2.18)
