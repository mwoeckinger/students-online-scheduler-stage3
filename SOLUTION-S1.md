# **SWE4-Übungen - SS2025 - Übung 5 - Ausarbeitung**

## **SOS - Ausbaustufe 1**
Bevor mit der Implementierung begonnen wird, sollte der Aufbau und die Architektur des Programms
skiziert werden. Das macht die Systemdokumentation.

Es wurde sich Für die Verwendung von FXML entschieden. Laut Martin Winkler ist das zulässig wobei keine Garantie dafür gegeben wurde dass sich der Aufwand dadurch verringert.
Bei der Verwendung von F XML ist es laut Übungsleiter auch zulässig die gebastelten Ansichten als Mock up zu verwenden.
Diese hätten sonst mit Figma oder ähnlichen Tools erstellt werden müssen .

#### **Login-View**
![img.png](img.png)
Dieser besteht aus einem Textfeld für den Benutzernamen, einem Passwortfeld und einem Button zum Einloggen.
Außerdem gibt es einen Button zum Registrieren eines neuen Benutzers. Das Passwortfeld ist so eingestellt, dass die Eingabe als Sternchen dargestellt wird.
Zusätzlich wird noch das (selbstgemachte) Logo angzeiugt.

#### **Registrierung-View**
![img_1.png](img_1.png)
Die Registrierung Seite besteht aus Einen Textfeld für vor und Nachnamen sowie einem Textfeld für Benutzernamen E-Mail-Adresse und zwei Passwort Feldern.
Darunter befindet sich ein Registrier Button. Links oben befindet sich der zurück Button mit dem man wieder auf die Login Ansicht kommt.
#### **Haupt-View**
![img_4.png](img_4.png)
Die Hauptansicht ist in drei Teilbereiche aufgeteilt. Es gibt einmal den Header: in diesem wird auf der rechten Seite der eingelegte Benutzer sowie ein Button angezeigt mit dem man sich wieder ausloggen kann.
Dann gibt es die Navigationsleiste welche sich links befindet. Mit dieser kann man zwischen den Kategorien der Umfragen hin und her schalten um einen besseren Überblick zu haben.
Außerdem befindet sich dort auch der Button zum Erstellen einer neuen Umfrage beziehungsweise ein Eingabefeld in dass man die Umfrage ID eingeben kann und ein weiterer Button mit dem man der Umfrage mit der jeweiligen ID beitreten kann.
Der Hauptteil der Ansicht besteht aus der Liste der Umfragen. Jede Umfrage wird in der Liste als Miniaturansicht angezeigt wobei die wichtigsten Details angezeigt werden.
Wenn man selber der Ersteller der jeweiligen Umfrage ist wird auch ein bearbeit Knopf daneben angezeigt.
Für jede Umfrage wird so der Titel die Teilnahmerate das Enddatum und das voraussichtliche Datum des Termins angezeigt.
Beim Klick auf die Umfrage soll man auf die Detailansicht jener kommen.
Unter "Eigene" werden alle Umfragen angezeigt die der eingeloggte Benutzer erstellt hat.
Unter "Offen" werden alle angezeigt die noch nicht abgelaufen sind und an denen der eingeloggte Benutzer teilnehmen kann.
Unter "Abgeschlossen" werden alle angezeigt, die das Enddatum überschritten haben oder die vom Ersteller geschlossen wurden.
Unter Alle werden alle Umfragen angezeigt die es gibt. (für den Benutzer sichtbar sind)
Mit einem grtünen Haken wird angezeigt ob der eingeloggte Benutzer an der Umfrage teilgenommen hat oder nicht.


#### **Detail-View**
![img_3.png](img_3.png)
In Detailansicht können Benutzer die an der Umfrage teilnehmen die wichtigsten Details der Umfrage sehen.
Es werden der Titel, die Beschreibung, der Ort, die Endzeit und die Teilnehmer angezeigt.
DarunterWerden die verschiedenen Optionen angezeigt die man auswählen kann.
Bei jeder Option gibt es eine Checkbox einen Radio Button daneben Das Datum und die Uhrzeit des Termins und eine Anzeige wie viele Leute für die jeweilige Option gestimmt haben.
Mit der Checkbox kann man mehrere Termine auswählen und als verfügbar markieren. Mit dem Radio Button kann man eine Option als präferiert markieren.
Mit dem Speichern Button schließt man die Teilahmen an der Umfrage ab und wird auf die Hauptansicht weitergeleitet. 

#### **Erstellen-View**
![img_5.png](img_5.png)
In der Erstellen-View kann der eingeloggte Benutzer eine neue Umfrage erstellen.
Es gibt ein Textfeld für den Titel, eines für die Beschreibung, eines für den Ort und ein Datumsfeld für das Enddatum.
Es gibt ein Eingabefeld für die Email der Teilnehmer und einen Button zum Hinzufügen der Teilnehmer.
Dann gibt es ncoch eine Sektion für die Termin Optionen der Umfrage.
Mit dem Button Umfrage erstellen wird die Umfrage erstellt.
#### **Bearbeiten-View**
Diese entspricht der Erstellen-View, nur dass die Felder bereits mit den Werten der Umfrage vorbelegt sind.


### **Lösungsidee**
#### Die Anwendung unterstützt:
 	die Erstellung von Umfragen mit mehreren Terminoptionen,
 	das Einladen von Teilnehmern über E-Mail-Adressen,
 	die Verwaltung und Auswertung der Beteiligung,
 	die Anzeige des voraussichtlich geeignetsten Termins anhand der Präferenzen und Stimmen,
 	die Bearbeitung und das Löschen von Umfragen durch den Ersteller.

#### Verwendete Architektur

Die Anwendung basiert auf einer klar strukturierten Schichtenarchitektur mit Trennung von Präsentation, Logik und Datenhaltung. Grundlegend wurde ein erweiterbares Model-View-Controller (MVC) Konzept gewählt und um folgende Komponenten erweitert:
- Controller-Schicht: Verantwortlich für die Benutzeroberfläche und Interaktion mit dem Benutzer. Implementiert in JavaFX. 
- Service-Schicht: Verantwortlich für Geschäftslogik, Validierung und zentrale Abläufe. Vermittelt zwischen Controllern und Datenzugriff.
- Repository-Schicht: Abstraktion der Datenhaltung. Hier mit Mock-Klassen umgesetzt, die reale Datenbanken simulieren. 
- Model-Schicht: Definiert die Datenstrukturen wie Survey, User, DateOption etc. 
- Util-Schicht: Beinhaltet Hilfsklassen wie etwa das Thread-Handling, die Session-Verwaltung und Factory-Logik.

Es wurde darauf geachtet, dass die Anwendung modular und erweiterbar ist.
ICh weiß, dass es sich dadurch riesig aufgeblasen hat, aber ich habe so angefangen und mittendrinn ist es schwer umzuschwenken.

#### Asynchrone Verarbeitung
Es wurde speziell darauf geachtet, dass langlaufende Oprationen (z. B. das Laden von Umfragen) asynchron ausgeführt werden, um die Benutzerobrfläche nicht zu blockieren.
Es wird ein ThreadPool verwendet, um mehrere Tasks auszuführen, ohne die UI zu blockieren. 
Es wurden in den Repository-Klassen Verzögerungen eingebaut, um die asynchrone Verarbeitung zu simulieren.
Ein Ladekreis wird angezeigt, wen Daten geladen werden, um dem Benutzer Feedback zu geben.


#### **Übersicht über die Klassen und deren Aufgaben**

#### **Controller**
**CreateOrEditSurveyController**
Verwaltet sowohl die Erstellung neuer Umfragen als auch die Bearbeitung bestehender Umfragen. Enthält Logik zur Validierung von Feldern, zum Hinzufügen und Entfernen von Teilnehmern und Terminoptionen sowie zum Speichern und Löschen der Umfrage.

##### **OverviewController**
Stellt die Hauptansicht nach dem Login dar. Zeigt dem Benutzer alle für ihn relevanten Umfragen (eigene, offene, abgeschlossene). Beinhaltet Funktionen zum Filtern und zur Navigation.

##### SurveyDetailController
Zeigt die Detailansicht einer Umfrage. Der Benutzer kann hier seine Teilnahme abgeben, Optionen auswählen, eine Präferenz festlegen und seine Entscheidung speichern. Die Logik zum Einlesen der eigenen Abstimmung und zur Darstellung der Stimmenverteilung ist hier integriert.

##### SurveyItemController
Eine Hilfsklasse, die für die Anzeige einzelner Umfragen in Listen zuständig ist (beispielsweise in der OverviewController-Ansicht). Enthält die Darstellung einzelner Umfragen mit Buttons und Labels.
##### LoginController
Verwaltet die Anmeldung des Benutzers. Prüft Eingaben, greift auf den UserService zu und speichert die aktive Sitzung über die Session-Klasse.

##### RegisterController
Wird vrewendet um eine Benutzerregistrierung durchzuführen.
##### EmbeddedController, ParentController
Schnittstellen zur dynamischen Verwaltung von Views. Eingebundene Controller erhalten damit Zugriff auf den Containercontroller und können zb reloadContent() aufrufen.

#### **Model**

##### Survey
Zentrale Datenklasse, die eine Umfrage mit Titel, Beschreibung, Ersteller, Ort, Terminoptionen, Teilnehmern, Stimmen und Status repräsentiert.
 	
##### DateOption
Einzelne Terminoption bestehend aus Datum und Zeit. Eine Umfrage enthält typischerweise mehrere dieser Optionen.
 	
##### Participation
Abbildung der Teilnahme eines Nutzers an einer Umfrage. Enthält die gewählten Optionen sowie eine optionale bevorzugte Option.
 	
##### Membership
Verbindet einen Nutzer mit einer Umfrage. Enthält z.b die Information, ob der Nutzer der Umfrage beigetreten ist.
 	
##### User
Repräsentiert einen registrierten Nutzer der Plattform mit Vorname, Nachname, Username, Passwort und E-Mail-Adresse.

#### **Repository (Mock-Implementierungen)**

##### MockSurveyData
Simuliert eine Datenbank für Umfragen. Wird verwendet, um Services zu testen oder die Anwendung ohne Backend laufen zu lassen. Enthält mehrere vorbereitete Umfragen mit Teilnehmern und Stimmen.
 	
##### MockUserData
Simuliert eine Benutzer-Datenbank. Ermöglicht die Prüfung auf Existenz von Benutzern, Anmeldung und Zuordnung von E-Mail-Adressen.

##### MockMailService
Simuliert den Versand von E-Mails zb. Einladungen an Teilnehmer). Wird im SurveyService verwendet, um Teilnehmer nach Erstellung der Umfrage zu benachrichtigen.

#### **Services**
##### SurveyService
Zentrale Vermittlungsschicht für Umfragen. Enthält Methoden zum Erstellen, Laden, Löschen, Aktualisieren und zur Prüfung von Berechtigungen. Versendet Einladungen und filtert Ergebnisse.
 	
##### UserService
Verwaltet Benutzerlogin, Registrierung, Validierung und Datenabruf. Kümmert sich außerdem um Mapping von E-Mail auf Benutzername und die Anzeige von Vor- und Nachnamen.
 	
##### AuthenticationService, NotificationService
Schnittstellen zur Abstraktion. Erlauben die einfache Austauschbarkeit der Implementierungen und Testbarkeit über Mocks.

#### **Util**
 	
##### ServiceFactory
Liefert Instanzen von Services. Wird für Dependency Injection verwendet.
 	
##### Session
Globale Speicherung des aktuell eingeloggten Nutzers. Ermöglicht Zugriff auf Benutzerinformationen von jeder beliebigen Komponente aus.
 	
##### Tester
Bietet Validierungsfunktionen, z.bzur Prüfung von E-Mail-Adressen.
 	
##### ThreadPool
Verwaltet die asynchrone Ausführung von Service-Operationn mithilfe von Tasks. Verhindert Blockierung der Benutzeroberfläche.
 	
##### ViewLoader
Zentrale Hilfsklasse zur Navigation und zum Wechseln von Views. Unterstützt modale Fenster und den Austausch von View-Inhalten.
### **Testfälle**
Es wurden die Services auf Grundlegende Funktionalität getestet. 
Das ist nur begrenzt sinnvoll, da dahinter wieder Mockup Klassen arbeiten, aber es ist ein Anfang.

Die Testfälle erklären sich von selbst, da sie die Methoden der Services testen.
![img_6.png](img_6.png)
![img_7.png](img_7.png)




