# Produkčný deployment na Ubuntu Desktop (bez Dockeru)

Workflow: **Dev PC → GitHub → Server PC** (repo na `~/Desktop/app`)

---

## Krok 1: Inštalácia na Server PC (len raz)

Na Server PC otvor terminál a nainštaluj potrebné balíky:

```bash
sudo apt update
sudo apt install -y git curl nginx mysql-server openjdk-25-jdk
curl -fsSL https://deb.nodesource.com/setup_lts.x | sudo -E bash -
sudo apt install -y nodejs
```

> Ak `openjdk-25-jdk` nie je v `apt`, nainštaluj Javu 25 cez [SDKMAN](https://sdkman.io/).

Vypni uspávanie PC, aby server bežal nepretržite:

```bash
sudo systemctl mask sleep.target suspend.target hibernate.target hybrid-sleep.target
```

---

## Krok 2: Databáza, meno a heslo (len raz)

1. **Vytvor produkčného používateľa v MySQL** (zvoľ si vlastné silné heslo):

   ```bash
   sudo mysql
   ```

   ```sql
   CREATE DATABASE appdatabase CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'appuser'@'localhost' IDENTIFIED BY 'TVOJE_SILNE_HESLO';
   GRANT ALL PRIVILEGES ON appdatabase.* TO 'appuser'@'localhost';
   FLUSH PRIVILEGES;
   EXIT;
   ```

2. **Ulož meno a heslo do `/etc/app/backend.env`:**

   ```bash
   sudo mkdir -p /etc/app
   sudo tee /etc/app/backend.env > /dev/null << 'EOF'
   DB_USERNAME=appuser
   DB_PASSWORD=TVOJE_SILNE_HESLO
   EOF
   sudo chmod 600 /etc/app/backend.env
   ```

---

## Krok 3: Naklonuj repozitár na Desktop (len raz)

```bash
mkdir -p ~/Desktop
git clone https://github.com/TVOJ_USER/TVOJE_REPO.git ~/Desktop/app
```

> Ak je repozitár súkromný, použi SSH Deploy Key alebo GitHub Personal Access Token.

---

## Krok 4: Nastav `systemd` službu pre Backend (len raz)

> Používateľ na serveri je `server` (`/home/server`). Ak by si mal iné meno, nahraď `server` v cestách a v `User=` svojím menom. Presný názov `.jar` súboru si po prvom builde over cez `ls ~/Desktop/app/server/target/*.jar`.

```bash
sudo tee /etc/systemd/system/app-backend.service > /dev/null << 'EOF'
[Unit]
Description=App Backend
After=network.target mysql.service

[Service]
User=server
WorkingDirectory=/home/server/Desktop/app/server
EnvironmentFile=/etc/app/backend.env
ExecStart=/usr/bin/java -jar /home/server/Desktop/app/server/target/server-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable app-backend
```

---

## Krok 5: Nastav Nginx (len raz)

1. Povoľ Nginxu (`www-data`) prechod do priečinka `Desktop/app/client/dist`, aby nehádzal `403 Forbidden`:

   ```bash
   chmod o+x /home/server /home/server/Desktop /home/server/Desktop/app /home/server/Desktop/app/client
   chmod -R o+rX /home/server/Desktop/app/client/dist
   ```

2. Vytvor konfiguráciu Nginxu:

   ```bash
   sudo tee /etc/nginx/sites-available/app > /dev/null << 'EOF'
   server {
       listen 80;
       server_name _;

       root /home/server/Desktop/app/client/dist;
       index index.html;

       location / {
           try_files $uri $uri/ /index.html;
       }

       location /api/ {
           proxy_pass http://127.0.0.1:8080;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
       }
   }
   EOF

   sudo ln -sf /etc/nginx/sites-available/app /etc/nginx/sites-enabled/app
   sudo rm -f /etc/nginx/sites-enabled/default
   sudo nginx -t && sudo systemctl reload nginx
   ```

---

## Krok 6: `.sh` skript na automatický build a deploy

Vytvor `~/Desktop/app/deploy.sh`:

```bash
cat << 'EOF' > ~/Desktop/app/deploy.sh
#!/usr/bin/env bash
set -e

echo "1/4 Sťahujem zmeny z GitHubu..."
cd ~/Desktop/app
git pull origin main

echo "2/4 Buildujem backend..."
cd ~/Desktop/app/server
./mvnw clean package -DskipTests

echo "3/4 Reštartujem backend..."
sudo systemctl restart app-backend

echo "4/4 Buildujem frontend..."
cd ~/Desktop/app/client
npm ci
npm run build

echo "Hotovo! Aplikácia beží."
EOF

chmod +x ~/Desktop/app/deploy.sh
```

---

## Každodenné používanie

1. Na **Dev PC** upravíš kód a pushneš na GitHub:
   ```bash
   git add .
   git commit -m "nová funkcia"
   git push origin main
   ```

2. Na **Server PC** spustíš jeden príkaz (všetko sa samo stiahne, zbuilduje a reštartuje):
   ```bash
   ~/Desktop/app/deploy.sh
   ```

Logy backendu si kedykoľvek pozrieš cez:
```bash
journalctl -u app-backend -f
```
