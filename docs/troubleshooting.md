# Troubleshooting

**Nothing happens.** The chain has no subscriber. Add `subscribe()` or `block()` at the end. If `subscribe()` is the
last line of `main`, the program may end before the response arrives. Use `block()` there.

**`block()/blockFirst()/blockLast() are blocking, which is not supported in thread ...`** You called `block()` inside
reactive code. Use `flatMap` to continue with the result instead.

**`NotFoundException` for something that exists.** GitHub answers 404 instead of 403 for private resources. Check that
the token is set and has access to the repository.

**`ForbiddenException: Resource not accessible by personal access token`.** The token lacks a permission. The
documentation of each endpoint lists the permission it needs, and `getDocumentationUrl()` links to it.

**`RateLimitException` after a few requests.** Without a token you have 60 requests per hour. Set one. Search has its own
limit per minute.

**`ResponseParseException` from `getContents`.** The path is a directory. Use `getDirectoryContents`.

**`IllegalStateException: No content included`.** The file is larger than 1 MB, or comes from a directory listing. Use
`contents().download(...)`.

**`ConflictException` when saving a file.** The file changed after you read its SHA, or two changes ran at the same time.
Read it again and repeat. Do not change several files of one branch in parallel.

**`getMergeable()` returns null.** GitHub computes it in the background. Ask again after a moment, and call
`clearCache()` first if the cache is on.

**`PKIX path building failed`.** Your network replaces TLS certificates. Import its certificate into a Java trust store,
and point `-Djavax.net.ssl.trustStore` to it.

**Proxy.** The client uses the standard Java settings, such as `-Dhttps.proxyHost` and `-Dhttps.proxyPort`.

**Some calls take exactly as long as the timeout on Java 11.** Early Java 11 builds such as 11.0.1 have a bug with empty
responses. Update to a current Java 11 release.
