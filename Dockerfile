FROM gradle:8.10-jdk17 AS build

WORKDIR /app
COPY . .

RUN gradle war --no-daemon

FROM payara/server-full:6.2024.6-jdk17

COPY --from=build /app/build/libs/ROOT.war /opt/payara/ROOT.war

RUN echo "deploy --contextroot / --name ROOT /opt/payara/ROOT.war" > $POSTBOOT_COMMANDS

EXPOSE 8080 4848