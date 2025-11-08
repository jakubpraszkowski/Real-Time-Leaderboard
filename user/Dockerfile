FROM maven:3.9-eclipse-temurin-17-focal AS builder

WORKDIR /build

COPY pom.xml .
COPY user/pom.xml user/pom.xml

RUN --mount=type=cache,target=/root/.m2 mvn -B -pl user -am dependency:go-offline -DskipTests

COPY user/src/ user/src/

RUN --mount=type=cache,target=/root/.m2 mvn -B -pl user -am clean package -DskipTests

FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

ARG APP_USER=appuser
ARG APP_GROUP=appgroup
RUN groupadd -r ${APP_GROUP} && useradd -r -g ${APP_GROUP} ${APP_USER}

COPY --from=builder /build/user/target/*.jar app.jar
RUN chown -R ${APP_USER}:${APP_GROUP} /app
USER ${APP_USER}

EXPOSE 8080

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
