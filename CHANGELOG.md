# Changelog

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
