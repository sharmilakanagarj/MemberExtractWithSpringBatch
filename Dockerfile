# ---- Build stage: compile the Spring Boot jar with the Maven wrapper ----
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Copy the wrapper and pom first so dependencies are cached between builds
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src/ src/
# Tests need a running PostgreSQL, so they are skipped inside the image build
RUN ./mvnw -B -q package -DskipTests

# ---- Run stage: small JRE image with only the jar ----
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN mkdir -p /app/output
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
