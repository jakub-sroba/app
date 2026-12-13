-- Run this against the `appdatabase` database in MySQL

-- toto runnni iba raz, inac sa vytvoria duplikaty
INSERT INTO questions (prompt)
VALUES ('Označte správne tvrdenia o operačnom systéme (OS):');

SET @q1_id = LAST_INSERT_ID();

INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q1_id, 'Shell je bežnou súčasťou jadra OS.', FALSE),
(@q1_id, 'OS v užšom zmysle je abstrakciou nad hardvérom.', TRUE),
(@q1_id, 'OS v širšom zmysle je celý výpočtový systém.', FALSE),
(@q1_id, 'OS je softvér.', TRUE);

INSERT INTO questions (prompt)
VALUES ('Akým príkazom vypíšete zoznam aktuálne bežiacich procesov?');

SET @q2_id = LAST_INSERT_ID();

INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q2_id, 'ps', TRUE),
(@q2_id, 'mkdir', FALSE),
(@q2_id, 'cat', FALSE),
(@q2_id, 'ls', FALSE);
