# **SWE4-Übungen - SS2025 - Übung 7 - Ausarbeitung**

## **Ausbaustufe 3: SOS-DB**
Hier wird nur die Implementierung und Lösungsidee für die Aubaustufe 3 beschrieben.
Die Lösungsideen, Implementierungsdetails und vorige Testergebnisse finden sich in den Dateien SOLUTION-S1 und SOLUTION-S2.
Es wird nicht mehr auf vorige Details eingeganfen.

### **Lösungsidee**
Zur Anbindung einer echten MariaDB-Datenbank statt Mock-Repos wurde eine JDBC-basierte Data-Layer eingeführt.
Dabei werden alle CRUD-Operationen sowie spezifische Relationstabellen (DateOption, Membership, Participation) direkt per SQL über den DriverManager ausgeführt. 
Über eine Reset-SQL-Datei wird vor jedem Testlauf sichergestellt, dass die Datenbank in einem definierten Ausgangszustand ist. 
Dadurch lassen sich Integrationstests gegen die echte DB losgelöst vom Rest der Anwendung durchführen und die Konsistenz der Transaktionen (z. B. beim kompletten Update einer Survey inklusive Options, Teilnehmern und Votes) verlässlich prüfen. 

#### **JdbcUserData**
**Verbindungsmanagement**
Verwaltet eine einzige Connection über DriverManager.getConnection(...), öffnet sie bei Bedarf und schließt sie in close().
**CRUD für Benutzer**
-	getUserWithCredentials(...) liest einen User mit Username/Passwort.
-	getUserInfoByName(...) und getUserInfoByMail(...) liefern Profilinformationen.
-	createUser(...) fügt neue Zeile in die User-Tabelle ein.
-	Existenzprüfungen
-	userNameExists(...) und emailExists(...) prüfen per SELECT 1 ... LIMIT 1, ob ein Benutzername oder eine E-Mail schon vergeben ist.

#### **JdbcSurveyData**
**Verbindungsmanagement**
Ähnlich zu JdbcUserData, aber zusätzlich im updateSurvey(...)-Aufruf temporär auf manuelle Transaktionskontrolle (conn.setAutoCommit(false)) umstellt, um in einem Rutsch die Haupt­tabelle und alle Child-Tabellen zu leeren und neu zu befüllen.
**CRUD für Umfragen**
-	createSurvey(...) legt einen Eintrag in Survey an und ruft anschließend addDateOption, addParticipant und setParticipation auf.
-	getSurveyById(...), getAllSurveys(...) u. a. liefern komplette Domain-Objekte inklusive aller DateOption-, Membership- und Participation-Listen über Helper-Methoden (loadDateOptions, loadParticipants, loadVotes).
-	updateSurvey(...) führt in einer Transaktion folgende Schritte aus:
1.	Aktualisiere Basisdaten in Survey.
2.	Lösche alle Participation, Membership und DateOption-Zeilen zur betreffenden Survey.
3.	Füge neue Optionen, Teilnehmer und Votes ein.
- deleteSurvey(...) löscht in der richtigen Reihenfolge unter Abschalten der Foreign-Key-Prüfung alle zugehörigen Zeilen.
**Hilfsmethoden**
-	findDateOptionId(...) findet zur Zuordnung der Vote-Einträge die korrekte Auto-Increment-ID einer DateOption per Feldvergleich.
-	findDateOptionById(...) und loadDateOptions(...) konstruieren auf Basis der D
### **Testfälle**
Ich habe die Integrationstests so gemacht, dass ich im Endeffekt die Schnittstellen der Repo-Klasse möglichst entkoppelt getestet habe.
Dabei wird für jede Methode getestet, ob die operation das gewünschte Ergebnis in der Datenhaltung bringt.

Diese integrationstests wurden in **JdbcuserDataIntegrationtests** und **JdbcSurveyDataIntegrationTests** untergebracht.

![img_13.png](img_13.png)


