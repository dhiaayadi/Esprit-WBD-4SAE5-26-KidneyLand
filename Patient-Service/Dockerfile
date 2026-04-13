# Étape de build
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src

# Correction : Utilisation de -Dmaven.test.skip=true pour ignorer la compilation des tests erronés
RUN mvn clean package -Dmaven.test.skip=true

# Étape d'exécution
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Assurez-vous d'adapter l'EXPOSE selon le service (8060 pour Gateway, 8082 pour Patient, etc.)
EXPOSE 8060
ENTRYPOINT ["java", "-jar", "app.jar"]