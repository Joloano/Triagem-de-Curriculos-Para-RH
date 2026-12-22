FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src src
RUN mvn -B -ntp package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --no-create-home triagem
COPY --from=build /app/target/triagem-*.jar app.jar
USER triagem
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
