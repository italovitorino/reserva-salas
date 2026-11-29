FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd -r app
COPY target/reserva-salas.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
