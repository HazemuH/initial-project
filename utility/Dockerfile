ARG BASE_JDK_IMAGE=eclipse-temurin:21-jdk
ARG BASE_JRE_IMAGE=eclipse-temurin:21-jre-alpine

FROM ${BASE_JDK_IMAGE} AS builder
WORKDIR /workspace
ENV GRADLE_USER_HOME=/root/.gradle
COPY . .
RUN ./gradlew :utility:bootJar --no-daemon --stacktrace --info

FROM ${BASE_JRE_IMAGE} AS runtime
RUN apk add --no-cache curl
ENV JAVA_OPTS="-XX:+UseZGC -XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom"
WORKDIR /app
COPY --from=builder /workspace/utility/build/libs/*.jar /app/app.jar
EXPOSE 8082
USER 10001
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"] 