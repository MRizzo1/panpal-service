# Build stage
FROM gradle:jdk17 AS build
WORKDIR /app

# Copy build files
COPY build.gradle.kts settings.gradle.kts ./
COPY panpal-service-ng/build.gradle.kts panpal-service-ng/
COPY panpal-contract-ng/build.gradle.kts panpal-contract-ng/

# Download dependencies
RUN gradle --no-daemon dependencies

# Copy source code
COPY . .

# Build the application
RUN gradle --no-daemon :panpal-service-ng:bootJar

# Runtime stage
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copy the built JAR file
COPY --from=build /app/panpal-service-ng/build/libs/panpal-service-ng-*.jar app.jar

# Set environment variables
ENV SPRING_PROFILES_ACTIVE=prod
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Expose the default port
EXPOSE 8080

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]