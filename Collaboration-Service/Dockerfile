FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Container port is set via SERVER_PORT (8085/8086/8087 in compose)
EXPOSE 8085 8086 8087
ENTRYPOINT ["java","-jar","app.jar"]