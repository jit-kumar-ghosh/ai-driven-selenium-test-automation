# Test runner only. The browsers run in the Selenium Grid containers (see docker-compose.yml).
FROM node:22-bookworm-slim AS node

FROM maven:3.9-eclipse-temurin-17

# Node.js and the Allure CLI, for the Allure report
COPY --from=node /usr/local/bin/node /usr/local/bin/node
COPY --from=node /usr/local/lib/node_modules /usr/local/lib/node_modules
RUN node /usr/local/lib/node_modules/npm/bin/npm-cli.js install --global allure@3.22.1

WORKDIR /app

# Download dependencies in their own layer so code changes do not repeat it
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY allurerc.json .
COPY qa-pom qa-pom
RUN mvn -B test-compile
