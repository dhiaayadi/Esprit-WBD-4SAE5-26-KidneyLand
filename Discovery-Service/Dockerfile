# On part d'une version légère de Java 21 (comme votre backend)
FROM eclipse-temurin:21-jdk-alpine

# On ajoute un volume temporaire (optionnel mais recommandé pour Tomcat)
VOLUME /tmp

# On copie le JAR généré par Maven vers l'image Docker
# Assurez-vous que le nom du jar correspond (le * permet de prendre n'importe quel nom)
COPY target/*.jar app.jar

# La commande pour lancer l'app
ENTRYPOINT ["java","-jar","/app.jar"]