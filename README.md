# GitHub Reactive Client

A non-blocking Java client for the [GitHub REST API](https://docs.github.com/en/rest), built on
[Project Reactor](https://projectreactor.io) and the HTTP client of the JDK. It needs Java 11 or later and no
framework such as Spring.

- **Typed**: repositories, branches, files, issues, pull requests, reviews, releases, GitHub Actions, users,
  organizations, gists and search. [All methods](docs/api-reference.md)
- **Complete lists**: every list loads its pages on demand, so `take(10)` never downloads more than it needs.
- **Robust**: retries temporary failures, waits for short rate limits, and never repeats a request that could create
  something twice.
- **Open**: any other endpoint works through the same client, with your own types.

## Get started

### 1. Install

The library is not on Maven Central yet, so build it once. The Maven wrapper downloads Maven for you.

```bash
git clone https://github.com/MonsoonLab/github-reactive-client.git
cd github-reactive-client
./mvnw install -DskipTests      # Windows: mvnw.cmd install -DskipTests
```

Then add it to your project:

```xml
<dependency>
    <groupId>com.github.reactive</groupId>
    <artifactId>github-reactive-core</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 2. Try it

This runs without a token:

```bash
./mvnw -q -pl examples exec:java -Dexec.args="quickstart MonsoonLab/github-reactive-client"
```

### 3. Use it

```java
import com.github.reactive.client.api.GitHubClient;

public class Hello {
    public static void main(String[] args) {
        GitHubClient client = GitHubClient.builder()
                .token(System.getenv("GITHUB_TOKEN"))
                .build();

        client.repositories().get("MonsoonLab", "github-reactive-client")
                .doOnNext(repo -> System.out.println(repo.getFullName() + ": " + repo.getStargazersCount() + " stars"))
                .block();
    }
}
```

Create one client and share it. It is thread-safe and reuses connections.

### Tokens

Without a token you can read public data, with a limit of 60 requests per hour. For anything else, create a
[fine-grained personal access token](https://github.com/settings/personal-access-tokens) with the permissions you need
and pass it in an environment variable. Never put a token in your source code.

## Two things to know about Reactor

1. **Nothing happens until you subscribe.** `client.issues().close("me", "app", 1);` on its own does nothing. End the
   chain with `subscribe()`, or with `block()` in a command line program or a test, or return it to a framework that
   subscribes for you.
2. **`Mono` is one result and `Flux` is many.** A `Mono<Void>` only signals that the call is done.

## Examples

### Repositories and files

```java
client.repositories().listByUser("MonsoonLab")
        .filter(repo -> !repo.getIsFork())
        .subscribe(repo -> System.out.println(repo.getName()));

client.repositories().create("my-app", Map.of("private", true, "auto_init", true)).block();

String readme = client.contents().getText("MonsoonLab", "github-reactive-client", "README.md", null).block();

// Creates the file, or replaces it if it exists. The last argument is the branch, and null means the default one.
client.contents().saveFile("me", "my-app", "docs/hello.md", "Add a greeting", "# Hello", null).block();
```

### Issues

```java
client.issues().create("me", "my-app", "Login fails", "Steps to reproduce: ...")
        .flatMap(issue -> client.issues()
                .addLabels("me", "my-app", issue.getNumber(), List.of("bug"))
                .thenReturn(issue))
        .subscribe(issue -> System.out.println(issue.getHtmlUrl()));

// GitHub lists pull requests as issues too.
client.issues().list("me", "my-app")
        .filter(issue -> !issue.isPullRequest())
        .take(20)
        .subscribe(issue -> System.out.println("#" + issue.getNumber() + " " + issue.getTitle()));
```

### Pull requests

```java
client.branches().createFrom("me", "my-app", "feature/login", "main").block();

PullRequest pull = client.pullRequests()
        .create("me", "my-app", "Fix the login", "feature/login", "main", "Closes #1")
        .block();

client.pullRequests().createReview("me", "my-app", pull.getNumber(), "APPROVE", null).block();
client.pullRequests().merge("me", "my-app", pull.getNumber(), null, "squash").block();
```

### GitHub Actions and releases

```java
client.actions().dispatchWorkflow("me", "my-app", "deploy.yml", "main", Map.of("environment", "test")).block();

client.actions().listRuns("me", "my-app", "ci.yml", "main", "failure")
        .take(5)
        .subscribe(run -> System.out.println(run.getDisplayTitle() + " " + run.getHtmlUrl()));

client.releases().create("me", "my-app", "v1.0.0", "First release", "Everything is new.").block();
```

### Search

```java
// The first page, with the total number of matches
client.search().repositories("language:java stars:>1000", "stars", "desc")
        .subscribe(result -> System.out.println(result.getTotalCount() + " matches"));

// All matches as a stream
client.search().allIssues("repo:me/my-app is:open label:bug", "created", "desc")
        .subscribe(issue -> System.out.println(issue.getTitle()));
```

### Several requests at once

```java
Mono.zip(
                client.users().get("MonsoonLab"),
                client.repositories().get("MonsoonLab", "github-reactive-client"))
        .subscribe(both -> System.out.println(both.getT1().getName() + " owns " + both.getT2().getName()));
```

### Any other endpoint

`client.http()` calls endpoints that have no method yet. `ApiPath` encodes the values for you.

```java
String path = ApiPath.of("repos", "me", "my-app", "deployments").query("environment", "test").toString();

client.http().getAll(path, JsonNode.class)
        .subscribe(deployment -> System.out.println(deployment.path("ref").asText()));
```

More complete programs are in [examples](examples/src/main/java/com/github/reactive/client/examples). Start them with
`./mvnw -q -pl examples exec:java`, which prints the list.

## Errors

Failed calls end with an exception from `ReactiveHttpClient`. All of them except `ResponseParseException` extend
`HttpException`, which has `getStatusCode()`, `getGitHubMessage()` and `getErrors()`.

| Exception | Status | Usual reason |
|---|---|---|
| `UnauthorizedException` | 401 | The token is missing, wrong or expired |
| `ForbiddenException` | 403 | The token lacks a permission |
| `NotFoundException` | 404 | It does not exist, or the token may not see it |
| `ConflictException` | 409 | Someone changed it first, for example a file with an old SHA |
| `ValidationException` | 422 | A field is wrong. `getErrors()` says which |
| `RateLimitException` | 403, 429 | Too many requests. `getRetryAfter()` says how long to wait |
| `HttpException` | other | For example 500 when GitHub has a problem |
| `ResponseParseException` | 2xx | The response does not fit the requested type |

```java
client.releases().getLatest("me", "my-app")
        .map(Release::getTagName)
        .onErrorReturn(ReactiveHttpClient.NotFoundException.class, "no release yet")
        .subscribe(System.out::println);
```

[Reliability and configuration](docs/configuration.md) explains what is retried and when.

## Configuration

Every setting is optional.

```java
GitHubClient client = GitHubClient.builder()
        .token(System.getenv("GITHUB_TOKEN"))
        .userAgent("my-app")
        .timeout(Duration.ofSeconds(10))
        .enableCache(true)
        .build();
```

`GitHubClient.builder().fromEnvironment()` reads `GITHUB_TOKEN`, `GITHUB_BASE_URL` and others. See
[all settings](docs/configuration.md), including GitHub Enterprise Server, caching and logging.

The optional module `github-reactive-starter` adds shortcuts such as `GitHubClientStarter.fromEnvironment()` and
`GitHubClientStarter.createPublic()`.

## Documentation

- [API reference](docs/api-reference.md): every method with its endpoint group
- [Configuration](docs/configuration.md): settings, retries, rate limits, caching, logging
- [Troubleshooting](docs/troubleshooting.md): common problems and their solutions
- [Changelog](CHANGELOG.md)
- Javadoc: run `./mvnw package javadoc:aggregate -DskipTests` and open `target/reports/apidocs/index.html`

## Contributing

Contributions are welcome. [CONTRIBUTING.md](CONTRIBUTING.md) explains how to build, test and add an endpoint.

## License

[MIT](LICENSE)
