.PHONY: start start-back start-front build install test clean stop help

BACK_DIR = back
FRONT_DIR = front

help:
	@echo "Available commands:"
	@echo "  make start       - Start both backend and frontend (parallel)"
	@echo "  make start-back  - Start backend only"
	@echo "  make start-front - Start frontend only"
	@echo "  make build       - Build both projects"
	@echo "  make install     - Install dependencies for both"
	@echo "  make test        - Run tests for both"
	@echo "  make clean       - Clean build artifacts"

start:
	@echo "Starting backend and frontend..."
	@trap 'kill %1 %2 2>/dev/null' EXIT; \
		(cd $(BACK_DIR) && mvn spring-boot:run) & \
		(cd $(FRONT_DIR) && npm start) & \
		wait

start-back:
	cd $(BACK_DIR) && mvn spring-boot:run

start-front:
	cd $(FRONT_DIR) && npm start

build:
	cd $(BACK_DIR) && mvn clean install
	cd $(FRONT_DIR) && npm run build

install:
	cd $(FRONT_DIR) && npm install

test:
	cd $(BACK_DIR) && mvn test
	cd $(FRONT_DIR) && npm run test

clean:
	cd $(BACK_DIR) && mvn clean
	cd $(FRONT_DIR) && rm -rf dist node_modules

stop:
	@echo "Stopping all processes..."
	@pkill -f "spring-boot:run" || true
	@pkill -f "ng serve" || true
