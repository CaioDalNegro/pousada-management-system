# Etapa 1: compila a API. Nada daqui vai para a imagem final, além do .jar.
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
# As dependências só são baixadas de novo se o pom.xml mudar.
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN sh mvnw -q -B dependency:go-offline
COPY src src
# Os testes precisam do Docker, que não existe aqui dentro. Rode-os antes de publicar.
RUN sh mvnw -q -B package -Dmaven.test.skip=true

# Etapa 2: só o necessário para executar.
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/pousada-*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=prod
# Sem privilégios de administrador dentro do contêiner.
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
