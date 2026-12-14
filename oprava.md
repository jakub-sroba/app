# Oprava po nastavení so zlým menom používateľa (`jakub` → `server`)

Ak si pôvodne použil cesty s `/home/jakub` namiesto `/home/server` (čo spôsobuje chybu `500 Internal Server Error` v Nginx), spusti na **Server PC** tieto príkazy:

## 1. Povoľ práva pre Nginx (`www-data`)

```bash
chmod o+x /home/server /home/server/Desktop /home/server/Desktop/app /home/server/Desktop/app/client
chmod -R o+rX /home/server/Desktop/app/client/dist
```

## 2. Oprav Nginx konfiguráciu

```bash
sudo sed -i 's|/home/jakub|/home/server|g' /etc/nginx/sites-available/app
sudo nginx -t && sudo systemctl reload nginx
```

## 3. Oprav `systemd` službu backendu

```bash
sudo sed -i 's/User=jakub/User=server/g; s|/home/jakub|/home/server|g' /etc/systemd/system/app-backend.service
sudo systemctl daemon-reload
sudo systemctl restart app-backend
sudo systemctl status app-backend
```

## Overenie, ak by sa chyba stále zobrazovala

```bash
# Pozri posledné chyby Nginxu
sudo tail -n 20 /var/log/nginx/error.log

# Pozri logy backendu
journalctl -u app-backend -n 30 --no-pager
```
