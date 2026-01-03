# ===============================
# Dockerfile for Spring Boot WAR app
# ===============================

# Use Eclipse Temurin JDK (modern and official)
FROM eclipse-temurin:17-jdk

# Set working directory
WORKDIR /app

# Copy built WAR file
COPY /target/asp.war asp.war

# Expose Spring Boot port
EXPOSE 8080

# Run the WAR file
ENTRYPOINT ["java", "-jar", "asp.war"]
