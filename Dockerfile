# ---------- Etapa 1: build del WAR ----------
FROM gradle:8.10-jdk17 AS build

WORKDIR /app
COPY . .

RUN gradle war --no-daemon

# ---------- Etapa 2: Apache Tomcat 10.1 (Servlet 6 / Jakarta EE 10) ----------
FROM tomcat:10.1-jre17-temurin

# Sin las aplicaciones de ejemplo ni el manager: menos memoria y menos superficie de ataque
RUN rm -rf /usr/local/tomcat/webapps/* \
 && sed -i 's|<Connector port="8080" protocol="HTTP/1.1"|<Connector port="${port.http}" protocol="HTTP/1.1" maxThreads="40" minSpareThreads="2" acceptCount="100" compression="on" compressionMinSize="1024" compressibleMimeType="text/html,text/css,application/javascript,application/json,image/svg+xml" server=""|' /usr/local/tomcat/conf/server.xml \
 && grep -q 'port.http' /usr/local/tomcat/conf/server.xml

COPY --from=build /app/build/libs/ROOT.war /usr/local/tomcat/webapps/ROOT.war

RUN mkdir -p /app/uploads
ENV PORT=8080 \
    UPLOAD_DIR=/app/uploads
EXPOSE 8080

CMD ["sh", "-c", "export JAVA_OPTS=\"-Dport.http=${PORT} -Xss512k -Xms64m -Xmx256m -XX:MaxMetaspaceSize=128m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:+ExitOnOutOfMemoryError -Djava.awt.headless=true -Djava.security.egd=file:/dev/./urandom\"; exec catalina.sh run"]
