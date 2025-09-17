# syntax=docker/dockerfile:1

FROM eclipse-temurin:21-jdk AS builder
WORKDIR /workspace
COPY . .
RUN ./gradlew :utility:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine AS runtime
RUN apk add --no-cache curl
ENV JAVA_OPTS="-XX:+UseZGC -XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom"
WORKDIR /app
COPY --from=builder /workspace/utility/build/libs/*.jar /app/app.jar
EXPOSE 8082
USER 10001
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"] 