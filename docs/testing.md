# Testing

## Backend

The backend uses Maven-based test execution with unit and integration coverage.

Common commands:

```bash
cd server
chmod +x mvnw
./mvnw -B clean test
./mvnw -B failsafe:integration-test failsafe:verify
```

The backend `pom.xml` includes support for:

- JUnit 5
- Mockito
- AssertJ
- RestAssured
- Spring Boot test tooling
- Playwright for browser automation in test scope
- H2 for test-time database support

## Frontend

The frontend uses Angular's test tooling with Playwright-backed browser execution in CI.

Common commands:

```bash
cd website
npm ci
npx playwright install --with-deps chromium
npm run test -- --watch=false --coverage --browsers=chromium
```

## CI Behavior

The `CI` GitHub Actions workflow:

1. runs only on pushes to `main`
2. executes backend unit tests
3. executes backend integration tests
4. executes frontend tests
5. builds backend and frontend artifacts after tests succeed

This means production deployment is gated by successful automated validation on `main`.