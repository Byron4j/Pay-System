FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY target/pay-order-1.0.0-SNAPSHOT.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-Xms512m", "-Xmx1024m", "-jar", "app.jar"]
