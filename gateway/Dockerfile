
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /workspace
ENV GRADLE_USER_HOME=/root/.gradle
COPY . .
RUN ./gradlew :gateway:bootJar --no-daemon --stacktrace --info

FROM eclipse-temurin:21-jre-alpine AS runtime
RUN apk add --no-cache curl
ENV JAVA_OPTS="-XX:+UseZGC -XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom"
WORKDIR /app
COPY --from=builder /workspace/gateway/build/libs/*.jar /app/app.jar
EXPOSE 8080
USER 10001
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"] 