FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY target/pay-gateway-1.0.0-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "app.jar"]
