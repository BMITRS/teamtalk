# TeamTalk

- Benjamin Micic (ic25b083@technikum-wien.at)
- Luka Arezina (ic25b132@technikum-wien.at)
- Jonathan Osagie (ic25b507@technikum-wien.at)

Ein firmeninterner Messenger im Stil des MSN Messengers: Mitarbeiter:innen sehen, wer gerade online ist, und können mit einem Klick einen Chat starten. Die Nachrichten laufen über einen eigenen TCP-Server im Firmennetzwerk, ohne externe Dienste.

## Meilensteine

### Must have (Genügend)
- [ ] Login und Online-Liste: Anmeldung mit Namen am Chat-Server, Liste aller Personen, die online sind, aktualisiert sich automatisch
- [ ] Privater Chat in Echtzeit: Person aus der Online-Liste auswählen und chatten, Empfang im Hintergrund-Thread
- [ ] Chatverlauf speichern und laden: Verläufe werden lokal gespeichert und nach dem Login geladen, verständliche Fehlermeldungen

### Should have (Befriedigend)
- [ ] Status (Online, Abwesend, Beschäftigt) neben dem Namen in der Online-Liste
- [ ] Zähler für ungelesene Nachrichten in der Online-Liste
- [ ] Zeitstempel bei jeder Nachricht und Suche im Chatverlauf

### Nice to have (Gut)
- [ ] Gruppenchats mit mehr als zwei Personen und frei wählbarem Namen
- [ ] Kleine Dateien über den Server senden und speichern
- [ ] Anzeige „schreibt gerade ...“

### Overkill (Sehr gut)
- [ ] Anstupsen wie bei MSN: Das Chatfenster beim Gegenüber wackelt kurz
- [ ] Offline-Nachrichten: Der Server speichert Nachrichten und stellt sie beim nächsten Login zu
- [ ] Emoticon-Kürzel wie :) werden als Bild angezeigt

## Starten

1. Server: `ChatServer` (Paket `at.technikum.teamtalk.server`) starten, läuft auf Port 4711.
2. Client: `Launcher` (Paket `at.technikum.teamtalk.client`) starten, oder `mvn javafx:run`.

## Projektstruktur

- `client`: JavaFX-Oberfläche und Controller
- `server`: TCP-Server
- `model`: gemeinsame Klassen wie Nachrichten
