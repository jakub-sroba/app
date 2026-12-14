-include .env
export

DB_USERNAME ?= root
DB_PASSWORD ?=

.PHONY: restart stop start stop-client stop-server start-client start-server

restart: stop start

stop: stop-client stop-server

start: start-server start-client
	@echo "Server running on http://localhost:8080"
	@echo "Client running on http://localhost:5173"

stop-client:
	@-fuser -k 5173/tcp >/dev/null 2>&1 || pkill -f "vite" >/dev/null 2>&1 || true

stop-server:
	@-fuser -k 8080/tcp >/dev/null 2>&1 || pkill -f "spring-boot:run" >/dev/null 2>&1 || true

start-client:
	@cd client && nohup npm run dev >/dev/null 2>&1 &

start-server:
	@cd server && DB_USERNAME="$(DB_USERNAME)" DB_PASSWORD="$(DB_PASSWORD)" nohup ./mvnw spring-boot:run >/dev/null 2>&1 &