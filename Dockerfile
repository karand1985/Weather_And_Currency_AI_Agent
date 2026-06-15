# Stage 1: Build the JAR
FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /app

# Copy only the files needed for the build
COPY pom.xml .
COPY src ./src

# Run the Maven build to create the JAR file
RUN mvn clean package -DskipTests

# Stage 2: Create the final lean image
FROM eclipse-temurin:25-jdk-alpine
WORKDIR /app

# Copy the JAR from the 'build' stage into this fresh image
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]