## Build
FROM eclipse-temurin:17-jdk AS build
WORKDIR /src

# Gradle-Wrapper and Build-Files first
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN chmod +x gradlew

COPY src src

# cap Gradle-Heap on device with little RAM
ENV GRADLE_OPTS="-Xmx512m"
RUN ./gradlew --no-daemon -x test shadowJar

## Runtime
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /src/build/libs/funk3F-*.jar /app/funk3F.jar

# The bot reads "config" and writes "logs" relative to the working directory.
# Both are mounted as volumes in docker-compose.yml.
RUN mkdir -p /app/config /app/logs && chown -R 1000:1000 /app
USER 1000:1000

ENV JAVA_OPTS="-Xmx256m"

# exec, so that the JVM becomes PID 1 and SIGTERM (from 'docker stop') triggers the shutdown hook
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/funk3F.jar"]
