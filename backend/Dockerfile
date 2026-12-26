
# Stage 1: Build the application using Java 21 and Maven
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration first for better Docker caching
COPY pom.xml .

# Download dependencies with retry support
RUN mvn -B -Dmaven.wagon.http.retryHandler.count=5 dependency:go-offline

# Copy application source code
COPY src ./src

# Build Spring Boot application
RUN mvn -B -Dmaven.wagon.http.retryHandler.count=5 clean package -DskipTests

# Stage 2: Run application using Java 21 JRE
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy generated Spring Boot JAR
COPY --from=build /app/target/*.jar app.jar

# Create uploads directory
RUN mkdir -p /app/uploads

ENV PORT=8080

EXPOSE 8080

# Start application using UTC timezone
ENTRYPOINT ["sh", "-c", "java -Duser.timezone=UTC -Dserver.port=${PORT:-8080} -jar app.jar"]
