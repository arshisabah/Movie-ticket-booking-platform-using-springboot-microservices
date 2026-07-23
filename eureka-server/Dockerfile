FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml ./
COPY eureka-server/pom.xml eureka-server/pom.xml
# Layer caching note: for a real multi-module build, run this Dockerfile
# from the repo root with the parent pom + this module's pom copied in,
# then the sources, so dependency resolution is cached between builds.
COPY eureka-server/src eureka-server/src
RUN mvn -pl eureka-server -am package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/eureka-server/target/eureka-server.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
