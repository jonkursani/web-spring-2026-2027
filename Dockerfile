# faza 1: JDK dhe Maven e ndërtojnë jar-in
FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY . .
RUN sh mvnw -q package -DskipTests

# faza 2: vetëm JRE dhe jar-i
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /src/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
