# Replikativ compatibility distribution

This is a temporary Apache-2.0 distribution of http-kit for Kabel and Netz
deployments that need both of these changes before they are available in an
upstream release:

- [http-kit#617](https://github.com/http-kit/http-kit/pull/617): RFC 7692
  WebSocket `permessage-deflate`, disabled by default;
- [http-kit#619](https://github.com/http-kit/http-kit/pull/619): observable
  outbound queue watermarks and an optional per-connection byte ceiling.
  Upstream `v2.9.0-beta5` took `queued-bytes` and the bounds on pipelined
  responses and unhandled frames from it; `writable?`, `on-writable` and the
  water marks are still only here.

It also implements Ring's `AsyncSocket` (`-send-async`) with completion
callbacks that run when the message has actually reached the socket.

The integration is based on upstream `v2.9.0-beta5` and is tested both with
http-kit's full suite and Kabel's transport, compression, adapter, and pub/sub
suites. The two changes remain separate commits so they can continue through
upstream review independently.

## Dependency

The prepared coordinate and version are:

```clojure
org.replikativ/http-kit {:mvn/version "2.9.0-beta5-replikativ.1"}
```

This distribution intentionally keeps the upstream namespaces and Java package
names (`org.httpkit.*`) so existing code does not need an adapter. Consequently,
**do not put it on the same classpath as `http-kit/http-kit`**. If another
dependency brings in upstream http-kit, exclude it at that dependency boundary.
For example:

```clojure
org.replikativ/kabel
{:mvn/version "..."
 :exclusions [http-kit/http-kit]}

org.replikativ/http-kit
{:mvn/version "2.9.0-beta5-replikativ.1"}
```

## Lifecycle

This is a compatibility bridge, not an independent API fork. Replikativ-only
work should remain packaging, integration testing, and narrowly scoped fixes
needed to operate the two upstream changes together. Once suitable upstream
versions of both changes are released, consumers should return to
`http-kit/http-kit` and this distribution should be retired.

No artifact is published merely by preparing this branch. Publication and a
matching Git tag are explicit release actions. CircleCI builds and tests normal
branches, but deploys only the exact tag
`replikativ-v2.9.0-beta5.1`; pushing `main` cannot publish by itself.
