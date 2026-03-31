# Java 21 Selenium Boilerplate (Gradle 9)

This project is a starter template for UI test automation using:
- Java 21
- Selenium (Java)
- JUnit 5
- Gradle 9
- Gradle HTML test reporting
- Docker + Selenium Grid (standalone Chrome)

It is intended to help future testers start quickly and run tests either locally or in containers.

> This template is Gradle-only. Maven is not required.

## Project Structure

```text
.
|-- build.gradle
|-- settings.gradle
|-- Dockerfile
|-- docker-compose.yml
`-- src
    `-- test
        `-- java
            `-- org/example
                |-- core
                |   |-- BaseUiTest.java
                |   `-- DriverFactory.java
                |-- reporting
                |   `-- ReportMailer.java
                `-- tests
                    `-- ExampleDotComTest.java
```

## Requirements

- JDK 21
- Gradle 9.x
- Docker Desktop (for containerized runs)

## Quick Verify

Fastest way to confirm everything is wired correctly:

```powershell
docker compose run --rm --build tests gradle --no-daemon test
```

Then open:

```text
build/reports/tests/test/index.html
```

## Quick Start (Local)

Run the default test suite (headless Chrome):

```powershell
gradle --no-daemon test
```

Run headed mode locally:

```powershell
gradle --no-daemon test -Dheadless=false
```

Run Firefox locally:

```powershell
gradle --no-daemon test -Dbrowser=firefox
```

Open the generated local HTML report:

```text
build/reports/tests/test/index.html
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

To run tests directly in the `tests` service:

```powershell
docker compose run --rm --build tests gradle --no-daemon test
```

## How Configuration Works

The test runtime supports these parameters:

- `-Dbrowser=chrome|firefox` (default: `chrome`)
- `-Dheadless=true|false` (default: `true`)
- `SELENIUM_REMOTE_URL` (optional)

Behavior:
- If `SELENIUM_REMOTE_URL` is set, tests run on remote Selenium Grid.
- If `SELENIUM_REMOTE_URL` is not set, tests run with local browser drivers managed by Selenium Manager (built into Selenium 4+).
- `gradle test` creates an HTML test report at `build/reports/tests/test/index.html`.

## Email Test Reports (Optional)

This boilerplate includes `ReportMailer` and two Gradle tasks:

- `sendEmailReport`: runs tests, then sends summary + report attachment.
- `sendEmailReportOnFailure`: runs tests, sends only when failures/errors exist.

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
gradle --no-daemon sendEmailReport
```

Failure-only mode:

```powershell
gradle --no-daemon sendEmailReportOnFailure --continue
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
  tests gradle --no-daemon sendEmailReport
```

Failure-only mode in Docker/WSL:

```bash
docker compose run --rm --build \
  -e SMTP_HOST -e SMTP_PORT -e SMTP_USERNAME -e SMTP_PASSWORD \
  -e REPORT_EMAIL_TO -e REPORT_EMAIL_FROM -e REPORT_EMAIL_SUBJECT \
  tests gradle --no-daemon sendEmailReportOnFailure --continue
```

Example remote run without docker-compose:

```powershell
$env:SELENIUM_REMOTE_URL="http://localhost:4444/wd/hub"
gradle --no-daemon test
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

## Troubleshooting

- **`Unsupported browser`**: Pass `-Dbrowser=chrome` or `-Dbrowser=firefox`.
- **Cannot connect to Grid**: Verify `SELENIUM_REMOTE_URL` and that Selenium container is healthy.
- **Chrome crashes in Docker**: Ensure Docker has enough memory and keep `shm_size: 2gb`.
- **Java version errors**: Confirm `java -version` returns 21.
- **Email failed**: Validate SMTP credentials, TLS requirements, and outbound network access.

## Dependency Versions

Current versions are managed in `build.gradle`:
- Selenium: `4.31.0`
- JUnit Jupiter: `5.11.4`

Update these values as newer releases become available.


