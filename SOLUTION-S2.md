# **SWE4-Übungen - SS2025 - Übung 6 - Ausarbeitung**
## **Anmerkung**
Für alle Informationen zur Funktion der Anwendung, der Benutzeroberfläche oder der IMplementierung
bitte die SOLUTION-S1.md beachten. Dort wird die Architektur, die Funktion jeder einzelnen Klasse und die Oberfläche erklärt.

Falls mit der pp gespielt werden möchte - hier die Zugangsdaten:
Benutzername: mike
Passwort: 1234

Das teilnehmen an einer Umfrage zu der man per ID eingeladen wurde, ist in der Seitenleiste mit der ID "s2" möglich.
Die Umfrage erscheint dann in der Übersicht.

## **Ausbaustufe 2: SOS-Server**


### **Lösungsidee**
Da nun die RMI-Kommunikation implementiert werden sollte, wurde die Anwendung in zwei Teile aufgeteilt:
1. **Server**: Dieser verwaltet die Daten und stellt die Funktionalität über RMI zur Verfügung.
2. **Client**: Dieser stellt die Benutzeroberfläche dar und kommuniziert mit dem Server über RMI.

Dabei sind die Services die zentrale Schnittstelle zwischen Client und Server.
Dabei wurden der UserService und der SurveyService umgebaut auf einen RemoteUserService und RemoteSurveyService, die die Funktionalität über RMI zur Verfügung stellen.
Diese implementieren die Schnittstelle UserService und SurveyService. Dadurch musst in den Controllern gar nichts geändert werden,
da diese weiterhin einfach UserService und SurveyService verwenden können. (Schnittstelle)
Diese Schnittstellen werden über die ServiceFactory bereitgestellt:

**Am Client**
Hier werden die Schnittstellen UserService und SurveyService verwendet, die von der ServiceFactory mit dem RMI-Lookup bereitgestellt werden.

**Am Server**
Hier werden die RemoteUserService und RemoteSurveyService implementiert, die die Funktionalität über RMI bereitstellen und
auch die Schnittstellen UserService und SurveyService implementieren.

Das heißt in den ursprünglichen Services wurden überall RemoteExceptions hinzugefügt und das Remote-Interface implementiert.
Dadurch kann der Client die Services über RMI aufrufen und der Server die Daten verwalten.

Das Server-Programm stellt die RMI-Registry bereit und registriert die Remote-Services.
Die Client-Programme verbinden sich mit der RMI-Registry und rufen die Remote-Services auf, um die Daten zu verwalten.


Um zu starten muss zuerst der Server gestartet werden, der die RMI-Registry bereitstellt und die Remote-Services registriert.
Danach kann der Client gestartet werden, der sich mit der RMI-Registry verbindet und die Remote-Services aufruft.
### **Testfälle**
Die Testfälle wurden angepasst, um die RMI-Kommunikation zu testen. Dabei wurden Mock-Objekte verwendet, um die Remote-Services zu simulieren.
Die Unittests wurde auf die Datenhaltungsklassen und die Logik geschrieben:
    - **UserTest**: Testet die User-Klasse 
    - **SurveyTest**: Testet die Survey-Klasse
    - **DateOptionTest** : Testet die DateOption-Klasse
    - **PartcipationTest** : Testet die Participation-Klasse
    - **MembershipTest** : Testet die Membership-Klasse


Die Integrationstests wurden auf die Services geschrieben:
    - **UserServiceTest**: Testet den UserService
    - **SurveyServiceTest**: Testet den SurveyService
Dabei wurde die Repos und der Mailservice mittels Mockito gemockt, um die Datenbankzugriffe zu simulieren.
Außerdem kann ich nicht für jeden Branch-test die echten (Mock-Repos) verwenden, da überall eine künstliche Verzögerung eingebaut ist, 
und das bei vielen Tests zu lange dauern würde. 

Deshalb habe ich nur grundlegend den Aufruf über RMI und die Hauptfunktion des Services 
über einen echten End-to-End-Test getestet, welche sich in **RemoteSurveyServiceIT**  und **RemoteUserServiceIT** befinden.
Diese starten selbste eine RMI-Registry und verbinden sich mit dem Server, um die Funktionalität zu testen.
Dazu darf aber der Server nicht gestartet sein, da sonst die RMI-Registry bereits läuft und die Tests fehlschlagen würden.

![img_8.png](img_8.png)  ![img_9.png](img_9.png)  ![img_10.png](img_10.png)



![img_11.png](img_11.png)  ![img_12.png](img_12.png)


ICh habe auch Systemtests gemacht, da sieht man an der UI eh dass die richtigen Daten kommen.
