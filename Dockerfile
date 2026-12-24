# Builder stage
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /application
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} /application/application.jar

# Final stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /application
COPY --from=builder /application/application.jar /application/application.jar
ENTRYPOINT ["java", "-jar", "/application/application.jar"]
EXPOSE 8080
