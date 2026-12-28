FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/heal2me-0.0.1-SNAPSHOT.jar app.jar

# Las citas se guardan en hora española y los servidores suelen ir en UTC
ENV JAVA_TOOL_OPTIONS="-Duser.timezone=Europe/Madrid -XX:MaxRAMPercentage=70"
# Detrás de un proxy, usa la IP real del visitante para limitar los intentos de login
ENV SERVER_FORWARD_HEADERS_STRATEGY=native

USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
