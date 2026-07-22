FROM eclipse-temurin:23-jdk-alpine

WORKDIR /app

COPY target/bagService-0.0.1-SNAPSHOT.jar app.jar
#COPY target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]