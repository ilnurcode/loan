FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY common-events/pom.xml common-events/pom.xml
COPY application-service/pom.xml application-service/pom.xml
COPY scoring-service/pom.xml scoring-service/pom.xml
RUN mvn -pl application-service -am dependency:go-offline
COPY common-events common-events
COPY application-service application-service
RUN mvn -pl application-service -am package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/application-service/target/application-service-0.1.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
