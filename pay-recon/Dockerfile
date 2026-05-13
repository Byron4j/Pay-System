FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY target/pay-recon-1.0.0-SNAPSHOT.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "app.jar"]
