# Use OpenJDK 17 slim image
FROM openjdk:17-slim

# Set working directory
WORKDIR /app

# Copy the JAR file (make sure to build it first with: ./mvnw clean package)
COPY target/backend-flutter-0.0.1-SNAPSHOT.jar app.jar

# Expose port 8080
EXPOSE 8080

# Run the application with optimized JVM settings
# -Xms128m: initial heap size
# -Xmx256m: maximum heap size
# -XX:+UseG1GC: use G1 garbage collector (melhor para aplicações modernas)
# -XX:MaxGCPauseMillis=200: limitar pausa de GC a 200ms
CMD ["java", \
     "-Xms128m", \
     "-Xmx256m", \
     "-XX:+UseG1GC", \
     "-XX:MaxGCPauseMillis=200", \
     "-jar", "app.jar"]