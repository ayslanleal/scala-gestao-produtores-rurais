FROM hseeberger/scala-sbt:17.0.2_1.6.2_2.13.16 as builder

WORKDIR /app

COPY build.sbt .
COPY project/ project/

RUN sbt update

COPY . .

RUN sbt clean stage

FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

COPY --from=builder /app/target/universal/stage .

RUN groupadd -r appuser && useradd -r -g appuser appuser
RUN chown -R appuser:appuser /app
USER appuser

EXPOSE 9000

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:9000/api/health || exit 1

CMD ["bin/gestao-produtores-rurais", "-Dplay.http.secret.key=${APPLICATION_SECRET}"]