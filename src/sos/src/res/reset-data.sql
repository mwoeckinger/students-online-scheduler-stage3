USE SosDb;
-- === create-schema.sql ===
CREATE SCHEMA IF NOT EXISTS SosDb;
-- === reset-data.sql ===
CREATE DATABASE IF NOT EXISTS SosDb;
GRANT ALL PRIVILEGES ON SosDb.* TO 'sos'@'%' IDENTIFIED BY 'sos';
FLUSH PRIVILEGES;

GRANT ALL PRIVILEGES ON SosDb.* TO 'sos';
FLUSH PRIVILEGES;

-- DROP EXISTING TABLES (for dev resets)
DROP TABLE IF EXISTS Participation;
DROP TABLE IF EXISTS DateOption;
DROP TABLE IF EXISTS Membership;
DROP TABLE IF EXISTS Survey;
DROP TABLE IF EXISTS User;
COMMIT;
-- USERS
CREATE TABLE User (
                      username VARCHAR(50) PRIMARY KEY,
                      email VARCHAR(100) NOT NULL UNIQUE,
                      password VARCHAR(100) NOT NULL,
                      first_name VARCHAR(100) NOT NULL,
                      last_name VARCHAR(100) NOT NULL
);

-- SURVEYS
CREATE TABLE Survey (
                        survey_id VARCHAR(50) PRIMARY KEY,
                        owner_username VARCHAR(50) NOT NULL,
                        title VARCHAR(200) NOT NULL,
                        description TEXT NOT NULL,
                        location VARCHAR(200) NOT NULL,
                        closing_date_time DATETIME NOT NULL,
                        status VARCHAR(30) NOT NULL,
                        FOREIGN KEY (owner_username) REFERENCES User(username)
);

-- DATE OPTIONS
CREATE TABLE DateOption (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            survey_id VARCHAR(50) NOT NULL,
                            start_date DATE NOT NULL,
                            start_time TIME,
                            end_date DATE,
                            end_time TIME,
                            FOREIGN KEY (survey_id) REFERENCES Survey(survey_id)
);

-- MEMBERSHIPS (invited participants)
CREATE TABLE Membership (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            survey_id VARCHAR(50) NOT NULL,
                            username VARCHAR(50) NOT NULL,
                            invited_at DATETIME NOT NULL,
                            joined_at DATETIME,
                            FOREIGN KEY (survey_id) REFERENCES Survey(survey_id),
                            FOREIGN KEY (username) REFERENCES User(username)
);

-- PARTICIPATIONS (votes)
CREATE TABLE Participation (
                               id INT AUTO_INCREMENT PRIMARY KEY,
                               survey_id VARCHAR(50) NOT NULL,
                               username VARCHAR(50) NOT NULL,
                               date_option_id INT NOT NULL,
                               preferred BOOLEAN NOT NULL,
                               timestamp DATETIME NOT NULL,
                               FOREIGN KEY (survey_id) REFERENCES Survey(survey_id),
                               FOREIGN KEY (username) REFERENCES User(username),
                               FOREIGN KEY (date_option_id) REFERENCES DateOption(id)
);

-- 0) Erst Foreign-Key-Checks ausschalten, damit wir in beliebiger Reihenfolge löschen können
SET FOREIGN_KEY_CHECKS = 0;

-- Alle bisherigen Daten aus den Child- und Parent-Tables löschen
DELETE FROM Participation;
DELETE FROM Membership;
DELETE FROM DateOption;
DELETE FROM Survey;
DELETE FROM `User`;

-- Auto-Increment-Zähler wieder auf 1 setzen
ALTER TABLE Participation  AUTO_INCREMENT = 1;
ALTER TABLE Membership     AUTO_INCREMENT = 1;
ALTER TABLE DateOption     AUTO_INCREMENT = 1;
-- (Survey und User haben keine AUTO_INCREMENT-PKs, hier nichts nötig)

-- Foreign-Key-Checks wieder einschalten
SET FOREIGN_KEY_CHECKS = 1;
-- 1) Users
INSERT INTO `User` (username, email, password, first_name, last_name) VALUES
                                                                          ('mike',  'mike@example.com',  '1234',     'Mike',      'Mustermann'),
                                                                          ('lara',  'lara@example.com',  'pass',     'Lara',      'Beispiel'),
                                                                          ('max',   'max@example.com',   'geheim',   'Max',       'Müller'),
                                                                          ('anna',  'anna@example.com',  'test123',  'Anna',      'Schmidt'),
                                                                          ('tom',   'tom@example.com',   'pw',       'Tom',       'Huber'),
                                                                          ('julia', 'julia@example.com', 'pw',       'Julia',     'Klein'),
                                                                          ('leo',   'leo@example.com',   'pw',       'Leonard',   'Koch'),
                                                                          ('nina',  'nina@example.com',  'nina1',    'Nina',      'Lehner'),
                                                                          ('phil',  'phil@example.com',  '1234',     'Philipp',   'Wagner'),
                                                                          ('lisa',  'lisa@example.com',  'start',    'Lisa',      'Bauer'),
                                                                          ('tobi',  'tobi@example.com',  'tobi123',  'Tobias',    'Graf'),
                                                                          ('sara',  'sara@example.com',  'hello',    'Sara',      'Winter'),
                                                                          ('ben',   'ben@example.com',   'benben',   'Benjamin',  'Keller'),
                                                                          ('emma',  'emma@example.com',  'pw',       'Emma',      'Fuchs'),
                                                                          ('nick',  'nick@example.com',  'pw',       'Nick',      'Meier');

-- 2) Survey s1
INSERT INTO `Survey` (survey_id, owner_username, title, description, location, closing_date_time, status) VALUES
    ('s1', 'mike', 'Umfrage 1', 'Beschreibung 1', 'Hagenberg', '2025-05-29 12:00:00', 'OPEN');

-- 2.1) DateOptions für s1
INSERT INTO `DateOption` (survey_id, start_date, start_time, end_date, end_time) VALUES
                                                                                     ('s1', '2025-06-01', '13:30:00', NULL, NULL),
                                                                                     ('s1', '2025-06-02', '14:00:00', NULL, NULL),
                                                                                     ('s1', '2025-06-03', '15:00:00', NULL, NULL);

-- 2.2) Memberships für s1 (Einladungen, noch nicht gejoined)
INSERT INTO `Membership` (survey_id, username, invited_at, joined_at) VALUES
                                                                          ('s1','mike',  NOW(), NULL),
                                                                          ('s1','nick',  NOW(), NULL),
                                                                          ('s1','emma',  NOW(), NULL),
                                                                          ('s1','ben',   NOW(), NULL);

-- 2.3) Participations für s1
-- mike: wählt opt1 & opt2, bevorzugt opt1
INSERT INTO `Participation` (survey_id, username, date_option_id, preferred, `timestamp`) VALUES
                                                                                              ('s1','mike', 1, TRUE, NOW()),
                                                                                              ('s1','mike', 2, FALSE, NOW());

-- nick: wählt opt3, bevorzugt opt3
INSERT INTO `Participation` (survey_id, username, date_option_id, preferred, `timestamp`) VALUES
                                                                                              ('s1','nick', 3, FALSE, NOW()),
                                                                                              ('s1','nick', 3, TRUE,  NOW());

-- emma: wählt opt2 & opt3, bevorzugt opt2
INSERT INTO `Participation` (survey_id, username, date_option_id, preferred, `timestamp`) VALUES
                                                                                              ('s1','emma', 2, FALSE, NOW()),
                                                                                              ('s1','emma', 3, FALSE, NOW()),
                                                                                              ('s1','emma', 2, TRUE,  NOW());

-- erst alle votes, dann invitations, dann options, dann die Umfrage selbst
-- 3) Survey s2
INSERT INTO `Survey` (
    survey_id, owner_username, title, description, location, closing_date_time, status
) VALUES (
             's2','lara','Retrospektive Sprint 5',
             'Bewertung und Lessons Learned aus dem Sprint',
             'Linz','2025-06-24 18:00:00','OPEN'
         );

-- 3.1) DateOptions s2
INSERT INTO `DateOption` (
    survey_id, start_date, start_time, end_date, end_time
) VALUES
      ('s2','2025-06-05','10:00:00',NULL,NULL),
      ('s2','2025-06-06','14:30:00',NULL,NULL),
      ('s2','2025-06-07','09:00:00',NULL,NULL);

-- Variablen für die gerade erzeugten AUTO_INCREMENT-IDs
SET @opt1 = LAST_INSERT_ID();
SET @opt2 = @opt1 + 1;
SET @opt3 = @opt1 + 2;

-- 3.2) Memberships s2 (Einladungen, noch nicht gejoined)
INSERT INTO `Membership` (
    survey_id, username, invited_at, joined_at
) VALUES
      ('s2','lara',  NOW(), NULL),
      ('s2','tom',   NOW(), NULL),
      ('s2','julia', NOW(), NULL),
      ('s2','leo',   NOW(), NULL),
      ('s2','phil',  NOW(), NULL),
      ('s2','mike',  NOW(), NULL);

-- 3.3) Participations s2
-- lara: wählt opt1 + opt2, bevorzugt opt2
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s2','lara', @opt1, FALSE, NOW()),
      ('s2','lara', @opt2, FALSE, NOW()),
      ('s2','lara', @opt2, TRUE,  NOW());

-- tom: wählt opt3, bevorzugt opt3
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s2','tom',  @opt3, FALSE, NOW()),
      ('s2','tom',  @opt3, TRUE,  NOW());

-- julia: wählt opt2 + opt3, bevorzugt opt2
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s2','julia', @opt2, FALSE, NOW()),
      ('s2','julia', @opt3, FALSE, NOW()),
      ('s2','julia', @opt2, TRUE,  NOW());

-- leo: wählt opt1, bevorzugt opt1
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s2','leo',  @opt1, FALSE, NOW()),
      ('s2','leo',  @opt1, TRUE,  NOW());

-- 4) Survey s4
INSERT INTO `Survey` (
    survey_id, owner_username, title, description, location, closing_date_time, status
) VALUES (
             's4','lara','Feedback-Runde Q2',
             'Kurze Feedback-Session zum abgelaufenen Quartal',
             'Wels','2025-07-01 23:59:00','OPEN'
         );

-- 4.1) DateOptions s4
INSERT INTO `DateOption` (
    survey_id, start_date, start_time, end_date, end_time
) VALUES
      ('s4','2025-07-03','14:00:00',NULL,NULL),
      ('s4','2025-07-04','15:00:00',NULL,NULL);

-- Variablen für die AUTO_INCREMENT-IDs der neuen DateOptions
SET @opt1 = LAST_INSERT_ID();
SET @opt2 = @opt1 + 1;

-- 4.2) Memberships s4 (Einladungen, noch nicht gejoined)
INSERT INTO `Membership` (
    survey_id, username, invited_at, joined_at
) VALUES
      ('s4','lara', NOW(), NULL),
      ('s4','mike', NOW(), NULL),
      ('s4','lisa', NOW(), NULL),
      ('s4','ben',  NOW(), NULL);

-- 4.3) Participations s4
-- lara: wählt opt1 + opt2, bevorzugt opt2
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s4','lara', @opt1, FALSE, NOW()),
      ('s4','lara', @opt2, FALSE, NOW()),
      ('s4','lara', @opt2, TRUE,  NOW());

-- mike: wählt opt1, bevorzugt opt1
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s4','mike', @opt1, FALSE, NOW()),
      ('s4','mike', @opt1, TRUE,  NOW());

-- ben: wählt opt2, bevorzugt opt2
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s4','ben',  @opt2, FALSE, NOW()),
      ('s4','ben',  @opt2, TRUE,  NOW());

-- 5) Survey s5
INSERT INTO `Survey` (
    survey_id, owner_username, title, description, location, closing_date_time, status
) VALUES (
             's5','mike','Planung Sommerfest',
             'Terminfindung für das Team-Sommerfest',
             'Wien','2025-07-10 12:00:00','OPEN'
         );

-- 5.1) DateOptions s5
INSERT INTO `DateOption` (
    survey_id, start_date, start_time, end_date, end_time
) VALUES
      ('s5','2025-07-15','16:00:00',NULL,NULL),
      ('s5','2025-07-16','17:00:00',NULL,NULL);

-- Variablen für die AUTO_INCREMENT-IDs der neuen DateOptions
SET @opt1 = LAST_INSERT_ID();
SET @opt2 = @opt1 + 1;

-- 5.2) Memberships s5 (Einladungen, noch nicht gejoined)
INSERT INTO `Membership` (
    survey_id, username, invited_at, joined_at
) VALUES
      ('s5','mike', NOW(), NULL),
      ('s5','nina', NOW(), NULL),
      ('s5','tobi', NOW(), NULL),
      ('s5','emma', NOW(), NULL);

-- 5.3) Participations s5
-- mike: wählt opt1, bevorzugt opt1
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s5','mike', @opt1, FALSE, NOW()),
      ('s5','mike', @opt1, TRUE,  NOW());

-- nina: wählt opt1 + opt2, bevorzugt opt2
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s5','nina', @opt1, FALSE, NOW()),
      ('s5','nina', @opt2, FALSE, NOW()),
      ('s5','nina', @opt2, TRUE,  NOW());

-- emma: wählt opt2, bevorzugt opt2
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s5','emma',  @opt2, FALSE, NOW()),
      ('s5','emma',  @opt2, TRUE,  NOW());
-- 6) Survey s103
INSERT INTO `Survey` (
    survey_id, owner_username, title, description, location, closing_date_time, status
) VALUES (
             's103','mike','Brainstorming für Sommerprojekt',
             'Ideensammlung für das nächste Sommerprojekt',
             'Traun','2025-07-03 18:00:00','OPEN'
         );

-- 6.1) DateOptions s103
INSERT INTO `DateOption` (
    survey_id, start_date, start_time, end_date, end_time
) VALUES
      ('s103','2025-07-05','10:00:00',NULL,NULL),
      ('s103','2025-07-06','14:30:00',NULL,NULL),
      ('s103','2025-07-07','16:00:00',NULL,NULL);

-- Variablen für die AUTO_INCREMENT-IDs der neuen DateOptions
SET @opt1 = LAST_INSERT_ID();
SET @opt2 = @opt1 + 1;
SET @opt3 = @opt1 + 2;

-- 6.2) Memberships s103 (Einladungen, noch nicht gejoined)
INSERT INTO `Membership` (
    survey_id, username, invited_at, joined_at
) VALUES
      ('s103','lara',  NOW(), NULL),
      ('s103','julia', NOW(), NULL),
      ('s103','leo',   NOW(), NULL),
      ('s103','mike',  NOW(), NULL);

-- 6.3) Participations s103
-- lara: wählt opt1, bevorzugt opt1
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s103','lara',  @opt1, FALSE, NOW()),
      ('s103','lara',  @opt1, TRUE,  NOW());

-- julia: wählt opt2, bevorzugt opt2
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s103','julia', @opt2, FALSE, NOW()),
      ('s103','julia', @opt2, TRUE,  NOW());
-- 7) Survey s104
INSERT INTO `Survey` (
    survey_id, owner_username, title, description, location, closing_date_time, status
) VALUES (
             's104','anna','Workshop Terminfindung',
             'Wann findet der Workshop statt?',
             'Wels','2025-08-08 12:00:00','OPEN'
         );

-- 7.1) DateOptions s104
INSERT INTO `DateOption` (
    survey_id, start_date, start_time, end_date, end_time
) VALUES
      ('s104','2025-08-10','09:00:00',NULL,NULL),
      ('s104','2025-08-11','15:00:00',NULL,NULL),
      ('s104','2025-08-12','13:30:00',NULL,NULL);

-- Variablen für die AUTO_INCREMENT-IDs der neuen DateOptions
SET @opt1 = LAST_INSERT_ID();
SET @opt2 = @opt1 + 1;
SET @opt3 = @opt1 + 2;

-- 7.2) Memberships s104 (Einladungen, noch nicht gejoined)
INSERT INTO `Membership` (
    survey_id, username, invited_at, joined_at
) VALUES
      ('s104','mike', NOW(), NULL),
      ('s104','anna', NOW(), NULL),
      ('s104','phil', NOW(), NULL),
      ('s104','lisa', NOW(), NULL);

-- 7.3) Participations s104
-- mike: wählt opt2 + opt3, bevorzugt opt3
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s104','mike', @opt2, FALSE, NOW()),
      ('s104','mike', @opt3, FALSE, NOW()),
      ('s104','mike', @opt3, TRUE,  NOW());

-- phil: wählt opt1, bevorzugt opt1
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s104','phil', @opt1, FALSE, NOW()),
      ('s104','phil', @opt1, TRUE,  NOW());

-- Vorher alle alten s999-Daten entfernen
DELETE FROM `Participation` WHERE survey_id = 's999';
DELETE FROM `Membership`    WHERE survey_id = 's999';
DELETE FROM `DateOption`    WHERE survey_id = 's999';
DELETE FROM `Survey`        WHERE survey_id = 's999';

-- 8) Survey s999 (FINISHED)
INSERT INTO `Survey` (
    survey_id, owner_username, title, description, location, closing_date_time, status
) VALUES (
             's999','phil','Zu Spät abgestimmt',
             'War das schon?','Traun','2025-03-08 12:00:00','FINISHED'
         );

-- 8.1) DateOptions s999
INSERT INTO `DateOption` (
    survey_id, start_date, start_time, end_date, end_time
) VALUES
      ('s999','2025-03-10','09:00:00',NULL,NULL),
      ('s999','2025-04-11','15:00:00',NULL,NULL),
      ('s999','2025-03-12','13:30:00',NULL,NULL);

-- IDs der gerade angelegten DateOptions in Variablen speichern
SET @opt1 = LAST_INSERT_ID() - 2;  -- 1. Zeile der VALUES
SET @opt2 = LAST_INSERT_ID() - 1;  -- 2. Zeile
SET @opt3 = LAST_INSERT_ID();      -- 3. Zeile

-- 8.2) Memberships s999 (Einladungen, noch nicht gejoined)
INSERT INTO `Membership` (
    survey_id, username, invited_at, joined_at
) VALUES
      ('s999','mike', NOW(), NULL),
      ('s999','anna', NOW(), NULL),
      ('s999','phil', NOW(), NULL),
      ('s999','lisa', NOW(), NULL);

-- 8.3) Participations s999
-- mike: wählt opt2 + opt3, bevorzugt opt3
INSERT INTO `Participation` (
    survey_id, username, date_option_id, preferred, `timestamp`
) VALUES
      ('s999','mike', @opt2, FALSE, NOW()),
      ('s999','mike', @opt3, FALSE, NOW()),
      ('s999','mike', @opt3, TRUE,  NOW());
COMMIT;