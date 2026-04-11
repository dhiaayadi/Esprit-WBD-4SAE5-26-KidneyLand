# Etape 1 : Build
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Etape 2 : Run
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
# On copie le build et on le nomme app.jar dans le dossier courant (/app)
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# On lance app.jar (sans le slash / au début, pour qu'il cherche dans /app)
ENTRYPOINT ["java", "-jar", "app.jar"]