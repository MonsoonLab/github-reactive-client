package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;
import com.github.reactive.client.starter.GitHubClientStarter;

/**
 * Starts one of the examples by name, for example:
 *
 * <pre>mvn -pl examples exec:java -Dexec.args="quickstart MonsoonLab/github-reactive-client"</pre>
 */
public final class ExampleUsage {
    private static final String USAGE = String.join(System.lineSeparator(),
            "Usage: EXAMPLE OWNER/REPO",
            "",
            "Examples that only read, and work without a token for public repositories:",
            "  quickstart    repository details, commits and README",
            "  search        first page and streamed search results",
            "  composition   parallel and chained requests",
            "  errors        error handling and fallbacks",
            "  caching       cached responses",
            "  custom        endpoints without a dedicated method",
            "",
            "Examples that change the repository, and need GITHUB_TOKEN with write access:",
            "  issue         create, label, comment on and close an issue",
            "  pullrequest   create a branch, a file and a pull request, then clean up");

    private ExampleUsage() {
    }

    /**
     * Runs an example against GitHub, configured by the GITHUB_* environment variables.
     *
     * @param args name of the example and the repository
     */
    public static void main(String[] args) {
        run(GitHubClientStarter.fromEnvironment(), args);
    }

    static void run(GitHubClient client, String... args) {
        if (args.length != 2 || !args[1].matches("[^/]+/[^/]+")) {
            System.out.println(USAGE);
            return;
        }
        String owner = args[1].split("/")[0];
        String repo = args[1].split("/")[1];
        switch (args[0]) {
            case "quickstart":
                QuickStart.run(client, owner, repo);
                break;
            case "search":
                SearchExample.run(client, owner);
                break;
            case "composition":
                CompositionExample.run(client, owner, repo);
                break;
            case "errors":
                ErrorHandlingExample.run(client, owner, repo);
                break;
            case "caching":
                CachingExample.run(client, owner, repo);
                break;
            case "custom":
                CustomEndpointExample.run(client, owner, repo);
                break;
            case "issue":
                IssueExample.run(client, owner, repo);
                break;
            case "pullrequest":
                PullRequestExample.run(client, owner, repo);
                break;
            default:
                System.out.println(USAGE);
        }
    }
}
