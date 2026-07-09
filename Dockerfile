FROM maven:3.9.11-eclipse-temurin-17 AS build

WORKDIR /workspace

COPY pom.xml ./
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

RUN groupadd --system statharbor \
    && useradd --system --gid statharbor --home-dir /app --shell /usr/sbin/nologin statharbor

COPY --from=build /workspace/target/universal-data-backend.jar /app/app.jar

ENV TZ=Asia/Shanghai \
    SERVER_PORT=10010 \
    SPRING_PROFILES_ACTIVE=docker

EXPOSE 10010

USER statharbor

ENTRYPOINT ["sh", "-c", ": \"${SPRING_DATASOURCE_PASSWORD:?SPRING_DATASOURCE_PASSWORD is required}\"; exec java ${JAVA_OPTS:-} -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom -jar /app/app.jar"]
