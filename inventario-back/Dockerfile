FROM amazoncorretto:21-alpine-jdk
RUN apk add --no-cache fontconfig ttf-dejavu
COPY target/inventario-backend.jar /usr/local/lib/inventario-backend.jar
ENTRYPOINT ["java", "-jar", "/usr/local/lib/inventario-backend.jar"]
