# Etapa 1: compila o projeto
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
# Baixa as dependências antes do código, para aproveitar o cache nos próximos builds
RUN sh ./gradlew dependencies --no-daemon
COPY src src
RUN sh ./gradlew test bootJar --no-daemon

# Etapa 2: imagem final, só com o Java necessário para rodar
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN adduser -D -H app
COPY --from=build /app/build/libs/app.jar app.jar
USER app
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70"
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=60s --retries=5 \
  CMD wget -qO- http://127.0.0.1:8080/actuator/health/liveness || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
