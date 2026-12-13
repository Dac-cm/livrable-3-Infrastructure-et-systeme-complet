# Build the Angular frontend
FROM node:24-alpine AS frontend-build

WORKDIR /app/frontend

COPY frontend/package*.json ./
RUN npm ci

COPY frontend/ ./
RUN npm run build


# Build the Spring Boot backend and include the frontend
FROM eclipse-temurin:21-jdk-jammy AS backend-build

WORKDIR /app

COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle.kts ./
COPY src ./src

COPY --from=frontend-build \
    /app/frontend/dist/frontend/browser/ \
    /app/src/main/resources/static/

RUN chmod +x gradlew \
    && ./gradlew bootJar -x test --no-daemon \
    && cp "$(find build/libs -maxdepth 1 -name '*.jar' ! -name '*-plain.jar' -print -quit)" /app/app.jar


# Run the application
FROM eclipse-temurin:21-jre-jammy AS runtime

WORKDIR /app

COPY --from=backend-build /app/app.jar ./app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-Duser.timezone=America/Toronto", "-jar", "/app/app.jar"]
