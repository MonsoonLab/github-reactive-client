# API reference

All methods by topic. Parameters are explained in the Javadoc, which your IDE shows too. A `Mono` is one result, a `Flux`
is a list that loads its pages on demand. `null` is allowed where the Javadoc says so.

| Access | Topic |
|---|---|
| [`client.repositories()`](#repositories) | Repositories, forks, topics and stars |
| [`client.branches()`](#branches) | Branches of a repository |
| [`client.issues()`](#issues) | Issues with their comments, labels, assignees and milestones |
| [`client.pullRequests()`](#pullrequests) | Pull requests with their files, commits and reviews |
| [`client.commits()`](#commits) | Commits, comparisons and commit statuses |
| [`client.contents()`](#contents) | Files and directories of a repository |
| [`client.releases()`](#releases) | Releases and their assets |
| [`client.actions()`](#actions) | GitHub Actions workflows, runs, jobs and artifacts |
| [`client.users()`](#users) | Users and followers |
| [`client.organizations()`](#organizations) | Organizations and their members |
| [`client.gists()`](#gists) | Gists |
| [`client.search()`](#search) | Search across GitHub |
| `client.rateLimit()` | Current rate limits |
| `client.http()` | Any other endpoint |
| `client.clearCache()` | Empties the cache |

## repositories

| Method | Returns | Description |
|---|---|---|
| `get(owner, repo)` | `Mono<Repository>` | Gets a repository. |
| `getById(id)` | `Mono<Repository>` | Gets a repository by its id, which stays the same when it is renamed. |
| `listByUser(username)` | `Flux<Repository>` | Lists the public repositories of a user. |
| `listByOrganization(org)` | `Flux<Repository>` | Lists the repositories of an organization. |
| `listForAuthenticatedUser()` | `Flux<Repository>` | Lists the repositories the current user can access, including private ones. |
| `listForAuthenticatedUser(type, sort, direction)` | `Flux<Repository>` | Lists the repositories the current user can access, including private ones. |
| `listAll(since)` | `Flux<Repository>` | Lists all public repositories on GitHub in the order they were created. |
| `create(name)` | `Mono<Repository>` | Creates a public repository for the current user. |
| `create(name, options)` | `Mono<Repository>` | Creates a repository for the current user. |
| `createForOrganization(org, name, options)` | `Mono<Repository>` | Creates a repository in an organization. |
| `update(owner, repo, updates)` | `Mono<Repository>` | Changes the settings of a repository. |
| `delete(owner, repo)` | `Mono<Void>` | Deletes a repository. |
| `listForks(owner, repo)` | `Flux<Repository>` | Lists the forks of a repository. |
| `fork(owner, repo)` | `Mono<Repository>` | Forks a repository to the account of the current user. |
| `listLanguages(owner, repo)` | `Flux<String>` | Lists the programming languages used in a repository, most used first. |
| `getLanguages(owner, repo)` | `Mono<Map<String, Long>>` | Gets the programming languages used in a repository with their number of bytes. |
| `listTags(owner, repo)` | `Flux<String>` | Lists the tags of a repository. |
| `listBranches(owner, repo)` | `Flux<String>` | Lists the names of the branches. |
| `listContributors(owner, repo)` | `Flux<User>` | Lists the contributors of a repository, most active first. |
| `listTopics(owner, repo)` | `Flux<String>` | Lists the topics of a repository. |
| `replaceTopics(owner, repo, topics)` | `Mono<Void>` | Replaces all topics of a repository. |
| `star(owner, repo)` | `Mono<Void>` | Stars a repository as the current user. |
| `unstar(owner, repo)` | `Mono<Void>` | Removes the star of the current user. |
| `isStarred(owner, repo)` | `Mono<Boolean>` | Tells whether the current user has starred a repository. |

## branches

| Method | Returns | Description |
|---|---|---|
| `list(owner, repo)` | `Flux<Branch>` | Lists the branches. |
| `get(owner, repo, name)` | `Mono<Branch>` | Gets a branch with its latest commit. |
| `create(owner, repo, name, sha)` | `Mono<GitRef>` | Creates a branch. |
| `createFrom(owner, repo, name, source)` | `Mono<GitRef>` | Creates a branch from the latest commit of another branch. |
| `delete(owner, repo, name)` | `Mono<Void>` | Deletes a branch. |
| `rename(owner, repo, name, newName)` | `Mono<Branch>` | Renames a branch. |
| `merge(owner, repo, base, head, message)` | `Mono<Commit>` | Merges a branch or commit into a branch without a pull request. |

## issues

| Method | Returns | Description |
|---|---|---|
| `get(owner, repo, number)` | `Mono<Issue>` | Gets an issue. |
| `list(owner, repo)` | `Flux<Issue>` | Lists the open issues and pull requests, newest first. |
| `list(owner, repo, filters)` | `Flux<Issue>` | Lists the issues and pull requests that match filters. |
| `listForRepository(owner, repo, state, labels, sort, direction)` | `Flux<Issue>` | Lists the issues and pull requests that match filters. |
| `listForAuthenticatedUser(filter, state, labels, sort, direction)` | `Flux<Issue>` | Lists issues across all repositories for the current user. |
| `create(owner, repo, title, body)` | `Mono<Issue>` | Creates an issue. |
| `create(owner, repo, issueData)` | `Mono<Issue>` | Creates an issue with any of the fields GitHub supports. |
| `update(owner, repo, number, updates)` | `Mono<Issue>` | Changes an issue. |
| `close(owner, repo, number)` | `Mono<Issue>` | Closes an issue as completed. |
| `reopen(owner, repo, number)` | `Mono<Issue>` | Reopens a closed issue. |
| `lock(owner, repo, number, lockReason)` | `Mono<Void>` | Locks the conversation, so that only collaborators can comment. |
| `unlock(owner, repo, number)` | `Mono<Void>` | Unlocks the conversation. |
| `listComments(owner, repo, number)` | `Flux<Comment>` | Lists the comments of an issue, oldest first. |
| `addComment(owner, repo, number, body)` | `Mono<Comment>` | Adds a comment to an issue. |
| `updateComment(owner, repo, commentId, body)` | `Mono<Comment>` | Replaces the text of a comment. |
| `deleteComment(owner, repo, commentId)` | `Mono<Void>` | Deletes a comment. |
| `addLabels(owner, repo, number, labels)` | `Mono<Void>` | Adds labels to an issue and keeps the ones it has. |
| `removeLabel(owner, repo, number, label)` | `Mono<Void>` | Removes a label from an issue. |
| `addAssignees(owner, repo, number, usernames)` | `Mono<Issue>` | Assigns users to an issue and keeps the current assignees. |
| `removeAssignees(owner, repo, number, usernames)` | `Mono<Issue>` | Removes assignees from an issue. |
| `listLabels(owner, repo)` | `Flux<Issue.Label>` | Lists the labels that a repository offers. |
| `createLabel(owner, repo, name, color, description)` | `Mono<Issue.Label>` | Creates a label in a repository. |
| `deleteLabel(owner, repo, name)` | `Mono<Void>` | Deletes a label from a repository and from all its issues. |
| `listMilestones(owner, repo, state)` | `Flux<Issue.Milestone>` | Lists the milestones of a repository. |
| `createMilestone(owner, repo, title, description)` | `Mono<Issue.Milestone>` | Creates a milestone. |

## pullRequests

| Method | Returns | Description |
|---|---|---|
| `get(owner, repo, number)` | `Mono<PullRequest>` | Gets a pull request. |
| `list(owner, repo)` | `Flux<PullRequest>` | Lists the open pull requests, newest first. |
| `list(owner, repo, state, head, base, sort, direction)` | `Flux<PullRequest>` | Lists the pull requests that match filters. |
| `create(owner, repo, title, head, base, body)` | `Mono<PullRequest>` | Opens a pull request. |
| `create(owner, repo, prData)` | `Mono<PullRequest>` | Opens a pull request with any of the fields GitHub supports. |
| `update(owner, repo, number, updates)` | `Mono<PullRequest>` | Changes a pull request. |
| `merge(owner, repo, number, commitMessage)` | `Mono<PullRequest>` | Merges a pull request with a merge commit and fetches its new state. |
| `merge(owner, repo, number, commitMessage, method)` | `Mono<MergeResult>` | Merges a pull request with a given merge method. |
| `isMerged(owner, repo, number)` | `Mono<Boolean>` | Tells whether a pull request is merged. |
| `close(owner, repo, number)` | `Mono<Void>` | Closes a pull request without merging it. |
| `listFiles(owner, repo, number)` | `Flux<FileChange>` | Lists the files changed by a pull request. |
| `listCommits(owner, repo, number)` | `Flux<Commit>` | Lists the commits of a pull request. |
| `listReviews(owner, repo, number)` | `Flux<Review>` | Lists the reviews of a pull request, oldest first. |
| `createReview(owner, repo, number, event, body)` | `Mono<Review>` | Submits a review. |
| `listReviewComments(owner, repo, number)` | `Flux<Comment>` | Lists the comments on lines of the diff. |
| `requestReviewers(owner, repo, number, usernames)` | `Mono<PullRequest>` | Asks users to review a pull request. |

## commits

| Method | Returns | Description |
|---|---|---|
| `get(owner, repo, sha)` | `Mono<Commit>` | Gets a commit with its changed files. |
| `list(owner, repo)` | `Flux<Commit>` | Lists the commits of the default branch, newest first. |
| `list(owner, repo, sha, path, author, since, until)` | `Flux<Commit>` | Lists the commits that match filters, newest first. |
| `compare(owner, repo, base, head)` | `Mono<Comparison>` | Compares two branches, tags or commits. |
| `getCombinedStatus(owner, repo, ref)` | `Mono<CombinedStatus>` | Gets the combined status of a commit. |
| `createStatus(owner, repo, sha, state, context, description, targetUrl)` | `Mono<CommitStatus>` | Reports a status for a commit, for example from a build server. |

## contents

| Method | Returns | Description |
|---|---|---|
| `getContents(owner, repo, path, ref)` | `Mono<Content>` | Gets a file with its metadata. |
| `getText(owner, repo, path, ref)` | `Mono<String>` | Gets the text of a file, which must be encoded as UTF-8. |
| `download(owner, repo, path, ref)` | `Mono<byte[]>` | Downloads a file of up to 100 MB. |
| `getDirectoryContents(owner, repo, path, ref)` | `Flux<Content>` | Lists the entries of a directory. |
| `getReadme(owner, repo, ref)` | `Mono<Content>` | Gets the README of a repository, wherever it is stored. |
| `createFile(owner, repo, path, message, content, branch)` | `Mono<FileCommit>` | Creates a text file. |
| `updateFile(owner, repo, path, message, content, sha, branch)` | `Mono<FileCommit>` | Replaces the content of a text file. |
| `putFile(owner, repo, path, message, content, sha, branch)` | `Mono<FileCommit>` | Creates or replaces a file of any kind. |
| `saveFile(owner, repo, path, message, content, branch)` | `Mono<FileCommit>` | Creates a text file, or replaces it if it exists. |
| `deleteFile(owner, repo, path, message, sha, branch)` | `Mono<FileCommit>` | Deletes a file. |

## releases

| Method | Returns | Description |
|---|---|---|
| `list(owner, repo)` | `Flux<Release>` | Lists the releases, newest first. |
| `get(owner, repo, releaseId)` | `Mono<Release>` | Gets a release. |
| `getLatest(owner, repo)` | `Mono<Release>` | Gets the latest release, ignoring drafts and prereleases. |
| `getByTag(owner, repo, tag)` | `Mono<Release>` | Gets the release of a tag. |
| `create(owner, repo, tag, name, body)` | `Mono<Release>` | Publishes a release. |
| `create(owner, repo, releaseData)` | `Mono<Release>` | Creates a release with any of the fields GitHub supports. |
| `update(owner, repo, releaseId, updates)` | `Mono<Release>` | Changes a release. |
| `delete(owner, repo, releaseId)` | `Mono<Void>` | Deletes a release. |
| `downloadAsset(owner, repo, assetId)` | `Mono<byte[]>` | Downloads an attached file into memory. |

## actions

| Method | Returns | Description |
|---|---|---|
| `listWorkflows(owner, repo)` | `Flux<Workflow>` | Lists the workflows of a repository. |
| `getWorkflow(owner, repo, workflow)` | `Mono<Workflow>` | Gets a workflow. |
| `dispatchWorkflow(owner, repo, workflow, ref, inputs)` | `Mono<Void>` | Starts a workflow that has a `workflow_dispatch` trigger. |
| `listRuns(owner, repo)` | `Flux<WorkflowRun>` | Lists the runs of all workflows, newest first. |
| `listRuns(owner, repo, workflow, branch, status)` | `Flux<WorkflowRun>` | Lists the runs of one workflow that match filters, newest first. |
| `getRun(owner, repo, runId)` | `Mono<WorkflowRun>` | Gets a workflow run. |
| `listJobs(owner, repo, runId)` | `Flux<WorkflowJob>` | Lists the jobs of the latest attempt of a run. |
| `cancelRun(owner, repo, runId)` | `Mono<Void>` | Cancels a run. |
| `rerun(owner, repo, runId)` | `Mono<Void>` | Runs all jobs of a run again. |
| `rerunFailedJobs(owner, repo, runId)` | `Mono<Void>` | Runs the failed jobs of a run again. |
| `downloadLogs(owner, repo, runId)` | `Mono<byte[]>` | Downloads the logs of a run into memory. |
| `listArtifacts(owner, repo, runId)` | `Flux<Artifact>` | Lists the artifacts of a run. |
| `downloadArtifact(owner, repo, artifactId)` | `Mono<byte[]>` | Downloads an artifact into memory. |

## users

| Method | Returns | Description |
|---|---|---|
| `get(username)` | `Mono<User>` | Gets the public profile of a user. |
| `getAuthenticated()` | `Mono<User>` | Gets the user that the token belongs to. |
| `update(updates)` | `Mono<User>` | Changes the profile of the current user. |
| `listFollowers(username)` | `Flux<User>` | Lists the followers of a user. |
| `listFollowing(username)` | `Flux<User>` | Lists the users that a user follows. |
| `checkFollowing(username, targetUser)` | `Mono<Boolean>` | Tells whether a user follows another user. |
| `follow(username)` | `Mono<Void>` | Follows a user. |
| `unfollow(username)` | `Mono<Void>` | Stops following a user. |
| `listAll(since)` | `Flux<User>` | Lists all users on GitHub in the order they signed up. |

## organizations

| Method | Returns | Description |
|---|---|---|
| `get(org)` | `Mono<User>` | Gets an organization. |
| `update(org, updates)` | `Mono<User>` | Changes the profile and settings of an organization. |
| `listMembers(org)` | `Flux<User>` | Lists the members. |
| `checkMembership(org, username)` | `Mono<Boolean>` | Tells whether a user is a member, as far as the current user can see. |
| `listForAuthenticatedUser()` | `Flux<User>` | Lists the organizations of the current user. |
| `listForUser(username)` | `Flux<User>` | Lists the public organizations of a user. |

## gists

| Method | Returns | Description |
|---|---|---|
| `get(gistId)` | `Mono<Gist>` | Gets a gist with the content of its files. |
| `listPublic()` | `Flux<Gist>` | Lists the most recent public gists of all users. |
| `listForUser(username)` | `Flux<Gist>` | Lists the public gists of a user. |
| `listForAuthenticatedUser()` | `Flux<Gist>` | Lists the gists of the current user. |
| `listStarred()` | `Flux<Gist>` | Lists the gists that the current user has starred. |
| `create(description, isPublic, files)` | `Mono<Gist>` | Creates a gist. |
| `create(gistData)` | `Mono<Gist>` | Creates a gist from the fields of the GitHub REST API. |
| `update(gistId, updates)` | `Mono<Gist>` | Changes a gist. |
| `delete(gistId)` | `Mono<Void>` | Deletes a gist. |
| `star(gistId)` | `Mono<Void>` | Stars a gist. |
| `unstar(gistId)` | `Mono<Void>` | Removes the star from a gist. |
| `checkStarred(gistId)` | `Mono<Boolean>` | Tells whether the current user has starred a gist. |

## search

| Method | Returns | Description |
|---|---|---|
| `repositories(query, sort, order)` | `Mono<SearchResult<Repository>>` | Searches repositories and returns the first page with the total number of matches. |
| `allRepositories(query, sort, order)` | `Flux<Repository>` | Searches repositories and streams the matches of all pages. |
| `code(query, sort, order)` | `Mono<SearchResult<CodeSearchItem>>` | Searches code, which requires a token, and returns the first page with the total number of matches. |
| `allCode(query, sort, order)` | `Flux<CodeSearchItem>` | Searches code, which requires a token, and streams the matches of all pages. |
| `issues(query, sort, order)` | `Mono<SearchResult<Issue>>` | Searches issues and pull requests and returns the first page with the total number of matches. |
| `allIssues(query, sort, order)` | `Flux<Issue>` | Searches issues and pull requests and streams the matches of all pages. |
| `users(query, sort, order)` | `Mono<SearchResult<User>>` | Searches users and organizations and returns the first page with the total number of matches. |
| `allUsers(query, sort, order)` | `Flux<User>` | Searches users and organizations and streams the matches of all pages. |
| `commits(query, sort, order)` | `Mono<SearchResult<Commit>>` | Searches commits on default branches and returns the first page with the total number of matches. |
| `allCommits(query, sort, order)` | `Flux<Commit>` | Searches commits on default branches and streams the matches of all pages. |

## http

For endpoints without a dedicated method. Build the path with `ApiPath`.

| Method | Returns | Description |
|---|---|---|
| `get(path, type)` | `Mono<T>` | Sends a GET request. `type` is a class or a Jackson `TypeReference` |
| `getAll(path, itemType)` | `Flux<T>` | Streams all pages of a list |
| `getAll(path, itemsField, itemType)` | `Flux<T>` | Streams all pages of a list that is wrapped in an object |
| `post(path, body, type)` | `Mono<T>` | Sends a POST request. The body is converted to JSON and may be null |
| `put(path, body, type)` | `Mono<T>` | Sends a PUT request |
| `patch(path, body, type)` | `Mono<T>` | Sends a PATCH request |
| `delete(path)` | `Mono<Void>` | Sends a DELETE request |
| `delete(path, body, type)` | `Mono<T>` | Sends a DELETE request with a body |
| `exists(path)` | `Mono<Boolean>` | True for a success status, false for 404 |
| `getBytes(path)` | `Mono<byte[]>` | Downloads a response without converting it |

## Not covered yet

These work through `client.http()`: checks, deployments, webhooks, teams, notifications, secrets, packages and projects.

Uploading release assets is not possible yet, because GitHub uses another host for it.
