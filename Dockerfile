FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /workspace
COPY . .
RUN mvn -f campusconnect-backend/pom.xml \
    -Dcampusconnect.build.directory=/workspace/build \
    package

FROM eclipse-temurin:17-jre

WORKDIR /app
COPY --from=build /workspace/build/campusconnect-backend-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
