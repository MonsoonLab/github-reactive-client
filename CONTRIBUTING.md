# Contributing to GitHub Reactive Client

Thank you for your interest in contributing to GitHub Reactive Client! This document provides guidelines and instructions for contributing to the project.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Setup](#development-setup)
- [Project Structure](#project-structure)
- [Coding Standards](#coding-standards)
- [Testing](#testing)
- [Submitting Changes](#submitting-changes)
- [Pull Request Process](#pull-request-process)
- [Documentation](#documentation)
- [Questions or Issues?](#questions-or-issues)

## Code of Conduct

This project adheres to a code of conduct that all contributors are expected to follow. Please be respectful and constructive in all interactions.

## Getting Started

1. **Fork the repository** on GitHub
2. **Clone your fork** locally:
   ```bash
   git clone https://github.com/YOUR_USERNAME/github-reactive-client.git
   cd github-reactive-client
   ```
3. **Add the upstream repository**:
   ```bash
   git remote add upstream https://github.com/MonsoonLab/github-reactive-client.git
   ```

## Development Setup

### Prerequisites

- **Java 11 or higher** (JDK 11+)
- **Maven**: not needed, `./mvnw` downloads it (`mvnw.cmd` on Windows)
- **Git**

### Building the Project

```bash
# Build the entire project
./mvnw clean install

# Build without running tests (faster for development)
./mvnw clean install -DskipTests

# Build a specific module and the modules it needs
./mvnw clean install -pl github-reactive-starter -am
```

### Running Tests

```bash
# Run all tests
./mvnw test

# Run tests for a specific module
./mvnw test -pl github-reactive-core

# Run tests and check coverage. Reports: */target/site/jacoco/index.html
./mvnw verify
```

### IDE Setup

The project uses standard Maven structure and should work with any Java IDE:

- **IntelliJ IDEA**: Open the root `pom.xml` as a project
- **Eclipse**: Import as Maven project
- **VS Code**: Use Java Extension Pack

## Project Structure

```
github-reactive-client/
├── github-reactive-core/          # Core library module
│   ├── src/main/java/            # Source code
│   └── src/test/java/            # Test code
├── github-reactive-starter/       # Starter module
│   ├── src/main/java/            # Source code
│   └── src/test/java/            # Test code
├── examples/                      # Example usage code
├── docs/                          # Guides and API reference
├── pom.xml                       # Parent POM
└── README.md                     # Project documentation
```

### Module Responsibilities

- **github-reactive-core**: Core library with HTTP client, API clients, models, and caching
- **github-reactive-starter**: Convenience starter classes for easy client initialization

## Coding Standards

### Java Code Style

- Follow **Java naming conventions**:
  - Classes: `PascalCase`
  - Methods/Variables: `camelCase`
  - Constants: `UPPER_SNAKE_CASE`
  - Packages: `lowercase`

- Use **4 spaces** for indentation (no tabs)

- Maximum line length: **120 characters**

- Always use **braces** for if/for/while statements, even for single-line blocks

- Use **meaningful variable and method names**

- Add **JavaDoc** comments for public classes and methods:
  ```java
  /**
   * Gets a repository by owner and name.
   * 
   * @param owner Repository owner
   * @param repo Repository name
   * @return Mono emitting the repository
   */
  public Mono<Repository> get(String owner, String repo) {
      // implementation
  }
  ```

### Reactive Programming Guidelines

- Always return `Mono<T>` for single values or `Flux<T>` for collections
- Use **parameterized logging** to avoid string concatenation overhead:
  ```java
  logger.debug("Getting repository: {}/{}", owner, repo);  // Good
  logger.debug("Getting repository: " + owner + "/" + repo);  // Bad
  ```
- Send nothing before subscription, and never call `block()` or `subscribe()` on a request in library code
- Let errors reach the caller. Do not turn them into default values, except 404 in yes/no checks
- Use `doOnNext`, `doOnError`, `doOnSuccess` for side effects (like logging)

### Logging Guidelines

- Use appropriate log levels:
  - **DEBUG**: Detailed information for debugging
  - **INFO**: General informational messages
  - **WARN**: Warning messages for potential issues
  - **ERROR**: Not used, because callers get failures as exceptions

- Always use **parameterized logging**:
  ```java
  logger.debug("Cache hit: key={}, type={}", key, type.getSimpleName());
  ```

- Never log tokens or request bodies

### Code Organization

- Keep classes focused on a single responsibility
- Use package-private visibility for internal classes
- Group related functionality together
- Avoid deep nesting (max 3-4 levels)

## Testing

### Test Requirements

- **100% line and branch coverage** is required. `./mvnw verify` fails below it, and on compiler warnings
- All new code must include tests
- Tests should be **fast** and **isolated**
- Test against the **WireMock** server in `ApiTestBase` instead of mocks, so that URLs, JSON and headers are covered
- Use **StepVerifier** from Reactor Test for testing reactive streams

### Writing Tests

Extend `ApiTestBase`. Its helpers check the request and return the parsed response:

```java
@Test
void creates() {
    var result = send(client.issues().create("o", "r", "t", null),
            "POST /repos/o/r/issues", "{\"title\":\"t\"}",
            "{\"number\":7}");
    assertEquals(7, result.getNumber());
}
```

### Test Naming

- Test methods should say what is expected: `stopsPagingWhenEnoughItemsAreTaken()`
- Use `@BeforeEach` for setup
- Use `@AfterEach` for cleanup if needed

### Running Tests

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -pl github-reactive-core -Dtest=RepositoryApiTest

# Run tests matching a pattern
./mvnw test -pl github-reactive-core -Dtest="*ApiTest"
```

## Submitting Changes

### Before You Start

1. **Check existing issues** to see if your change is already being worked on
2. **Open an issue** first for significant changes to discuss the approach
3. **Keep changes focused** - one feature or bug fix per pull request

### Making Changes

1. **Create a feature branch** from `main`:
   ```bash
   git checkout -b feature/your-feature-name
   # or
   git checkout -b fix/bug-description
   ```

2. **Make your changes** following the coding standards

3. **Write tests** for your changes

4. **Update documentation** if needed (README, JavaDoc, etc.)

5. **Run tests** to ensure everything passes:
   ```bash
   ./mvnw clean test
   ```

6. **Commit your changes** with clear commit messages (see below)

### Commit Messages

Follow these guidelines for commit messages:

- Use the present tense ("Add feature" not "Added feature")
- Use the imperative mood ("Move cursor to..." not "Moves cursor to...")
- Limit the first line to 72 characters
- Reference issues and pull requests liberally
- Add more detailed explanation if needed

**Format:**
```
<type>(<scope>): <subject>

<body>

<footer>
```

**Types:**
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, etc.)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

**Examples:**
```
feat(api): Add support for GitHub Actions API

Add new ActionsApi class with methods to list workflows,
trigger workflow runs, and get workflow run status.

Closes #123
```

```
fix(cache): Fix cache expiration not removing expired entries

Expired cache entries were not being removed on get() calls.
Now properly removes expired entries before returning.

Fixes #456
```

## Pull Request Process

1. **Update your branch** with the latest changes from upstream:
   ```bash
   git fetch upstream
   git rebase upstream/main
   ```

2. **Push your branch** to your fork:
   ```bash
   git push origin feature/your-feature-name
   ```

3. **Create a Pull Request** on GitHub:
   - Provide a clear title and description
   - Reference any related issues
   - Include screenshots or examples if applicable
   - Ensure all CI checks pass

4. **Respond to feedback**:
   - Address review comments promptly
   - Make requested changes
   - Update the PR description if needed

### Pull Request Checklist

Before submitting, ensure:

- [ ] Code follows the project's coding standards
- [ ] All tests pass (`./mvnw verify`)
- [ ] New tests are added for new functionality
- [ ] Documentation is updated (README, JavaDoc)
- [ ] Code is properly formatted
- [ ] No compiler warnings
- [ ] Commit messages follow the guidelines
- [ ] Branch is up to date with main

## Documentation

### Code Documentation

- Add **JavaDoc** for all public classes and methods
- Include `@param`, `@return`, and `@throws` tags where applicable
- Document complex algorithms or business logic

### README Updates

- Update README.md if you add new features
- Add examples for new functionality
- Update the "Requirements" section if dependencies change

### API Documentation

- Keep API documentation in sync with code changes
- Add usage examples for new APIs
- Document any breaking changes

## Adding New Features

### New API Endpoints

1. Look up the endpoint in the [GitHub REST API documentation](https://docs.github.com/en/rest).
2. Add a model class in `models/` if needed. `ModelsTest` finds and tests it automatically.
3. Add the method to the API class. Build the path with `repoPath(...)` or `ApiPath.of(...)`, which encode the values.
   Use these helpers from `ApiSupport`:
   - `cached(path, type)` to get a single resource
   - `list(path, type)` for lists with pages
   - `repoWrite(owner, repo, ...)` for changes, so that the cache forgets the old state
   - `body("name", value, ...)` for request bodies, which leaves out null values
4. Add a test, and a row in `docs/api-reference.md` and `CHANGELOG.md`.

### New Modules

1. Create the module directory
2. Add `pom.xml` for the module
3. Update parent `pom.xml` to include the module
4. Follow the existing module structure
5. Add tests and documentation

## Questions or Issues?

- **Open an issue** on GitHub for bugs or feature requests
- **Ask questions** in issue discussions
- **Check existing issues** before creating new ones

## License

By contributing, you agree that your contributions will be licensed under the same license as the project (MIT License).

---

Thank you for contributing to GitHub Reactive Client! 🎉

