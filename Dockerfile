# --- Etapa 1: Construcción con Maven ---
# Usamos una imagen que contiene Maven y JDK 21 para construir nuestro proyecto.
FROM maven:3.9-eclipse-temurin-21 AS builder

# Establecemos el directorio de trabajo dentro del contenedor.
WORKDIR /app

# Copiamos el pom.xml primero para aprovechar el cache de Docker.
# Las dependencias solo se descargarán de nuevo si el pom.xml cambia.
COPY pom.xml .
RUN mvn dependency:go-offline

# Copiamos el resto del código fuente de la aplicación.
COPY src ./src

# Construimos la aplicación, empaquetándola en un archivo JAR.
# Saltamos los tests para acelerar la construcción de la imagen.
RUN mvn package -DskipTests


# --- Etapa 2: Imagen final ---
# Usamos una imagen ligera que solo contiene el Java Runtime Environment (JRE).
FROM eclipse-temurin:21-jre-alpine

# Establecemos el directorio de trabajo.
WORKDIR /app

# Copiamos solo el archivo JAR construido desde la etapa 'builder'.
COPY --from=builder /app/target/rest-service-0.0.1-SNAPSHOT.jar app.jar

# Exponemos el puerto 8080, que es el puerto por defecto de Spring Boot.
EXPOSE 8080

# Comando para ejecutar la aplicación cuando el contenedor se inicie.
#ENTRYPOINT ["java", "-jar", "app.jar"]
ENTRYPOINT ["java", "-Dspring.profiles.active=docker", "-jar", "app.jar"]