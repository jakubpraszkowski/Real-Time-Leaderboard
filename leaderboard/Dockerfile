FROM gradle:8.10.2-jdk21 AS builder
WORKDIR /build

COPY build.gradle settings.gradle ./

RUN --mount=type=cache,target=/home/gradle/.gradle gradle dependencies --no-daemon || return 0

COPY src ./src

RUN --mount=type=cache,target=/home/gradle/.gradle gradle clean build -x test --no-daemon

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

ARG APP_USER=appuser
ARG APP_GROUP=appgroup
RUN groupadd -r ${APP_GROUP} && useradd -r -g ${APP_GROUP} ${APP_USER}

COPY --from=builder /build/build/libs/*.jar app.jar
RUN chown -R ${APP_USER}:${APP_GROUP} /app
USER ${APP_USER}

EXPOSE 8081

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
