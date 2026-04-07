FROM amazoncorretto:21.0.1-alpine3.18 AS runner

ENV APP_USER spring
ENV APP_GROUP spring

RUN addgroup -S $APP_USER && adduser -S $APP_USER -G $APP_USER

ENV TZ America/Sao_Paulo
ENV JVM_USER_TIMEZONE America/Sao_Paulo
ENV JAVA_OPTS -XX:+UseG1GC -Xms768m -Xmx1024m

WORKDIR /app

COPY target/route-info-service*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
