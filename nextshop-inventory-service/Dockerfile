FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/nextshop-inventory-service-*.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", \
    "-Xms512m", \
    "-Xmx1024m", \
    "-XX:+UseG1GC", \
    "-XX:MaxGCPauseMillis=200", \
    "-Dspring.profiles.active=docker", \
    "-jar", \
    "app.jar"]

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8083/actuator/health || exit 1