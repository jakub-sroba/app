-- Run this against the `appdatabase` database in MySQL
-- spustit iba raz, inak sa vytvoria duplikaty

USE appdatabase;
SET NAMES utf8mb4;

START TRANSACTION;

-- ==========================================
-- Test 1: DSA-test
-- ==========================================
INSERT INTO tests (name) VALUES ('DSA-test');
SET @t_dsa = LAST_INSERT_ID();

-- 4
INSERT INTO questions (test_id, prompt) VALUES (@t_dsa, 'Ktoré tvrdenia súvisia s Turingovým strojom?');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'Definuje pojem algoritmu', TRUE),
(@q_id, 'Pracuje s postupnosťami symbolov', TRUE),
(@q_id, 'Operácie menia najviac jeden symbol', TRUE),
(@q_id, 'Má obmedzenú pamäť', FALSE);

-- 6
INSERT INTO questions (test_id, prompt) VALUES (@t_dsa, 'Kedy je uzol v BDD považovaný za nadbytočný?');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'Ľavý potomok je rovnaký ako pravý potomok', TRUE),
(@q_id, 'Uzol má iba jedného potomka', FALSE),
(@q_id, 'Existuje iný uzol s rovnakou funkcionalitou', TRUE),
(@q_id, 'Uzol je koreňom stromu', FALSE);

-- 9
INSERT INTO questions (test_id, prompt) VALUES (@t_dsa, 'Ktoré tvrdenia platia pre RAM model?');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'Operácie majú konštantnú časovú zložitosť', TRUE),
(@q_id, 'Vykonávanie je sekvenčné', TRUE),
(@q_id, 'Pamäť je adresovateľná', TRUE),
(@q_id, 'Inštrukcie sa vykonávajú paralelne', FALSE);

-- 15
INSERT INTO questions (test_id, prompt) VALUES (@t_dsa, 'Ktoré tvrdenia o časovej zložitosti algoritmu Quick sort sú pravdivé?');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'v priemernom prípade má zložitosť O(N²) a v najhoršom O(N²)', FALSE),
(@q_id, 'v najlepšom prípade má zložitosť O(N log N) a v najhoršom O(N²)', TRUE),
(@q_id, 'v priemernom prípade má zložitosť O(N log N) a v najhoršom O(N²)', TRUE),
(@q_id, 'v najlepšom prípade má zložitosť O(N log N) a v priemernom prípade má zložitosť O(N²)', FALSE),
(@q_id, 'v najlepšom prípade má zložitosť O(N log N) a v priemernom prípade má zložitosť O(N log N)', TRUE),
(@q_id, 'v najlepšom prípade má zložitosť O(log N) a v najhoršom O(N²)', FALSE);

-- 17
INSERT INTO questions (test_id, prompt) VALUES (@t_dsa, 'HW verzia bubble-sort a insertion sort má rovnakú topológiu.');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'ÁNO', TRUE),
(@q_id, 'NIE', FALSE);

-- ==========================================
-- Test 2: OS-test
-- ==========================================
INSERT INTO tests (name) VALUES ('OS-test');
SET @t_os = LAST_INSERT_ID();

-- 1
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Signal SIGTERM');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'posielam príkazom CTRL+C', FALSE),
(@q_id, 'ukončí proces okamžite', FALSE),
(@q_id, 'zabije všetky procesy okrem procesu, ktorý ho poslal', FALSE),
(@q_id, 'spustí proces terminátor, ktorý ukončuje zombie procesy', FALSE),
(@q_id, 'spustí terminál', FALSE),
(@q_id, 'umožní procesu ukončiť regulérne', TRUE),
(@q_id, 'ukončí zombie proces', FALSE);

-- 2
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Označte správne tvrdenia o príkaze kill:');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'posielam ním procesu signál', TRUE),
(@q_id, 'môžem pomocou neho spustiť zastavený proces', TRUE),
(@q_id, 'pre istotu radšej nepoužívam', FALSE),
(@q_id, 'signál poslaný príkazom kill sa nedá ignorovať', FALSE),
(@q_id, 'vždy ukončím proces', FALSE),
(@q_id, 'ukončím ním aktuálny proces', FALSE),
(@q_id, 'preddefinovaný (default) signál je SIGKILL', FALSE);

-- 3
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Ktorý signál nemôže byť zachytený, blokovaný alebo ignorovaný?');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'SIGINT', FALSE),
(@q_id, 'SIGUSR1', FALSE),
(@q_id, 'SIGTERM', FALSE),
(@q_id, 'SIGKILL', TRUE),
(@q_id, 'SIGQUIT', FALSE),
(@q_id, 'SIGSTOP', TRUE),
(@q_id, 'SIGILOVEOS', FALSE),
(@q_id, 'SIGALAMR', FALSE);

-- 4
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Výsledkom príkazu wc -l file.txt > output.txt 2>&1 bude:');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'Ak neexistuje súbor file.txt, do súboru output.txt sa nezapíše nič a do terminálu sa vypíše chybová hláška.', FALSE),
(@q_id, 'Ak existuje súbor file.txt, do súboru output.txt sa zapíše počet riadkov súboru file.txt.', TRUE),
(@q_id, 'Ak existuje súbor output.txt, jeho obsah bude prepísaný.', TRUE),
(@q_id, 'Ak neexistuje súbor output.txt, bude vytvorený.', TRUE),
(@q_id, 'Chybové hlásenia budú presmerované do súboru output.txt.', TRUE);

-- 5
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Všetky parametre bash skriptu vypíšem:');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'while ([ "$#" ]); do echo $1; shift; done', FALSE),
(@q_id, 'while (("$#")); do echo "$1"; shift; done', TRUE),
(@q_id, 'echo $#', FALSE),
(@q_id, 'for i in $*; do echo $i; done', TRUE),
(@q_id, 'for i in $*; do echo "$i"; done', TRUE),
(@q_id, 'while (("")): do echo "$1"; shift; done', FALSE),
(@q_id, 'echo $@', TRUE),
(@q_id, 'echo ${args[@]}', FALSE),
(@q_id, 'echo "$@"', TRUE);

-- 6
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Obsahom Process Control Block-u PCB sú');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'celý zásobník procesu', FALSE),
(@q_id, 'pracovný adresár', TRUE),
(@q_id, 'celé dáta procesu', FALSE),
(@q_id, 'všeobecné registre CPU', TRUE);

-- 8
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Nájdite v súbore všetky výskyty Fico alebo Fuco (nezáleží na veľkosti písmen):');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'grep -E -i ''f.co'' subor.txt {Fico, Fuco, faco, fico, foco, fuco}', FALSE),
(@q_id, 'grep -E -i ''F(I|u)*co'' subor.txt {Fico, Fuco, Fuuco, fico, fiico, fiuco, fuco, fuico, fuuco}', FALSE),
(@q_id, 'grep -E -i ''f(i|U){0,}co'' subor.txt {Fico, Fuco, Fuuco, fico, fiico, fiuco, fuco, fuico, fuuco}', FALSE),
(@q_id, 'grep -E -i ''F(i|u)co'' subor.txt {Fico, Fuco, fico, fuco}', TRUE),
(@q_id, 'grep -E -i ''f(i|u)?co'' subor.txt {Fico, Fuco, fico, fuco}', FALSE),
(@q_id, 'grep -E -i ''F(i|u)+co'' subor.txt {Fico, Fuco, Fuuco, fico, fiico, fiuco, fuco, fuico, fuuco}', FALSE);

-- 9
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'V aktuáln. adresári sa nachádza len súbor subor1. V prípade príkazu ls subor2 >> vypis.txt; ls >> vypis.txt platí:');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'Obsah súboru vypis.txt bude: subor1.', FALSE),
(@q_id, 'Vytvorí sa súbor vypis.txt, ak neexistoval', TRUE),
(@q_id, 'Pôvodný obsah súboru vypis.txt sa premaže.', FALSE),
(@q_id, 'Na obrazovku sa zobrazí: ls: cannot access ''subor2'': No such file or directory.', TRUE);

-- 10
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Označte správne tvrdenia o segmentovaní:');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'Segmentovanie umožňuje rozlíšiť segmenty obsahujúce iba kód a iba dáta.', TRUE),
(@q_id, 'Výpočtový systém so segmentovaním a stránkovaním musí robiť pravidelné kondenzácie pamäte', FALSE),
(@q_id, 'Hranice segmentu vieme kontrolovať pomocou hardvéru.', TRUE),
(@q_id, 'Pri segmentovaní sa používa Base register na výpočet fyzickej adresy.', TRUE),
(@q_id, 'Programátor má možnosť zasiahnuť do množstva segmentov programu.', TRUE);

-- 11
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Majme CPU s 5 stupňovým pipeline kde jeden stupeň trvá 1ns:');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'Za jednu sekundu procesor spracuje 10⁹ - 5 inštrukcií.', FALSE),
(@q_id, '10 inštrukcií za 14 ns.', TRUE),
(@q_id, 'Jednu inštrukciu procesor spracuje za 6 ns', FALSE),
(@q_id, 'Za jednu sekundu procesor v priemere spracuje 10⁹ inštrukcií.', TRUE);

-- 12
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Označte pravdivé tvrdenia o riešení problému uviaznutia');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'bankárov algoritmus je používaný ako algoritmus vyhýbania sa uviaznutiu.', TRUE),
(@q_id, 'vzájomné vylučovanie je jedným z dôvodov prečo môže k uviaznutiu dôjsť.', TRUE),
(@q_id, 'techniky detekcie uviaznutia sú založené na zabezpečení bezpečného stavu výpočtového systému', FALSE),
(@q_id, 'pštrosí algoritmus je algoritmus používaný ak vznik uviaznutia je kritický.', FALSE),
(@q_id, 'techniky prevencie uviaznutia sú založené na odstránení aspoň jednej z podmienok vzniku uviaznutia.', TRUE);

-- 13
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Jednosmernú komunikáciu medzi dvoma procesmi umožňuje');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'nepomenovaná rúra', TRUE),
(@q_id, 'pomenovaná rúra', TRUE),
(@q_id, 'súbor na disku', TRUE),
(@q_id, 'unixový socket', FALSE),
(@q_id, 'tcp socket', FALSE);

-- 14
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Priorita procesu:');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'určuje, ako často plánovač operačného systému zaradí proces do plánu', TRUE),
(@q_id, 'mení sa pomocou príkazu nice', TRUE),
(@q_id, 'je možné nastaviť ju len pri spustení procesu', FALSE),
(@q_id, 'používateľ ju nemôže meniť', FALSE),
(@q_id, 'proces sa nezačne vykonávať, kým nie je ukončený proces s vyššou prioritou', FALSE),
(@q_id, 'dva procesy nemôžu mať rovnakú prioritu', FALSE),
(@q_id, 'upravuje ju operačný systém, ak mu dochádzajú zdroje', FALSE);

-- 15
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Označte správne tvrdenia o operačnom systéme (OS):');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'OS je softvér', TRUE),
(@q_id, 'Shell je bežnou súčasťou jadra OS', FALSE),
(@q_id, 'OS v širšom zmysle je celý výpočtový systém', FALSE),
(@q_id, 'OS v užšom zmysle je abstrakciou nad hardvérom.', TRUE);

-- 16
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Chcete nastaviť prístupové práva k súboru pre používateľa na čítanie a zápis, pre skupinu aj ostatných len čítanie');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'chmod u+w subor', FALSE),
(@q_id, 'chmod g-w subor; chmod o-w subor', FALSE),
(@q_id, 'chown user+w subor', FALSE),
(@q_id, 'chmod 644 subor', TRUE),
(@q_id, 'chmod 222 subor; chmod u+w subor', FALSE),
(@q_id, 'chmod 444 subor; chmod u+w subor', TRUE),
(@q_id, 'chmod 000 subor; chmod +r subor; chmod u+w subor', TRUE);

-- 17
INSERT INTO questions (test_id, prompt) VALUES (@t_os, 'Chcete sa dostať do svojho domovského adresára. Označte správne príkazy:');
SET @q_id = LAST_INSERT_ID();
INSERT INTO statements (question_id, statement_text, is_true) VALUES
(@q_id, 'cd ~', TRUE),
(@q_id, 'cd /home', FALSE),
(@q_id, 'cd home', FALSE),
(@q_id, 'cd .', FALSE),
(@q_id, 'cd -', FALSE);

COMMIT;