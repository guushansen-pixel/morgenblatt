# Changelog

## 2.18.1 (2027-01-01)

- **Sparsamer bei liveonsat.com:** Lehnt die Seite einen Abruf ab, wartet die App jetzt ebenfalls 6 Stunden. Der Vorab-Abruf am Morgen lässt Seiten aus, die gerade erst geholt wurden.
- **Freie Sender bleiben stehen**, wenn dort nur eine Wartungsseite kommt.
- **BBL-Topscorer** wird nachgetragen, wenn er beim ersten Abruf noch fehlte.
- **Frauenspiele:** Der DFB-Pokal der Frauen erscheint nicht mehr als DFB-Pokal der Männer, und die Handball-WM und -EM der Frauen heißt auch in den Zahlen des Morgens so.
- Kein neuer Java-Code. 5 neue Selbsttests (280).

## 2.18 (2026-12-26)

- **Free-TV-Hinweise ohne Stream-Kalender:** Die App holt die freien Sender jetzt selbst von liveonsat.com, für Bundesliga, 2. Bundesliga, DFB-Pokal
  und Europapokal. Der Stream-Kalender ist stillgelegt, sein letzter Stand war vom 12.12.
- Eine Seite am Tag, die Europapokal-Seiten nur an ihren Spieltagen, jede höchstens alle 6 Stunden. Fällt die Seite aus, bleibt der letzte Stand.
- In den Zahlen des Morgens stehen auch Länderspiele mit Deutschland im freien Fernsehen, etwa die Handball-WM.
- Kein neuer Java-Code. 5 neue Selbsttests (275).

## 2.17 (2026-12-26)

- **Mehr große Sportereignisse** im Tab „Sport“: Formel 1, Biathlon, Skispringen mit Vierschanzentournee, Ski alpin, Tour de France, Darts-WM,
  Handball-WM, -EM und -Bundesliga, Eishockey-WM und DEL, Tennis (große Turniere: Deutsche und ab dem Halbfinale), NBA und Serie A.
  Davon erscheint nur eine Auswahl, damit der Tab nicht überläuft; 👍/👎 verschiebt sie wie bisher.
- **Spiele mit 👍 stehen auch in der Zeitung**, am nächsten Morgen mit Ergebnis. 👎 hält ein Spiel dort heraus. Ohne Daumen bleiben es die
  drei wichtigsten Spiele, dazu mindestens zwei Ergebnisse seit gestern (Baskets immer).
- **Ergebnisse mit Statistik:** Platz und Bilanz, Viertel, Drittel, Sätze oder Halbzeit. Fußball mit Torschützen, Platzverweisen, Ballbesitz, Schüssen
  und Ecken; NFL und NBA mit den besten Spielern; BBL mit Topscorer, bei den Baskets und Spielen mit 👍 mit besten Werfern, Rebounds, Assists und Dreiern;
  Rennen mit den ersten drei.
- **Freie BBL-Spiele** (Sport Bild Stream) stehen jetzt dabei, auch beim nächsten Spiel der Baskets.
- Eine Tagesseite von sportschau.de für alle Sportarten statt zwei. Neu: easycredit-bbl.de und ESPN für NBA und Fußball. Torschützen lädt die App nach, die Ausgabe wartet
  nicht darauf. Kein neuer Java-Code. 15 neue Selbsttests (270).

## 2.16 (2026-12-25)

- **Wie gut sind die Teams?** Unter jedem anstehenden Spiel steht die Bilanz: in der NFL etwa „11-3 gegen 12-2“, sonst Tabellenplatz
  und Bilanz beider Teams, etwa „Platz 16 (3-9) gegen Platz 1 (11-1)“. Im DFB- und BBL-Pokal der Platz in der Liga.
- **Worum geht es?** Neben dem Wettbewerb steht die Runde: Spieltag, Achtelfinale, Halbfinale, NFL-Woche, Playoffs oder Super Bowl.
- **WM und EM** im Fußball und Basketball mit Runde, etwa „Fußball-WM, Halbfinale“. Qualifikation, Nations League und Testspiele nur mit Deutschland.
- **Spitzenspiel und Kellerduell** werden nach Tabelle erkannt. Spitzenspiele, Halbfinals und Finals rücken in der Auswahl nach oben.
- Tabellen von sportschau.de, nur für Wettbewerbe mit Spielen und höchstens alle 3 Stunden; die Ausgabe wartet nicht darauf.
  Kein neuer Java-Code. 9 neue Selbsttests (255).

## 2.15 (2026-12-25)

- **Neuer Tab „Sport“** mit allen Spielen des Tages: Würzburg Baskets, BBL, EuroLeague, EuroCup, Bundesliga, DFB-Pokal, Europapokal,
  internationale Spitzenspiele und NFL, mit Uhrzeit und Sender oder Stream. Spiele bis 6 Uhr früh zählen noch zum Tag. Darunter die
  Ergebnisse seit gestern. Beim Öffnen lädt er nach, wenn der Stand älter als 15 Minuten ist.
- **Sport heute** am Ende der Ausgabe (auch Kurz- und Feierabend-Ausgabe): nur die drei wichtigsten Spiele, das Ergebnis der Baskets
  und an spielfreien Tagen ihr nächstes Spiel.
- **👍/👎 je Spiel** im Tab lernt Wettbewerb und Teams, wirkt ab dem nächsten Abruf und verblasst mit 3 % pro Tag. Würzburg ist immer dabei.
- **Sender** nach Rechtelage 2026/27; frei empfangbare Spiele aus dem Stream-Kalender. Ist der älter als 3 Tage, steht das dabei.
- Abschaltbar unter Themen → Einstellungen. MORGENBLATT-Zeile unverändert, kein neuer Java-Code. 14 neue Selbsttests (246).

## 2.14 (2026-12-23)

- **Wissensspeicher befragen**: „Frag deine Zeitung“ sucht in 14 Tagen, 3 Monaten oder allem, was gesammelt ist; die Wahl bleibt.
- **Gelesenes zuerst**: Treffer tragen „gelesen“ oder 👍 und stehen vor bloß Gezeigtem. Die beste Meldung ist immer dabei.
- **Antwort mit Quellen**: Gemini Nano nennt hinter jeder Aussage die Nummer der Meldung, antippen öffnet sie. Nummern ohne Meldung
  fallen weg. Von bis zu 3 gelesenen Artikeln bekommt Nano auch die passende Textstelle.
- **Text** an einem Treffer zeigt den gespeicherten Artikel, auch wenn der Link tot ist.
- **Themenseite**: ein Thema nach Monaten, erst das Gelesene, auf Wunsch alles Gezeigte, an Fundus übergebbar. Der Name einer Rubrik
  zeigt die ganze Rubrik.
- **Größe und Löschen** unter Themen → Einstellungen. Gelöschtes kommt beim nächsten Abgleich nicht zurück; das Gedächtnis der letzten
  14 Tage bleibt.
- In großen Beständen (ab 600 Meldungen) steigt die Treffer-Schwelle von 0,07 auf höchstens 0,09, damit weniger Zufälliges auftaucht.
- MORGENBLATT-Zeile unverändert, kein neuer Java-Code. 9 neue Selbsttests (232).

## 2.13 (2026-12-23)

- **Kurzausgabe**: oben wählst du 2, 5 oder 15 Minuten oder die ganze Zeitung, ohne neuen Abruf; die letzte Wahl bleibt. 2 Minuten:
  Neues aus den Lagebildern und höchstens 5 Meldungen in je einem Satz. 5 Minuten: höchstens 8 Meldungen mit Anriss, dazu Zahlen,
  Briefing und Lage. 15 Minuten: alle Meldungen und dazu Artikel oder der Text des Tages, soweit die Zeit reicht. Vorlesen richtet sich danach.
- **Weggelassenes schadet nicht**: es gilt nicht als übersprungen, darf am nächsten Tag noch kommen und zählt nicht als bekannt.
- **Lernen durch Lesen**: es zählt die Lesezeit im Verhältnis zur Länge, in der App und im Browser, statt das bloße Öffnen. Unter 8
  Sekunden zählt nichts. Unter „Themen“ steht, was du in 7 Tagen gelesen hast.
- **Daumen haben Vorrang**: ein 👍 oder 👎 nimmt das still Gelernte zur selben Meldung zurück (bisher zählte beides).
- **Warum für dich**: bei höchstens drei Meldungen schreibt Gemini Nano einen Satz zum Bezug, nur bei echter Verbindung (Lagebild,
  Fundus-Notiz, Gelesenes, Verfolgtes, Stichwort). Ratschläge zu Kauf oder Verkauf fallen weg. Abschaltbar.
- MORGENBLATT-Zeile: Format unverändert. Nach einer Kurzausgabe nennt sie die dort gezeigten Meldungen; „gelesen“ heißt jetzt ab 8 Sekunden.
- Kein neuer Java-Code. 12 neue Selbsttests (223).

## 2.12 (2026-12-23)

- **Lagebilder lernen aus deinen Korrekturen**: „Passt nicht“ und das neue **„Gehört zu …“** (⋯ an der Meldung, auch zum Verschieben)
  sind Beispiele. Jedes Lagebild stellt daran seine eigene Schwelle ein (0,07 bis 0,15) und lässt weg, was einem abgelehnten
  Beispiel ähnlicher ist als den passenden. Auf der Lagebild-Seite steht, was es gelernt hat.
- **Stand ohne die falsche Meldung**: nach einer Korrektur schreibt Gemini Nano Stand, Fragen und das Neue von heute neu, die
  Zeitleiste wird bereinigt. Bisher blieb Falsches im Text stehen.
- **Rückfrage bei Grenzfällen**: „Gehört das zu …?“ mit Ja und Nein unter „Lage heute“, höchstens eine am Tag.
- **Feierabend-Ausgabe** übernimmt die Korrekturen. Stichwörter, die nur in abgelehnten Meldungen vorkamen, lösen keine
  Benachrichtigung mehr aus.
- **Wissensspeicher sammelt ab jetzt**: was in deinen Ausgaben stand, bleibt auf dem Gerät, auch nach 14 Tagen, mit Daumen und
  Kurzfassung; von Gelesenem auch der Text. Die vorhandenen 14 Tage kommen beim ersten Start hinein. Fragen kannst du ihn ab 2.14.
- Unverändert: Format der MORGENBLATT-Zeile, kein neuer Java-Code. 13 neue Selbsttests (211).

## 2.11.3 (2026-12-23)

- **Tagesform ohne lockere Ring-Nächte**: Nächte, die in HealthLog (ab 2.18) mit „Ring saß locker“ markiert sind, zählen nicht
  mehr in deinen Schnitt. Ist die letzte Nacht markiert, steht das statt der Werte und des Trainingstipps da.
- Die Markierung kommt an, sobald du zu Morgenblatt zurückkehrst; dafür fragt die App HealthLog öfter (vorher bis zu 3 Stunden Pause).
- 4 neue Selbsttests (198).

## 2.11.2 (2026-12-22)

Prüfrunde: Tempo und Fehler, keine neuen Funktionen.

- **Viel schneller**: doppelte Meldungen werden über einen Wortindex gefunden statt jede mit jeder zu vergleichen. Mit vollem
  Vorrat (2500 Meldungen, gedrosselter Prozessor) dauert eine Ausgabe 1,4 s statt 33 s, ein Daumen am Sonntag 0,7 s statt 23 s.
- **Aktualisieren verliert nichts mehr**: Feierabend-Ausgabe, „Du bist durch“ (Serie, Health-OS) und das Neue vom Morgen in
  „Lage heute“ bleiben am selben Tag erhalten.
- **Ohne Netz** entsteht keine leere Morgen- oder Feierabend-Ausgabe mehr, beim nächsten Öffnen wird neu versucht. Auch der
  Text des Tages wird dann nachgeholt.
- **Gemini Nano macht weiter**: wurde die App mittendrin verlassen oder war Nano noch nicht bereit, holt sie den Rest nach.
  Ein Nano-Fehler steht nicht mehr als „nichts Neues“ im Lagebild.
- **Archiv**: die Obergrenze des Vorrats löscht keine Meldungen mehr, die in den letzten 14 Ausgaben stehen oder bewertet sind.
  Meldungen ohne Datum (Webseiten ohne Feed) kommen nach 10 Tagen nicht als neu zurück.
- **Umlaute**: `&uuml;` und ähnliche Zeichen in Anrissen werden richtig gelesen („München“ statt „M nchen“), auch Emojis.
- **Wächter, Feierabend- und Morgen-Benachrichtigung** (Android): Zeichen wie `&#8222;` werden entschlüsselt, Bekanntes wird dadurch
  zuverlässiger erkannt. Ein Lauf ohne Netz meldet danach keine alten Meldungen als neu.
- Termin-Radar: „am Donnerstag“ in einer Meldung vom Freitag gilt als vergangen. Quellen-Hausmeister: Blogs erst nach 21 stillen Tagen.
- Kurse: fehlt die Tagesveränderung bei Yahoo, zählt der Vortag statt des Stands vor 5 Tagen. Voller Speicher wird gemeldet.
- Unverändert: Format der MORGENBLATT-Zeile. 9 neue Selbsttests (194), jetzt auch in der Zeitzone Tokio grün.

## 2.11.1 (2026-12-17)

- **Feierabend-Ausgabe als eigene Ausgabe**: nach dem Holen zeigt „Heute“ nur noch sie (Kopfzeile „Feierabend-Ausgabe“):
  je bewegtem Lagebild das Neue und die Meldungen, dazu „Seit heute früh“ mit den bis zu 5 wichtigsten neuen Meldungen,
  die Termine von morgen und „Schönen Feierabend“. „Zur Morgenausgabe“ wechselt zurück, dort führt ein Balken wieder hin.
- Feierabend-Ausgabe auch, wenn morgens nach 18 Uhr noch einmal aktualisiert wurde (zählt die erste Ausgabe des Tages);
  „Holen“ geht nach der Uhrzeit immer.
- Bild des Tages: der gewählte 👍/👎 ist jetzt sichtbar markiert.

## 2.11 (2026-12-17)

**Termin-Radar, Feierabend-Ausgabe, Sonntagsausgabe.**

- **Termin-Radar**: sammelt kommende Termine aus den Meldungen deiner Ausgaben (10 Tage) und Lagebilder: Termin-Wort
  (Wahl, Zinsentscheid, Start/Keynote, Urteil, Gipfel, Quartalszahlen, Frist, Streik, Finale) plus Datum in den nächsten
  60 Tagen („18. Dezember“, „18.12.“, „December 18“, „am Donnerstag“ ab dem Tag der Meldung, „morgen“). Doppelte aus
  mehreren Quellen werden zusammengeführt. Karte „Termin-Radar“ in der Ausgabe (heute, morgen, bis 7 Tage), ganze
  Liste im Archiv, ✕ = kein Termin für mich. Erinnerung am Vortag über die Feierabend-Ausgabe.
- **Feierabend-Ausgabe**: ab 18 Uhr (einstellbar) oben in der Ausgabe nur, was seit morgens neu zu deinen Lagebildern
  kam (Bedeutung wie morgens, sonst Stichwörter; höchstens 3 je Lagebild), Gemini Nano schreibt es ins Lagebild, dazu
  die Termine von morgen. Neuer Android-Wecker `MbEvening.java` (eine Benachrichtigung, nur wenn es etwas gibt).
  Öffnen nach der Uhrzeit holt sie automatisch, „Neu holen“ ergänzt. Was abends kam, fehlt am nächsten Morgen.
- **Sonntagsausgabe**: sonntags oben deine Woche in Lagebildern (Wendepunkte der 7 Tage), Lesestoff (Texte des Tages
  und 👍, Ungelesenes zuerst) und ein Quiz mit 3 Fragen zum Gelesenen (Gemini Nano; ohne Nano Lückentext aus den
  Schlagzeilen). Ersetzt den Hinweis auf den Wochenrückblick, Kopfzeile „Sonntagsausgabe“.
- Lagebild-Zeitleiste: kommt am selben Tag noch etwas dazu (Feierabend, Aktualisieren), wird es angehängt statt ersetzt.
- Unverändert: MORGENBLATT-Zeile für Health-OS.
- 18 neue Selbsttests (185).

## 2.10 (2026-12-16)

**Bild des Tages und Text des Tages.**

- **Bild des Tages** als Kachel oben in der Ausgabe (nach den Zahlen des Morgens): abwechselnd das Astronomie-Bild
  der NASA (APOD, seit 2025 auf science.nasa.gov, RSS „APOD Basic“) und das Bild des Tages von Wikimedia Commons
  (über den Wikipedia-Feed, Beschreibung auf Deutsch, mit Urheber und Lizenz). Englische NASA-Texte übersetzt und
  kürzt Gemini Nano auf dem Gerät, ohne Nano stehen zwei englische Sätze da. Videos werden übersprungen, fällt eine
  Quelle aus, kommt die andere. 👍/👎 am Bild: wer 2 Punkte vorn liegt, kommt an 2 von 3 Tagen. Tipp aufs Bild zeigt es
  groß mit dem ganzen Text. Einstellung: abwechselnd / NASA / Wikimedia / aus. Morgens vorab geholt.
- **Text des Tages** vor „Du bist durch“: der eine lange Text (mind. 5 Min, sonst 3 Min) aus der neuen Rubrik
  **„Lesestoff“** (One Useful Thing, Import AI, Simon Willison, Our World in Data, Noahpinion; eigene Blogs dort
  hinzufügen) und den Langtext-Quellen Lifespan.io, Fight Aging!, Spektrum, Quarks und scinexx, der am besten zu
  deinen Daumen passt (Blogs zählen für die Rubrik, zu der ihre Stichwörter passen; Texte bis 9 Tage, altern langsam).
  Mit Lesezeit, „weil: …“, 📖 Lesen (Text schon geladen), Daumen, Fundus. Englische Texte fasst Gemini Nano in zwei
  deutschen Sätzen zusammen. Kommt nie zweimal, nicht aus der heutigen Ausgabe, Bezahl-Beiträge fallen weg.
- „Lesestoff“ ist keine Rubrik der Ausgabe (kein Nachschlag, nicht im Claude-Auftrag). Neue Seed-Quellen und das neue
  Thema kommen per Migration (`SEED_VER` 3).
- X/Twitter bleibt draußen (kein bezahlbarer Zugang). Unverändert: MORGENBLATT-Zeile für Health-OS, Lagebilder.
- 13 neue Selbsttests (167).

## 2.9 (2026-12-16)

**Lagebilder**: aus der Zeitung, die jeden Morgen neu anfängt, wird eine, die Geschichten über Wochen versteht.

- Je Geschichte eine Seite mit **Stand** (höchstens 5 Sätze, Gemini Nano), **Zeitleiste** der Wendepunkte (je Eintrag
  Tag und Quellen-Links) und **offenen Fragen**. Bleibt, solange die Geschichte lebt, nicht nur 14 Tage wie das Gedächtnis.
- **Jeden Morgen** nach dem Gedächtnis-Lauf: Meldungen der Ausgabe werden zugeordnet (Bedeutung: Mittel der zwei nächsten
  der letzten 10 Meldungen des Lagebilds über der Schwelle `LAGE_THR` 0,10; Stichwort-Treffer wie beim Verfolgen als
  Rückfall), dann schreibt Nano nur das Neue hinein oder sagt „nichts Neues“ (die Meldung klappt dann ein). Über 8
  Zeitleisten-Einträge werden die ältesten 4 zu einer Zeile „Vorgeschichte“. Ohne Nano: Zeitleiste aus den Schlagzeilen.
- **„Lage heute“** oben in der Ausgabe, Etikett „🗺 Lage: …“ an der Meldung, Tipp öffnet das Lagebild.
- **Entstehen**: Vorschlag, wenn eine Geschichte an 3 Tagen in deiner Zeitung stand („Anlegen“ / „Nein danke“, abgelehnte
  kommen nicht wieder); ⋯ → „Lagebild anlegen“ (holt frühere Meldungen aus dem Gedächtnis dazu); „Geschichte verfolgen“
  legt auch eins an.
- **Pflege**: ✕ bzw. ⋯ → „Passt nicht zu diesem Lagebild“ nimmt eine Meldung heraus und hält sie draußen. Nach 3 Wochen
  ohne Neues ruht ein Lagebild (wacht bei neuer Meldung auf), höchstens 8 aktive. „Beenden“ löscht es.
- **Anschlüsse**: Vorlesen liest nach „Heute wichtig“ die Lagebilder mit Neuem; das Lagebild selbst lässt sich vorlesen,
  teilen und an Fundus schicken. „Was bisher geschah“ nimmt bei Lage-Meldungen den Stand des Lagebilds. „Frag deine
  Zeitung“ bekommt passende Lagebilder als Hintergrund. „Geschichten der Woche“ zeigt nur noch Geschichten ohne Lagebild.
- Unverändert: MORGENBLATT-Zeile für Health-OS, Meldungsliste für Fundus.
- 13 neue Selbsttests (154). Schwellen müssen am Gerät mit echten Meldungen nachgeeicht werden.

## 2.8 (2026-12-13)

Sechs Ideen aus dem Vergleich mit anderen Nachrichten-Apps, alle auf dem Gerät:

- **Vorlesen** (wie Googles Daily Listen, aber offline): „🔊 Vorlesen“ über den Meldungen liest Begrüßung, Wetter,
  „Heute wichtig“ und die Meldungen der Ausgabe (Titel + Kurzfassung bzw. Anriss) mit der Android-Sprachausgabe vor,
  deutsche Offline-Stimme bevorzugt, liest auch bei ausgeschaltetem Bildschirm weiter, Musik wird leiser. Die gerade
  gelesene Meldung ist umrandet; ⏭ springt weiter. „Nichts Neues“ wird übersprungen. Neu: `MbSpeak.java`.
- **Stummwörter** (wie Feedlys Mute Filters): Meldungen mit diesen Wörtern im Titel oder Anriss kommen nicht mehr
  in die Ausgabe. Eingabe unter Themen → Einstellungen oder per Tipp auf ein Wort unter ⋯ an der Meldung.
- **Wächter tagsüber** (wie Inoreaders Monitoring Feeds): um 10, 13, 16 und 19 Uhr holt Android die Feeds (höchstens 40)
  und sucht Neues zu verfolgten Geschichten und zu Wächter-Wörtern; höchstens zwei Benachrichtigungen am Tag. Die Treffer
  stehen oben in der Ausgabe („Wächter“), bis neu geholt wird. Wächter-Wörter heben Meldungen auch in der Ausgabe (+1).
  Läuft nur, wenn es etwas zu bewachen gibt. Neu: `MbWatch.java`.
- **Was dir entgeht** (wie Ground News „Blindspot“, nur gegen die eigene Blase): Geschichten der letzten 7 Tage, die
  mindestens 3 Quellen brachten, die aber nie in deiner Ausgabe standen, weil dein Gelerntes sie um mindestens einen Punkt
  gedrückt hat, mit dem Grund („gedrückt von „dschungelcamp“ −1,5“). Sonntags in der Ausgabe, immer im Archiv unter
  „Deine Woche“. „👍 doch interessant“ zählt wie ein halber Daumen, „✕ passt so“ blendet aus.
- **Erklär-Knöpfe** (wie Particle „5Ws“ und Kagi News „Hintergrund“): ⋯ an der Meldung → „✨ 5 W“ (Gemini Nano beantwortet
  wer, was, wann, wo, warum aus dem Artikeltext) und „✨ Was bisher geschah“ (frühere Meldungen derselben Sache aus dem
  Gedächtnis, Nano fasst sie zusammen, nichts dazu erfunden).
- **Webseiten ohne Feed als Quelle** (wie FreshRSS „Website scraping“): unter Themen → „+ Quelle“ geht jetzt auch eine
  normale Webseite. Bietet sie selbst einen Feed an, nimmt die App den (z. B. vgem-bergtheim.de → /feed/). Sonst erkennt
  sie die Meldungen als Links auf Artikel derselben Seite mit richtigem Titel (ohne Navigation, Impressum, PDFs) und zeigt
  vorher eine Vorschau; an der Baskets-Newsseite wurden so 24 Meldungen erkannt. Was beim ersten Abruf schon da ist, zählt
  als alt; neue Links kommen ab dem Tag, an dem sie auftauchen. Quelle trägt `page: true` (optional `sel` = CSS-Selektor).
- 19 neue Selbsttests (141). Build: `MbSpeak`, `MbWatch`, Empfänger `MbWatch`, Sichtbarkeit der Sprachausgabe (`TTS_SERVICE`).

## 2.7.4 (2026-12-11)

- **Frag deine Zeitung:** nach den echten Gerätewerten aus 2.7.3 (Verge 0,08, „Bilanzen … NVIDIA“ 0,05): Gibt es einen echten Bedeutungs-Treffer (ab 0,07), zählen Ein-Wort-Treffer gar nicht mehr; Wörter helfen nur noch, wenn nach Bedeutung nichts klar passt (z. B. „Neues zu Bitcoin?“) oder zwei Suchwörter in der Schlagzeile stehen. Selbsttest 122 (mit genau diesen Werten).

## 2.7.3 (2026-12-11)

- **Frag deine Zeitung:** auch 2.7.2 ließ am Handy „Bilanzen & Termine: Tesla, NVIDIA …“ durch (Werte am Gerät anders als in der Browser-Messung). Treffer müssen jetzt bis auf 0,03 an den besten heranreichen (vorher 0,05), Wort-Treffer bis 0,03 an den besten Wort-Treffer (ohne Ausnahme für zwei Wörter). Jede Quelle zeigt klein ihre Passung („· 0,05“), damit sich am Gerät nachjustieren lässt. Selbsttest 121.

## 2.7.2 (2026-12-11)

- **Frag deine Zeitung:** 2.7.1 griff am Handy nicht, weil die englische Verge-Meldung nach Bedeutung nur ~0,05 erreicht (unter 0,07) und damit wieder die Wort-Regel für beide „Nvidia“-Treffer galt. Jetzt zählen Wort-Treffer nur bis 0,03 unter dem besten Wort-Treffer; „Bilanzen & Termine: Tesla, NVIDIA …“ (~0) fällt weg. Die „Compliance-Richtlinie“ in Nanos Antwort stand tatsächlich im Verge-Anriss. Selbsttest 121.

## 2.7.1 (2026-12-11)

- **Frag deine Zeitung genauer** (nach dem ersten Test am Handy: zur Nvidia-Schmuggel-Frage kam auch „Bilanzen & Termine: Tesla, NVIDIA …“, und Nano erfand eine „Compliance-Richtlinie“). Bloße Wort-Treffer zählen nur noch, wenn es keinen echten Bedeutungs-Treffer gibt oder zwei Suchwörter passen oder die Bedeutung ab 0,05 liegt. Nano-Auftrag strenger: nur was in den Meldungen steht, nichts dazu erfinden, unpassende Meldungen weglassen, 1–3 Sätze. Selbsttest 120.

## 2.7 (2026-12-11)

- **Frag deine Zeitung** (oben im Archiv): Frage tippen, die App sucht in den Meldungen der letzten 14 Tage aus dem Gedächtnis nach Bedeutung (Frage-Vektor minus Grundlinie, Schwelle 0,07, geeicht an echten Fragen) plus Suchwörtern in der Schlagzeile (zählen ab 0,02). Gemini Nano fasst die Treffer in 2–4 Sätzen zusammen (ohne Kauf-/Verkaufsempfehlung), darunter die Quellen mit Tag. Ohne Treffer ehrlich „nichts“. `askRank`, `askWords`, `askPrompt`, `askPaper`; 3 neue Selbsttests (119).

## 2.6 (2026-12-11)

- **Wochen-Geschichten aus dem Gedächtnis**: Geschichten, die an mehreren Tagen in deinen Ausgaben
  standen, werden nach Bedeutung erkannt (auch über Quellen und Sprachen), mit Zeitleiste
  („Di → Mi“). Wochenend-Magazin oben die drei wichtigsten, Archiv bis zu sechs. „Stand der Dinge“
  schreibt Gemini Nano ohne Knopfdruck. Schwelle MEM_STORY 0,10 (Nvidia-Schmuggel 8.→9.12. = 0,106).
- **Meldungsliste für Fundus**: Titel, Link, Quelle, Tag und Vektor der Meldungen deiner Ausgaben
  der letzten 14 Tage (MbNews-Provider, nur Daniels Apps) – Fundus 2.14 zeigt damit „Neu in Morgenblatt“.

## 2.5.1 (2026-12-11)

- Fundus-Treffer strenger („Dipbach-Ministrantinnen“ unter Arena- und Bayern-Meldungen): Karten, die
  zu vielem ein bisschen passen, werden abgewertet (CSLS statt Grundlinie); ohne gemeinsames seltenes
  Stichwort braucht es deutlich mehr Nähe; jede Karte höchstens einmal pro Ausgabe.

## 2.5 (2026-12-11)

- **Gedächtnis – nur was neu ist**: Bedeutungsmodell multilingual-e5-small auf dem Gerät (wie
  Fundus). Nach dem Öffnen liest es ~20 s im Hintergrund mit: Geschichten, die du schon kennst,
  klappen ein („Nichts Neues“) oder zeigen nur das Neue („🆕 Neu seit Do“, Gemini Nano);
  dieselbe Geschichte aus mehreren Quellen wird eine Meldung (auch Deutsch/Englisch); frei
  gewordene Plätze bekommt, was inhaltlich am besten zu deinem 👍 passt („passt zu dir“).
  Erster Start lernt die Ausgaben der letzten 5 Tage. Abschaltbar.
- **Wissen trifft Nachrichten**: „🔖 passt zu deiner Notiz …“ unter Meldungen, die zu einer
  Fundus-Karte passen (ab Fundus 2.13), Tipp öffnet die Karte in Fundus.
- **Blickwinkel**: Nano sagt in einem Satz, worin sich die Quellen einer Geschichte unterscheiden.
- Technisch: Seite läuft jetzt unter https://appassets.androidplatform.net (AssetHost, wie
  Fundus); einmaliger Umzug der Daten aus der alten file://-Adresse (MbMigrate, migrate.html).
  APK ~140 MB (Modell).

## 2.4 (2026-12-10)

- **KOSPI** in der Kursübersicht (Tech-Indikator: Samsung, SK Hynix, Chip-Zyklus).
- **Warum bewegt sich das?** Tipp auf eine Kurs-Kachel: passende Meldungen der letzten 36 h,
  Gemini Nano erklärt die Bewegung in höchstens zwei Sätzen (ohne Empfehlung oder Prognose).
- **Termine des Tages**: wichtige Wirtschaftsdaten aus USA und Euroraum (ForexFactory, höchstens
  alle 20 h geholt) und Quartalszahlen großer US-Firmen ab 50 Mrd. $ (Nasdaq-Kalender).
- **Tagesform** ganz oben: Readiness, Schlaf, HRV, Ruhepuls frisch über HealthLog (ab 2.5)
  von Oura, mit Kurzanalyse gegen den Schnitt der 14 Nächte davor (feste Regeln).

## 2.3 (2026-12-09)

- **Wetter für Bergtheim** als erste Zeile der Zahlen des Morgens (Open-Meteo): Tiefst- und
  Höchstwert, Wetterlage, Regenmenge mit Wahrscheinlichkeit, „nass ab … Uhr“, Böen ab
  50 km/h; nach 18 Uhr für morgen. Amtliche DWD-Warnungen (Bright Sky) als eigene Zeile.
  Wetter und Kurse einzeln abschaltbar.
- **Prime-Topspiel**: Der Stream-Kalender meldet dienstags bei CL-Spielen deutscher Teams
  „vielleicht Prime Video (Dienstags-Topspiel)“; Morgenblatt zeigt das ehrlich als „vielleicht“.
- **Wochenend-Magazin** (Sa/So, abschaltbar): etwa 70 % der Meldungen, höchstens zwei pro
  Thema, bis 72 h alt; Podcasts, Wissen und lange Texte nach vorn, Ticker nach hinten;
  oben die Geschichten der Woche mit Dossier.
- **Quellen-Hausmeister** unter Themen: Quellen, die seit 3 Tagen nicht erreichbar sind, seit
  7 Tagen nichts Neues bringen oder oft weggeklickt werden (Gewicht ≤ −1), mit Stummschalten,
  Behalten (ruht 14 Tage) und Ersatz.

## 2.2 (2026-12-09)

- **Lernen ohne Daumen**: Lesemodus (0,4), bis unten gelesen (0,3), Original geöffnet (0,4),
  ✨ Kurz (0,3) und 🔖 Fundus (0,6) zählen wie ein Teil-👍, je Meldung höchstens ein ganzer.
  Was in einer zu Ende gelesenen Ausgabe ganz unbeachtet blieb, zählt am nächsten Tag
  leicht dagegen (0,1; bei Überraschungen ohne Rubrik-Abzug). Ein Daumen hat Vorrang.
  Unter Themen: „Aus deinem Lesen“.
- **Heute im Free-TV oder bei Prime** (📺 in den Zahlen des Morgens): aus dem eigenen
  Stream-Kalender alle Spiele des Tages, die in Deutschland frei laufen (ARD, ZDF, RTL,
  Sat.1 …) oder bei Prime Video gelistet sind.
- **Health-OS**: Nach dem Durchlesen liefert Morgenblatt still eine MORGENBLATT-Zeile an
  HealthLog (ab HealthLog 2.4, Debrief-Skill kennt das Format).
- **Geschichten der Woche** im Archiv: verfolgte Geschichten und mehrfache Fortsetzungen
  als Zeitleiste der Woche, mit „✨ Dossier schreiben“ (Gemini Nano) und „🔖 an Fundus“;
  auch im geteilten Wochentext.

## 2.1 (2026-12-08)

- **Zahlen des Morgens** ganz oben: MSCI World, DAX, Nasdaq 100 (Yahoo), Bitcoin und
  Ethereum (CoinGecko) mit Tagesveränderung; FC Bayern (OpenLigaDB: Ergebnis mit
  Torschützen, laufendes und nächstes Spiel, nur Männer); die Deutschen in der NBA
  (ESPN-Spielprotokoll: Punkte, Rebounds, Assists, Minuten); Baskets aus der jüngsten
  Main-Post-Schlagzeile mit Spielstand (keine freie Ergebnis-Schnittstelle). Abschaltbar
  unter Themen; die Adressen holt auch der 7-Uhr-Vorababruf.
- **Heute wichtig**: Gemini Nano schreibt beim Öffnen ein Briefing in vier bis fünf
  Sätzen aus den Meldungen der Ausgabe, auf dem Gerät.
- **Geschichten verfolgen**: „Fortsetzung“ markiert Meldungen, deren Geschichte in den
  letzten vier Tagen schon in der Ausgabe stand (mit „vorher: …“). Im ⋯-Menü
  „Geschichte verfolgen“: passende Meldungen bekommen Vorrang und die Marke „Verfolgt“,
  bis zehn Tage nichts Neues kommt. Liste unter Themen.
- **Lesemodus** 📖: Nach dem Abruf holt die App die Artikeltexte der Ausgabe vorab
  (📖 wird grün), dann sind sie auch im Funkloch lesbar. Text in großer Schrift, Original
  per Knopf. Die Kurzfassung nutzt den vorab geholten Text.
- **Du bist durch**: Am Ende eine Karte mit Meldungen, Lesezeit, Tagen in Folge und der
  nächsten Ausgabe, sobald man unten angekommen ist.

## 2.0 (2026-12-08)

- **Morgenausgabe um 7 Uhr** (Zeit einstellbar): das Handy holt die Feeds vorab im
  Hintergrund und meldet „Dein Morgenblatt ist da“ mit den ersten Schlagzeilen. Beim
  Öffnen ist die Zeitung sofort fertig („X schon morgens geholt“). Native Teile:
  `MbMorning` (AlarmManager, Neustart-fest), Berechtigung für Benachrichtigungen.
- **In Fundus merken**: 🔖 schickt Titel und Link direkt an Fundus, sonst Teilen-Menü.
- **Kurzfassungen mit Gemini Nano** auf dem Gerät („✨ Kurz“, drei Sätze auf Deutsch),
  nichts verlässt das Handy. Status und Modell-Download unter Themen.
- **Überraschungen**: standardmäßig 3 statt 1, einstellbar 0–5, passen sich an die
  Daumen für „Zum Schluss“ an. Fünf neue Quellen dafür: Spektrum.de, scinexx, Quarks,
  tagesschau Ausland, NASA. Jede Überraschung aus einer anderen Quelle.
- **Wochenrückblick** im Archiv (👍/ok/👎, gelesene Tage, Lieblingsthemen) mit
  „Als Text teilen“; sonntags ein Hinweis in der Ausgabe.
- **Aufbau**: „Auf einen Blick“ oben (die stärkste Meldung je Rubrik), Rubrik-Sprungleiste,
  Bild zur ersten Meldung jeder Rubrik, höchstens 2 Meldungen pro Quelle und Rubrik.
- Fix: numerische HTML-Entities (`&#8211;`) wurden nicht repariert.

## 1.2 (2026-12-07)

- Aktualisieren stellt die Ausgabe neu zusammen: neue Meldungen kommen hinein,
  wenn sie wichtiger sind, und tragen ein grünes „Neu“. Die Kopfzeile sagt ehrlich,
  ob es etwas Neues gab („nichts Neues seit …“).
- „Ausgabe neu zusammenstellen“ heißt jetzt „Andere Auswahl (ohne schon Gezeigtes)“:
  alles, was heute schon in der Ausgabe stand, bleibt draußen, es kommen die nächstbesten.
- Alte Podcast-Folgen (über 10 Tage) zählen nicht mehr als „neue Meldungen“.
- Bezahlartikel, die 1.0 schon gespeichert hatte, werden beim Start entfernt.

## 1.1 (2026-12-07)

- Bezahlartikel fallen raus: heise+, BTC-ECHO Plus+, Handelsblatt H_PLUS, FAZ /premium/
  (erkannt an den Markierungen im Feed). Main-Post bleibt bewusst drin. Die Kopfzeile
  zeigt, wie viele weggelassen wurden.
- Neuer Knopf „ok“ zwischen 👍 und 👎: passt so, weder mehr noch weniger. Lernt nichts.
- Statusleiste: dunkle Symbole auf dem hellen Papier, helle im Nachtmodus
  (Brücke `setLightBars`).

## 1.0 (2026-12-07)

Erste Version.

- Morgenausgabe aus 30 geprüften RSS/Atom-Feeds in neun Rubriken: KI,
  Börse & ETF, Krypto, FC Bayern, Würzburg Baskets, NBA (die Deutschen),
  Würzburg & Bergtheim, Longevity (Huberman, Rhonda Patrick u. a.) und ein
  Überraschungs-Slot gegen die Filterblase.
- Gleiche Meldung aus mehreren Quellen wird zusammengefasst („in 3 Quellen“).
- 👍/👎 lernt Thema, Quelle und Stichworte; alles verblasst langsam.
  „weil: …“ zeigt, warum eine Meldung oben steht.
- Nachschlag, Aktualisieren, Archiv der Ausgaben.
- Themen-Tab: Gewicht je Rubrik, Quellen an/aus, eigene Quellen und Rubriken,
  Gelerntes einsehen und zurücksetzen.
- Claude-Tab: Ausgabe von Claude einfügen, Auftrag mit Interessenprofil
  kopieren/teilen.
- Teilen (z. B. an Fundus), Quelle stummschalten.
- Native Brücke `MbAndroid` für den Feed-Abruf (einzige App mit
  INTERNET-Berechtigung).
