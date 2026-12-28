FROM maven:3.9-eclipse-temurin-25 AS jar
WORKDIR /build
COPY pom.xml .
COPY src/main/ src/main/
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -Dmaven.test.skip=true package org.springframework.boot:spring-boot-maven-plugin:4.1.1:repackage

FROM eclipse-temurin:25-jre AS backend
WORKDIR /app
COPY --from=jar /build/target/econ-market-sim-*.jar app.jar
USER 10001:10001
ENTRYPOINT ["java","--enable-preview","-jar","app.jar"]

FROM node:22-bookworm-slim AS ui
WORKDIR /ui
COPY src/ui/package*.json ./
RUN npm ci --include=dev
COPY src/ui/ ./
RUN ./node_modules/.bin/tailwindcss -i ./style.css -o ./dist/output.css --minify \
 && mkdir /public \
 && cp -r *.html fonts dist /public/ \
 && for f in *.js *.ttf *.ico assets images; do if [ -e "$f" ]; then cp -r "$f" /public/; fi; done \
 && find /public -type f \( -name '*.html' -o -name '*.js' \) -exec sed -i 's|http://localhost:8080/api/|/api/|g' {} +

FROM nginx:alpine AS frontend
COPY marketsim.nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=ui /public/ /usr/share/nginx/html/
