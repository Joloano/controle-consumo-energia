# ---------- Etapa 1: compilar ----------
# Imagem com Maven e JDK 17 (a mesma usada na aula de Docker)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Baixa as dependências antes de copiar o código: se só o código mudar,
# o Docker reaproveita esta camada e o build fica bem mais rápido
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Etapa 2: executar ----------
# Só o JRE, sem Maven nem código-fonte: imagem final menor
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/energia-*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
