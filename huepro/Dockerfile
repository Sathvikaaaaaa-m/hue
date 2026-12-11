FROM eclipse-temurin:17-jdk AS build

WORKDIR /app

COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src

RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -B -DskipTests package

FROM eclipse-temurin:17-jre

WORKDIR /app

RUN useradd --system --no-create-home app

COPY --from=build /app/target/*.jar app.jar

ENV UPLOAD_DIR=/tmp/uploads
ENV SPRING_PROFILES_ACTIVE=prod
ENV UPLOADS_ENABLED=false

USER app

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65", "-XX:+UseSerialGC", "-jar", "app.jar"]