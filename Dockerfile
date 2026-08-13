# ---------- Etapa 1: build del WAR ----------
FROM gradle:8.10-jdk17 AS build

WORKDIR /app
COPY . .

RUN gradle war --no-daemon

FROM payara/micro:6.2024.6-jdk17

COPY --from=build /app/build/libs/ROOT.war /opt/payara/deployments/ROOT.war

ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java \
  -Xss256k \
  -Xms96m \
  -Xmx320m \
  -XX:MaxMetaspaceSize=128m \
  -XX:+UseSerialGC \
  -XX:TieredStopAtLevel=1 \
  -Djava.awt.headless=true \
  -jar /opt/payara/payara-micro.jar \
  --deploy /opt/payara/deployments/ROOT.war \
  --contextroot / \
  --port ${PORT} \
  --noCluster \
  --minHttpThreads 2 \
  --maxHttpThreads 10 \
  --disablephonehome"]
