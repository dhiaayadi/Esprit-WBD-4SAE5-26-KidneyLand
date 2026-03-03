# Étape 1 : Construction (Build) avec Java 21
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Étape 2 : Lancement (Run) avec Java 21
FROM eclipse-temurin:21-jdk-alpine
RUN apk add --no-cache curl
WORKDIR /app
# Use a wildcard that is likely to match the executable jar and copy it as app.jar
COPY --from=build /app/target/eureka-server-*.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]
