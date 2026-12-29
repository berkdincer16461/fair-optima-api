# Ana API. 1) Derleme asamasi  2) Yalnizca JRE ve jar iceren kucuk calisma imaji
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /build
ENV MAVEN_OPTS="-Xmx512m"
COPY pom.xml .
COPY src/main ./src/main
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app && mkdir -p /data/rag-index && chown -R app:app /data
COPY --from=build /build/target/*.jar app.jar
USER app
EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=60", "-XX:+UseSerialGC", "-jar", "app.jar"]
