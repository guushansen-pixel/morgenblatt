# Morgenblatt

Eine persönliche Morgenzeitung für Android: jeden Morgen eine feste Ausgabe
mit allem, was dich wirklich interessiert, statt endlos zu scrollen. Die
Meldungen kommen aus RSS-Feeds; was dir gefällt, lernt die App aus 👍/👎.
Alles bleibt auf dem Gerät, es gibt keinen Server, kein Konto und keine
Cloud-KI.

## So funktioniert's

- **Ausgabe**: Beim ersten Öffnen am Tag (ab 4 Uhr) holt die App alle Feeds
  und stellt eine Ausgabe zusammen. Jede Rubrik bekommt zuerst ihre beste
  Meldung, dann wird bis zur gewählten Größe aufgefüllt. Am Ende steht
  „Zum Schluss“ mit Überraschungen außerhalb deiner Themen (Standard 3,
  einstellbar 0–5, passt sich an die Daumen an). Oben steht „Auf einen Blick“
  mit der stärksten Meldung je Rubrik, darunter eine Sprungleiste.
- **Morgenausgabe**: Um 7 Uhr (einstellbar) holt das Handy die Feeds vorab und
  meldet sich mit den ersten Schlagzeilen.
- **Kurzfassung**: „✨ Kurz“ fasst einen Artikel mit Gemini Nano auf dem Gerät
  zusammen (nur in der App, wenn das Modell bereitsteht).
- **Merken**: 🔖 schickt die Meldung direkt an Fundus.
- **Wochenrückblick**: im Archiv, teilbar als Text.
- **Zahlen des Morgens** (2.1): Kurse (MSCI World, DAX, Nasdaq 100, BTC, ETH), FC Bayern,
  die Deutschen in der NBA, Baskets.
- **Heute wichtig** (2.1): Briefing von Gemini Nano über die ganze Ausgabe.
- **Fortsetzung / Verfolgen** (2.1): Geschichten über mehrere Tage, ⋯ → „Geschichte verfolgen“.
- **Lesemodus** (2.1): 📖 liest den Artikel in der App, Texte werden vorab geholt.
- **Du bist durch** (2.1): Abschlusskarte mit Lesezeit und Tagen in Folge.
- **Lernen ohne Daumen** (2.2): Lesen, Öffnen, ✨ und 🔖 zählen als Teil-👍, Übersprungenes leicht dagegen.
- **Free-TV/Prime** (2.2): Spiele des Tages im freien Fernsehen, seit 2.18 direkt von liveonsat.com.
- **Health-OS** (2.2): MORGENBLATT-Zeile still an HealthLog.
- **Geschichten der Woche** (2.2): Zeitleiste und Nano-Dossier im Archiv.
- **Wetter** (2.3): Bergtheim mit DWD-Warnungen in den Zahlen des Morgens.
- **Wochenend-Magazin** (2.3): Sa/So weniger Meldungen, mehr zum Lesen und Hören.
- **Quellen-Hausmeister** (2.3): schlägt tote oder ungeliebte Quellen zum Stummschalten vor.
- **Tagesform** (2.4): Oura-Werte über HealthLog mit Kurzanalyse. Nächte, die in HealthLog mit „Ring saß locker“ markiert sind, zählen nicht (2.11.3).
- **Warum bewegt sich das?** und **Termine des Tages** (2.4): Kurse erklärt, Wirtschaftsdaten und Quartalszahlen.
- **Gedächtnis** (2.5): Bekanntes klappt ein, nur das Neue bleibt; Doppeltes wird eins; Blickwinkel der Quellen.
- **Fundus-Verbindung** (2.5): „passt zu deiner Notiz“; seit 2.6 auch umgekehrt („Neu in Morgenblatt“ in Fundus).
- **Wochen-Geschichten** (2.6): was dich über mehrere Tage begleitet hat, mit Zeitleiste und Stand der Dinge.
- **Frag deine Zeitung** (2.7): Frage tippen, Antwort aus den Meldungen deiner Ausgaben mit nummerierten Quellen. Seit 2.14 über 14 Tage, 3 Monate oder alles, Gelesenes zuerst, dazu eine Themenseite nach Monaten.
- **Vorlesen** (2.8): „🔊 Vorlesen“ liest Wetter, Briefing und die Meldungen mit der Android-Sprachausgabe vor, offline.
- **Stummwörter** (2.8): Meldungen mit diesen Wörtern kommen nicht mehr (Themen → Einstellungen oder ⋯ an der Meldung).
- **Wächter tagsüber** (2.8): um 10, 13, 16 und 19 Uhr sucht Android Neues zu verfolgten Geschichten und Wächter-Wörtern, höchstens 2 Benachrichtigungen am Tag.
- **Was dir entgeht** (2.8): sonntags und im Archiv Geschichten, die viele Quellen brachten, die dein Gelerntes aber gedrückt hat.
- **Webseiten ohne Feed** (2.8): „+ Quelle“ nimmt auch normale Webseiten; angebotene Feeds werden gefunden, sonst Artikel-Links als Meldungen.
- **5 W / Was bisher geschah** (2.8): ⋯ an der Meldung, Gemini Nano beantwortet wer/was/wann/wo/warum oder fasst frühere Meldungen aus dem Gedächtnis zusammen.
- **Lagebilder** (2.9): eine Seite je Geschichte, die dich über Wochen begleitet (Stand, Zeitleiste, offene Fragen). Jeden Morgen ordnet die App neue Meldungen zu und Gemini Nano schreibt nur das Neue hinein; oben in der Ausgabe steht „Lage heute“. Vorschlag nach 3 Tagen, oder ⋯ → „Lagebild anlegen“ bzw. „Geschichte verfolgen“. Übersicht im Archiv. Seit 2.12 lernt jedes Lagebild aus „Passt nicht“, „Gehört zu …“ und einer kurzen Rückfrage am Tag, und der Stand wird nach einer Korrektur neu geschrieben.
- **Kurzausgabe** (2.13): 2, 5 oder 15 Minuten oder die ganze Zeitung, umschaltbar ohne neuen Abruf.
- **Lernen durch Lesen** (2.13): die Lesezeit im Verhältnis zur Länge zählt, sofort Geschlossenes nicht; ein Daumen geht vor.
- **Warum für dich** (2.13): ein Satz von Gemini Nano bei höchstens drei Meldungen, nur bei echter Verbindung zu deinen Themen, Lagebildern, Notizen oder Gelesenem.
- **Wissensspeicher** (2.12, befragen seit 2.14): was in deinen Ausgaben stand, bleibt ohne Frist auf dem Gerät, von Gelesenem auch der Text. Größe und Löschen unter Themen → Einstellungen. Beim Deinstallieren ist er weg.
- **Bild des Tages** (2.10): Kachel oben in der Ausgabe, abwechselnd das Astronomie-Bild der NASA (APOD, englischer Text, Gemini Nano übersetzt) und das Bild des Tages von Wikimedia Commons (deutsche Beschreibung, Urheber und Lizenz). 👍/👎 am Bild lenkt „abwechselnd“ zur Quelle, die dir gefällt (an 2 von 3 Tagen). Tipp aufs Bild zeigt es groß mit ganzem Text. Einstellung: abwechselnd / NASA / Wikimedia / aus.
- **Sport** (2.15): eigener Tab mit allen Spielen des Tages samt Uhrzeit und Sender (Baskets, BBL, EuroLeague, Bundesliga, Europapokal, NFL, WM und EM), Ergebnissen seit gestern und 👍/👎, das Wettbewerbe und Teams lernt. Am Ende der Ausgabe stehen nur die drei wichtigsten Spiele. Seit 2.16 mit Runde, Bilanz oder Tabellenplatz beider Teams und Hinweis auf Spitzenspiele. Seit 2.17 auch Formel 1, Wintersport, Tour de France, Darts-WM, Handball, Eishockey, Tennis und NBA in Auswahl, Ergebnisse mit Statistik (Torschützen, Topscorer, Viertel), und Spiele mit 👍 stehen auch in der Zeitung.
- **Termin-Radar** (2.11): kommende Termine aus den Meldungen deiner Ausgaben und Lagebilder – eine Meldung zählt, wenn ein Termin-Wort (Wahl, Zinsentscheid, Start/Keynote, Urteil, Gipfel, Quartalszahlen, Frist, Streik, Finale) und ein Datum in den nächsten 60 Tagen drinstehen („18. Dezember“, „18.12.“, „December 18“, „am Donnerstag“, „morgen“). Gleicher Tag und gleiche Sache aus mehreren Quellen werden ein Termin. Karte in der Ausgabe (heute, morgen, nächste 7 Tage), ganze Liste im Archiv, ✕ entfernt. Am Vortag erinnert die Feierabend-Ausgabe.
- **Feierabend-Ausgabe** (2.11): ab 18 Uhr (einstellbar 16–21) oben in der Ausgabe nur das, was sich seit der Morgenausgabe in deinen Lagebildern getan hat (Zuordnung wie morgens per Bedeutung, sonst Stichwörter; höchstens 3 Meldungen je Lagebild, Gemini Nano schreibt das Neue ins Lagebild), dazu die Termine von morgen. Android schaut zur eingestellten Stunde in die Schlagzeilen (`MbEvening.java`) und meldet sich nur, wenn es Neues zu einem Lagebild oder einen Termin morgen gibt. Gezeigtes kommt am nächsten Morgen nicht wieder.
- **Sonntagsausgabe** (2.11): sonntags oben deine Woche: Lagebilder mit ihren Wendepunkten der Woche, Lesestoff (Texte des Tages, ungelesene zuerst, und deine 👍) und ein Quiz mit 3 Fragen zum Gelesenen (Gemini Nano, sonst Lückentext aus den Schlagzeilen).
- **Text des Tages** (2.10): am Ende der Ausgabe der eine lange Text (mind. 5 Min Lesezeit) aus den Blogs der Rubrik „Lesestoff“ und den Langtext-Quellen (Lifespan.io, Fight Aging!, Spektrum, Quarks, scinexx), der am besten zu deinen Daumen passt. Blogs zählen dabei für die Rubrik, zu der ihre Stichwörter passen (ein KI-Blogpost bekommt deine KI-Vorliebe). Text liegt schon zum Lesen bereit (📖), englische Texte fasst Gemini Nano in zwei deutschen Sätzen zusammen. Kommt nie zweimal; Bezahl-Beiträge (Substack-Paywall) fallen weg. „Lesestoff“ ist keine Rubrik der Ausgabe: eigene Blogs dort unter Themen hinzufügen.

### Zahlen-Quellen (2.1, kostenlos, ohne Schlüssel)

| Was | Quelle |
|---|---|
| MSCI World (EUNL.DE), DAX, Nasdaq 100 | query1.finance.yahoo.com/v8/finance/chart |
| Bitcoin, Ethereum (EUR) | api.coingecko.com/api/v3/simple/price |
| FC Bayern | api.openligadb.de/getmatchesbyteam/Bayern/1/1 |
| NBA-Deutsche | site.web.api.espn.com/…/athletes/<id>/gamelog (IDs in `NBA_IDS`) |
| Baskets | Schlagzeilen der Rubrik mit Spielstand (BBL-API braucht Anmeldung) |
| Free-TV/Prime heute | liveonsat.com (Deutschland täglich, Europapokal an Spieltagen, höchstens alle 6 Stunden) |
| Sport heute (2.15) | sportschau.de (Tagesseite aller Sportarten, BBL-Spieltag, Tabellen, Spielplan der Darts-WM), site.api.espn.com (NFL, NBA, Torschützen), easycredit-bbl.de (Topscorer, Spielbogen, freie Spiele), liveonsat.com (freie Sender) |
| Bild des Tages (2.10) | science.nasa.gov/feed/apod-basic/ (RSS), de.wikipedia.org/api/rest_v1/feed/featured/JJJJ/MM/TT (Feld `image`) |
- **Bewertung**: Grundwert, plus Rubrik-Gewicht, Quelle, gelernte
  Titelwörter, Stichwort-Treffer der Rubrik und Mehrfach-Quellen, minus Alter
  (Podcasts altern langsamer). Beiwerk wie Rätsel, Galerien und Promi-Klatsch
  rutscht nach unten. Unter jeder Meldung steht „weil: …“.
- **Lernen**: 👍/👎 verschiebt Rubrik (±0,3), Quelle (±0,15) und die ersten
  Titelwörter (±0,2), begrenzt auf ±3. Alles verblasst um 3 % pro Tag.
- **Claude**: Im Claude-Tab den Auftrag kopieren und an Claude geben. Die
  Antwort zwischen `MORGENBLATT-JSON-START` und `MORGENBLATT-JSON-ENDE`
  einfügen, dann erscheint sie als Ausgabe „von Claude“.

## Quellen (Start)

Von Hand geprüft am 2026-12-07, die Überraschungsquellen ab Spektrum am 2026-12-08. „Filter“ heißt, dass nur Meldungen mit
diesen Wörtern genommen werden.

| Rubrik | Quelle | Feed | Filter |
|---|---|---|---|
| KI | The Decoder | https://the-decoder.de/feed/ | |
| KI | heise KI | https://www.heise.de/thema/Kuenstliche-Intelligenz.xml | |
| KI | t3n KI | https://t3n.de/tag/kuenstliche-intelligenz/rss.xml | |
| KI | The Verge AI | https://www.theverge.com/rss/ai-artificial-intelligence/index.xml | |
| KI | TechCrunch AI | https://techcrunch.com/category/artificial-intelligence/feed/ | |
| Börse & ETF | tagesschau Wirtschaft | https://www.tagesschau.de/wirtschaft/index~rss2.xml | |
| Börse & ETF | FAZ Finanzen | https://www.faz.net/rss/aktuell/finanzen/ | |
| Börse & ETF | Handelsblatt Finanzen | https://www.handelsblatt.com/contentexport/feed/finanzen | |
| Börse & ETF | finanzen.net | https://www.finanzen.net/rss/news | |
| Börse & ETF | n-tv Wirtschaft | https://www.n-tv.de/wirtschaft/rss | |
| Börse & ETF | CNBC | https://www.cnbc.com/id/100003114/device/rss/rss.html | |
| Krypto | BTC-ECHO | https://www.btc-echo.de/feed/ | |
| Krypto | Cointelegraph | https://cointelegraph.com/rss | |
| Krypto | Decrypt | https://decrypt.co/feed | |
| FC Bayern | kicker FC Bayern | https://newsfeed.kicker.de/team/fc-bayern-muenchen | |
| FC Bayern | tz FC Bayern | https://www.tz.de/sport/fc-bayern/rssfeed.rdf | |
| FC Bayern | FCBinside | https://fcbinside.de/feed/ | |
| Würzburg Baskets | Main-Post Lokalsport | https://www.mainpost.de/wuerzburg/sport/rss | Baskets, Basketball |
| Würzburg Baskets | Main-Post Sport | https://www.mainpost.de/sport/rss | Baskets |
| NBA | ESPN NBA | https://www.espn.com/espn/rss/nba/news | deutsche Spieler |
| NBA | CBS NBA | https://www.cbssports.com/rss/headlines/nba/ | deutsche Spieler |
| Würzburg | Main-Post Würzburg | https://www.mainpost.de/wuerzburg/rss | |
| Würzburg | Main-Post Stadt Würzburg | https://www.mainpost.de/wuerzburg/stadtwuerzburg/rss | |
| Würzburg | Stadt Würzburg | https://www.wuerzburg.de/rss | |
| Würzburg | Würzburg erleben | https://wuerzburgerleben.de/feed/ | |
| Longevity | Lifespan.io | https://www.lifespan.io/feed/ | |
| Longevity | Fight Aging! | https://www.fightaging.org/feed/ | |
| Longevity | Huberman Lab (Podcast) | https://feeds.megaphone.fm/hubermanlab | |
| Longevity | FoundMyFitness (Rhonda Patrick) | https://podcast.foundmyfitness.com/rss.xml | |
| Überraschung | tagesschau | https://www.tagesschau.de/index~rss2.xml | |
| Überraschung | Spektrum.de | https://www.spektrum.de/alias/rss/spektrum-de-rss-feed/996406 | |
| Überraschung | scinexx | https://www.scinexx.de/feed/ | |
| Überraschung | Quarks | https://www.quarks.de/feed/ | |
| Überraschung | tagesschau Ausland | https://www.tagesschau.de/ausland/index~rss2.xml | |
| Überraschung | NASA | https://www.nasa.gov/feed/ | |
| Lesestoff (2.10) | One Useful Thing (Ethan Mollick) | https://www.oneusefulthing.org/feed | |
| Lesestoff | Import AI (Jack Clark) | https://importai.substack.com/feed | |
| Lesestoff | Simon Willison | https://simonwillison.net/atom/entries/ | |
| Lesestoff | Our World in Data | https://ourworldindata.org/atom.xml | |
| Lesestoff | Noahpinion (Noah Smith) | https://www.noahpinion.blog/feed | |

Deutsche NBA-Spieler (Filter): Schröder, Franz und Moritz Wagner, Theis,
Kleber, da Silva, Hukporti, Bonga, Voigtmann.

**Nicht verfügbar oder bewusst weggelassen**: Bergtheim hat keinen eigenen
Feed und kommt über das Stichwort in den Main-Post-Feeds. Würzburg Baskets,
BR24 Unterfranken, NBA.com, sport1 und zeit.de bieten keinen erreichbaren
Feed. Google- und YouTube-Feeds sind ausgeschlossen, damit keine Daten an
Google gehen. X kostet Geld.

## Daten

`localStorage`, Schlüssel `morgenblatt.{topics,sources,items,editions,weights,reactions,settings,health}.v1`, Lagebilder (2.9) in `morgenblatt.lage.v1`, Bild des Tages (2.10) in `morgenblatt.potd.v1`, Text des Tages in `morgenblatt.tod.v1`, Termin-Radar (2.11) in `morgenblatt.radar.v1`, Sonntags-Quiz in `morgenblatt.sunday.v1`, Feierabend-Ausgabe als `eve` an der Ausgabe des Tages. Gedächtnis (14 Tage) und Wissensspeicher (2.12) in IndexedDB `morgenblatt`, Stores `mem` und `arch`.
Meldungen werden nach 10 Tagen bzw. ab 2500 Stück aufgeräumt.
