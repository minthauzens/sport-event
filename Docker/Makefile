# Makefile for managing the dev container and Spring Boot app
include .env
export

APP_CONTAINER=app
DB_CONTAINER=db

.PHONY: run build test shell logs db-coonnect

# Start Spring Boot
run:
	docker-compose exec $(APP_CONTAINER) mvn spring-boot:run

# Build the application
build:
	docker-compose exec $(APP_CONTAINER) mvn clean package

# Run tests
test:
	docker-compose exec $(APP_CONTAINER) mvn test

# Shell into the java container
shell:
	docker-compose exec $(APP_CONTAINER) bash

# View logs
logs:
	docker-compose logs -f $(APP_CONTAINER)


db-connect:
	docker-compose exec $(DB_CONTAINER) psql -U $(DB_USER) -d $(DB_NAME)