# =============================================================================
# Variables
# =============================================================================

# Nombre de la imagen y contenedor para tu aplicación
APP_IMAGE_NAME = rest-service-app
APP_CONTAINER_NAME = rest-service-container
KAFKA_CONTAINER_NAME = kafka

# Nombre del contenedor y contraseña para la base de datos PostgreSQL
DB_CONTAINER_NAME = my-postgres-db
DB_PASSWORD = mysecretpassword

# Nombre de la red de Docker compartida
NETWORK_NAME = rest-service-net


# =============================================================================
# Comandos de Red
# =============================================================================

.PHONY: create-network

# Crea la red si no existe
create-network:
	@if [ -z "$$(docker network ls | grep $(NETWORK_NAME))" ]; then \
		echo "--> Creando la red de Docker: $(NETWORK_NAME)..."; \
		docker network create $(NETWORK_NAME); \
	else \
		echo "--> La red $(NETWORK_NAME) ya existe."; \
	fi


# =============================================================================
# Comandos para la Aplicación
# =============================================================================

.PHONY: build run-app stop-app logs-app

# Construye la imagen Docker de la aplicación usando el Dockerfile
build:
	@echo "--> Construyendo la imagen de la aplicación: $(APP_IMAGE_NAME)..."
	docker build -t $(APP_IMAGE_NAME) .

# Ejecuta el contenedor de la aplicación, conectándolo a la red compartida
run-app:
	@echo "--> Ejecutando el contenedor de la aplicación: $(APP_CONTAINER_NAME)..."
	docker run --rm -d -p 8080:8080 --name $(APP_CONTAINER_NAME) --network=$(NETWORK_NAME) $(APP_IMAGE_NAME)

# Detiene el contenedor de la aplicación
stop-app:
	@echo "--> Deteniendo el contenedor de la aplicación..."
	docker stop $(APP_CONTAINER_NAME) 2>/dev/null || true

# Muestra los logs del contenedor de la aplicación
logs-app:
	@echo "--> Mostrando logs de la aplicación..."
	docker logs -f $(APP_CONTAINER_NAME)

bash-kafka:
	docker exec -it $(KAFKA_CONTAINER_NAME) bash

# =============================================================================
# Comandos para la Base de Datos (PostgreSQL)
# =============================================================================

.PHONY: run-db stop-db

# Descarga y ejecuta el contenedor de PostgreSQL, conectándolo a la red compartida
run-db:
	@echo "--> Ejecutando el contenedor de la base de datos: $(DB_CONTAINER_NAME)..."
	docker run --rm -d \
		-p 5432:5432 \
		--name $(DB_CONTAINER_NAME) \
		--network=$(NETWORK_NAME) \
		-e POSTGRES_PASSWORD=$(DB_PASSWORD) \
		postgres

# Detiene el contenedor de la base de datos
stop-db:
	@echo "--> Deteniendo el contenedor de la base de datos..."
	docker stop $(DB_CONTAINER_NAME) 2>/dev/null || true


# =============================================================================
# Comandos de Docker Compose
# =============================================================================

.PHONY: docker-up docker-down docker-logs

# Levanta los servicios definidos en docker-compose.yml
docker-up:
	@echo "--> Levantando los servicios de Docker Compose..."
	docker-compose up -d

# Detiene los servicios de Docker Compose
docker-down:
	@echo "--> Deteniendo los servicios de Docker Compose..."
	docker-compose down

# Muestra los logs de los servicios de Docker Compose
docker-logs:
	@echo "--> Mostrando los logs de los servicios de Docker Compose..."
	docker-compose logs -f


# =============================================================================
# Comandos de conveniencia
# =============================================================================

.PHONY: start stop clean

# Inicia la red, la base de datos y la aplicación
start: create-network run-db build
	@echo "--> Esperando a que la base de datos se inicie (5 segundos)..."
	@sleep 5
	@$(MAKE) run-app

# Detiene todos los contenedores
stop: stop-app stop-db

# Limpia la imagen de la aplicación (no la de postgres)
clean:
	@echo "--> Eliminando la imagen de la aplicación..."
	docker rmi $(APP_IMAGE_NAME)
