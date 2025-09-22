# **SWE4-Übungen - SS2025 - Übungszettel 7**

## **Ausbaustufe 3: SOS-DB**

In dieser Ausbaustufe müssen Sie dafür sorgen, dass die Serverkomponente die
Daten nicht mehr „vergisst“. Verwalten Sie dazu die Daten der Anwendungen
(Benutzer, Umfrage, Abstimmung etc.) mithilfe von JDBC in einer zentralen
relationalen Datenbank.

Achten Sie darauf, dass die Datenbankzugriffsschicht möglichst weitgehend von
den anderen Komponenten der Anwendung getrennt ist. Stellen Sie dazu die gesamte
Funktionalität der Datenbankzugriffsschicht über Interfaces zur Verfügung und
sorgen Sie dafür, dass alle Klassen der Serverkomponente ausschließlich von den
Datenzugriffs-Interfaces abhängig sind.

Testen Sie die Datenzugriffsschicht möglichst entkoppelt vom Rest der Anwendung.

Initialisieren Sie beim Starten der Anwendung die Datenbank mit Testdaten und
führen Sie einen ausführlichen Integrationstest durch. Demonstrieren Sie die
Funktionstüchtigkeit Ihrer Anwendung u. a. für den folgenden durchgängigen
Anwendungsfall:

* _Terminverwaltung:_ Hinzufügen eines neuen Benutzers. 
* _Terminverwaltung:_ Dieser Benutzer loggt sich in die Terminverwaltung ein.
* _Terminverwaltung:_ Erstellung einer neuen Umfrage. An mehrere Benutzer wird
  ein Einladung zu dieser Umfrage geschickt. 
* _Terminumfrage:_ Mehrere
Benutzer geben ihre Terminpräferenzen über die Online-Plattform bekannt.
* _Terminverwaltung:_ Umfrage wird vom Besitzer geschlossen. Er legt auf Basis
  der Rückmeldungen einen Termin fest.
* _Terminverwaltung:_ Überprüfung, ob alle Teilnehmer an der Umfrage
  E-Mail-Benachrichtigung bekommen haben.
* _Terminverwaltung:_ Überprüfung, ob in jeder Phase dieses Workflows der
  Umfragestatus korrekt dargestellt wird.
* _Terminumfrage:_ Überprüfung, ob in jeder Phase dieses Workflows der
  Umfragestatus korrekt dargestellt wird.
