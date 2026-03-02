# Étape 1 : Build avec Maven et Java 17
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copie du pom.xml et téléchargement des dépendances (cache optimisé)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copie du code source et compilation
COPY src ./src
RUN mvn clean package -DskipTests -Dfile.encoding=UTF-8

# Étape 2 : Image finale légère avec Java 17
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

# On récupère le JAR généré à l'étape précédente
COPY --from=build /app/target/*.jar app.jar

# Configuration pour éviter les problèmes d'encodage au runtime
ENV JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8"

ENTRYPOINT ["java","-jar","app.jar"]