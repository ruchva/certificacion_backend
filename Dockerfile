FROM docker.io/eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY . .

RUN ./mvnw clean package -DskipTests


FROM docker.io/eclipse-temurin:21-jre
WORKDIR /app
# Copiar certificado
ADD docker/minedu.crt /tmp/minedu.crt

# Importarlo al keystore global del JDK
RUN keytool -importcert -trustcacerts -noprompt \
  -alias minedu \
  -file /tmp/minedu.crt \
  -cacerts \
  -storepass changeit
COPY --from=build /app/target/diploma-backend-0.0.1-SNAPSHOT.jar app.jar

ADD https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/latest/download/opentelemetry-javaagent.jar opentelemetry-javaagent.jar


EXPOSE 5000

ENV \
  OTEL_SERVICE_NAME=diploma-backend \
  OTEL_RESOURCE_ATTRIBUTES=service.name=diploma-backend,service.namespace=diploma-system,env=production \
  OTEL_EXPORTER_OTLP_PROTOCOL=grpc \
  OTEL_EXPORTER_OTLP_ENDPOINT=http://10.8.0.4:4317 \
  OTEL_LOGS_EXPORTER=otlp \
  OTEL_METRICS_EXPORTER=otlp \
  OTEL_TRACES_EXPORTER=otlp

#ENTRYPOINT ["java", "-javaagent:/app/opentelemetry-javaagent.jar", "-Dserver.port=5000", "-Dserver.address=0.0.0.0", "-jar", "/app/app.jar"]
#ENTRYPOINT ["sh","-c","exec java -cp app.jar org.springframework.boot.loader.launch.PropertiesLauncher --server.port=5000 --server.address=0.0.0.0"]

ENTRYPOINT ["sh", "-c", "exec java -javaagent:/app/opentelemetry-javaagent.jar -cp /app/app.jar org.springframework.boot.loader.launch.PropertiesLauncher --server.port=5000 --server.address=0.0.0.0"]