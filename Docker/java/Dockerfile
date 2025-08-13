FROM maven:3.9.11-eclipse-temurin

# Install make and other helpful dev tools
RUN apt-get update && apt-get install -y make curl git && rm -rf /var/lib/apt/lists/*

WORKDIR /app
