# Java 21 Selenium Boilerplate

This project is a starter template for UI test automation using:
- Java 21
- Selenium (Java)
- JUnit 5
- Surefire HTML reporting
- Docker + Selenium Grid (standalone Chrome)

It is intended to help future testers start quickly and run tests either locally or in containers.

## Project Structure

```text
.
|-- pom.xml
|-- Dockerfile
|-- docker-compose.yml
`-- src
    `-- test
        `-- java
            `-- org/example
                |-- core
                |   |-- BaseUiTest.java
                |   `-- DriverFactory.java
                `-- tests
                    `-- ExampleDotComTest.java
```

## Requirements

- JDK 21
- Maven 3.9+
- Docker Desktop (for containerized runs)

## Quick Start (Local)

1. Run the default test suite (headless Chrome):

```powershell
mvn test
```

Generate a local HTML report:

```powershell
mvn verify
```

Open the generated report:

```text
target/reports/surefire.html
```

2. Run headed mode locally:

```powershell
mvn test -Dheadless=false
```

3. Run Firefox locally:

```powershell
mvn test -Dbrowser=firefox
```

## Quick Start (Dockerized)

Run tests inside Docker against Selenium standalone Chrome:

```powershell
docker compose up --build --abort-on-container-exit
```

After execution, clean up containers:

```powershell
docker compose down
```

To also generate the local HTML report in container execution:

```powershell
docker compose run --rm --build tests mvn -B verify
```

## How Configuration Works

The test runtime supports these parameters:

- `-Dbrowser=chrome|firefox` (default: `chrome`)
- `-Dheadless=true|false` (default profile sets `true`)
- `SELENIUM_REMOTE_URL` (optional)

Behavior:
- If `SELENIUM_REMOTE_URL` is set, tests run on remote Selenium Grid.
- If `SELENIUM_REMOTE_URL` is not set, tests run with local browser drivers managed by Selenium Manager (built into Selenium 4+).
- `mvn verify` additionally creates an HTML test report at `target/reports/surefire.html`.

## Email Test Reports (Optional)

This boilerplate includes `ReportMailer` and an `email-report` Maven profile.
When enabled, it sends a summary email and attaches the HTML report (if present).

Available profiles:

- `email-report`: sends after every `verify` run.
- `email-report-on-failure`: sends only when tests have failures or errors.

Required environment variables:

- `SMTP_HOST`
- `SMTP_PORT` (optional, default `587`)
- `SMTP_USERNAME`
- `SMTP_PASSWORD`
- `REPORT_EMAIL_TO`
- `REPORT_EMAIL_FROM` (optional, defaults to `SMTP_USERNAME`)
- `REPORT_EMAIL_SUBJECT` (optional)

Run locally:

```powershell
$env:SMTP_HOST="smtp.your-company.com"
$env:SMTP_PORT="587"
$env:SMTP_USERNAME="automation@your-company.com"
$env:SMTP_PASSWORD="your-app-password"
$env:REPORT_EMAIL_TO="qa-team@your-company.com"
$env:REPORT_EMAIL_FROM="automation@your-company.com"
$env:REPORT_EMAIL_SUBJECT="Nightly UI Tests"
mvn verify -Pemail-report
```

Failure-only mode:

```powershell
mvn verify -Pemail-report-on-failure
```

Run in Docker/WSL:

```bash
export SMTP_HOST="smtp.your-company.com"
export SMTP_PORT="587"
export SMTP_USERNAME="automation@your-company.com"
export SMTP_PASSWORD="your-app-password"
export REPORT_EMAIL_TO="qa-team@your-company.com"
export REPORT_EMAIL_FROM="automation@your-company.com"
export REPORT_EMAIL_SUBJECT="Nightly UI Tests"
docker compose run --rm --build \
  -e SMTP_HOST -e SMTP_PORT -e SMTP_USERNAME -e SMTP_PASSWORD \
  -e REPORT_EMAIL_TO -e REPORT_EMAIL_FROM -e REPORT_EMAIL_SUBJECT \
  tests mvn -B verify -Pemail-report
```

Failure-only mode in Docker/WSL:

```bash
docker compose run --rm --build \
  -e SMTP_HOST -e SMTP_PORT -e SMTP_USERNAME -e SMTP_PASSWORD \
  -e REPORT_EMAIL_TO -e REPORT_EMAIL_FROM -e REPORT_EMAIL_SUBJECT \
  tests mvn -B verify -Pemail-report-on-failure
```

Example remote run without docker-compose:

```powershell
$env:SELENIUM_REMOTE_URL="http://localhost:4444/wd/hub"
mvn test
```

## Writing New Tests

1. Add a new class under `src/test/java/org/example/tests`.
2. Extend `BaseUiTest` to get automatic driver setup/teardown.
3. Use `driver` in your test methods.

Example skeleton:

```java
package org.example.tests;

import org.example.core.BaseUiTest;
import org.junit.jupiter.api.Test;

class LoginTest extends BaseUiTest {
    @Test
    void userCanOpenLoginPage() {
        driver.get("https://your-app/login");
    }
}
```

## Recommended Next Enhancements

- Add Page Object Model classes under `src/test/java/org/example/pages`
- Add retry logic and richer reporting (Allure, Extent, or Surefire reports)
- Add CI pipeline (GitHub Actions, Jenkins, Azure DevOps)
- Add environment profiles (dev, qa, staging, prod)

## Troubleshooting

- **`Unsupported browser`**: Pass `-Dbrowser=chrome` or `-Dbrowser=firefox`.
- **Cannot connect to Grid**: Verify `SELENIUM_REMOTE_URL` and that Selenium container is healthy.
- **Chrome crashes in Docker**: Ensure Docker has enough memory and keep `shm_size: 2gb`.
- **Java version errors**: Confirm `java -version` returns 21.
- **Email failed**: Validate SMTP credentials, TLS requirements, and outbound network access.

## Dependency Versions

Current versions are managed in `pom.xml` properties:
- Selenium: `4.31.0`
- JUnit Jupiter: `5.11.4`

Update these properties as newer releases become available.


