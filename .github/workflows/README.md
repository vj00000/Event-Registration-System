# GitHub Actions Workflows

## CI/CD Pipeline (`ci.yml`)

Automated testing and quality checks for all microservices.

### Triggers
- **Pull Requests** to `main` or `develop`
- **Pushes** to `main` or `convert-to-microservices`

### Jobs

#### 1. Build and Test (Matrix Strategy)
- Runs in parallel for all 3 services
- Compiles, tests, and packages each service
- Uploads JAR artifacts

#### 2. Integration Tests
- Starts services sequentially: user-service first, then event-service after 30s, then registration-service after another 20s
- Runs `test_all_services.sh`
- Validates end-to-end functionality

#### 3. Code Quality
- Checks compilation warnings
- Runs Checkstyle (if configured)

### Status Badge

Add to main README:
```markdown
![CI Status](https://github.com/vj00000/Event-Registration-System/actions/workflows/ci.yml/badge.svg)
```

## Branch Protection Setup

1. Go to **Settings** → **Branches** → **Add rule**
2. Branch name pattern: `main`
3. Enable:
   - ✅ Require status checks to pass before merging
   - ✅ Require branches to be up to date before merging
   - Select all matrix job status checks individually (e.g., `build-and-test (user-service)`, `build-and-test (event-service)`, etc.), as well as `integration-test`
