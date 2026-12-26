FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/criptografia-0.0.1-SNAPSHOT.jar /app/criptografia.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/criptografia.jar"]
