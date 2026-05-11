FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY common-events/pom.xml common-events/pom.xml
COPY application-service/pom.xml application-service/pom.xml
COPY scoring-service/pom.xml scoring-service/pom.xml
RUN mvn -pl scoring-service -am dependency:go-offline
COPY common-events common-events
COPY scoring-service scoring-service
RUN mvn -pl scoring-service -am package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/scoring-service/target/scoring-service-0.1.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
