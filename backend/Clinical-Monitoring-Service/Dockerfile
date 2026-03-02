# --- ETAPE 1 : Build du fichier JAR avec Maven ---
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# On copie le fichier pom.xml et on télécharge les dépendances (permet de mettre en cache)
COPY pom.xml .
RUN mvn dependency:go-offline

# On copie le code source et on compile
COPY src ./src
RUN mvn clean package -DskipTests

# --- ETAPE 2 : Exécution de l'application ---
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

# On copie uniquement le fichier .jar généré depuis l'étape 1
COPY --from=build /app/target/*.jar app.jar

# Lancer l'application
ENTRYPOINT ["java", "-jar", "app.jar"]