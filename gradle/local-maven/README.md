# gradle/local-maven — local stand-in for unreachable NeoForged artifacts

**Delete this whole directory once `maven.neoforged.net` is reachable from your network.**

## Why it exists

`net.neoforged:neoform:1.21.1-20240808.144430` (pulled in by every NeoForge 1.21.1 version)
declares a dependency on:

```
net.neoforged:minecraft-dependencies:1.21.1
```

That artifact is published **only** to `https://maven.neoforged.net`. On this machine that host is
unreachable (its DNS answers are poisoned with unrelated addresses), and the available mirror is
missing it too — verified 404 on:

- `https://neoforged.forgecdn.net/releases/...`
- `https://bmclapi2.bangbang93.com/maven/...`
- `https://mirrors.qlu.edu.cn/bmclapi/...`
- `https://maven.aliyun.com/repository/public/...`
- `https://repo.huaweicloud.com/repository/maven/...`
- `https://repo.maven.apache.org/maven2/...` (Maven Central)

Removing the dependency from the graph instead is not an option: doing so strips
`com.mojang:brigadier` and `com.mojang:datafixerupper` (among others) off the compile classpath and
compilation fails on `com.mojang.brigadier.Message` / `com.mojang.serialization.Keyable`.

## What the file is

`net/neoforged/minecraft-dependencies/1.21.1/minecraft-dependencies-1.21.1.pom` is a **reconstruction**.
Its `<dependencies>` list is generated from the `libraries` array of Mojang's own 1.21.1 version
manifest (`https://piston-meta.mojang.com/v1/packages/499680d659b7a0ccb2fa9a809c345c5baf2ace7d/1.21.1.json`),
which is the same data NeoForm aggregates the real artifact from.

It contains **both** halves, and both are required:

- **49** plain `<scope>compile</scope>` dependencies — every `group:artifact:version` entry. Without
  these, compilation fails on `com.mojang.brigadier.Message` / `com.mojang.serialization.Keyable`.
- **8** `<classifier>natives-windows</classifier>` `<scope>runtime</scope>` dependencies — the
  `:natives-windows` entries of the same manifest. Without these, `runClient` dies instantly right
  after `Loading ImmediateWindowProvider fmlearlywindow` with exit code 1, because LWJGL has no
  native libraries on the classpath.

Only the Windows x64 natives are listed. If you ever need to run a client on another platform, add
its `natives-*` entries from the same manifest.

It is served as a `pom`-packaging module and wired up as the `LocalStandIns` repository in
`settings.gradle`.


## Caveats

- It is **not** byte-identical to the published artifact. It compiles cleanly, but if `runClient` /
  `runServer` later complains about a missing native or library, add the offending coordinate here
  (or better: get network access and delete this directory).
- Regenerate it if you change `minecraft_version` in `gradle.properties`.
