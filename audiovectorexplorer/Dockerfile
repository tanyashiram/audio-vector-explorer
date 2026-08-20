# Build stage — compiles the app into an executable jar
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN ./mvnw clean package -DskipTests

# Run stage — just the JRE + the built jar, nothing else
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/audiovectorexplorer-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
