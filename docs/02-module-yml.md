# module.yml

Every module jar needs a `module.yml` at the root of the jar. The loader reads it before any of your classes are
loaded.

```yaml
name: hello                                # required
main: dev.example.hello.HelloModule        # required
version: 1.0.0                             # optional, default "unknown"
description: "Greetings and player reports" # optional
depends: [other-module]                    # optional, default []
api-version: 1                             # required
```

| Field | Required | Rules |
|---|---|---|
| `name` | yes | 1 to 40 characters, letters, digits, `_` and `-` (`[A-Za-z0-9_-]{1,40}`). Unique among installed modules, compared without case. It names your data folder (`plugins/Sentrix/modules/<name>/`), is the owner of your commands and is what other modules write in `depends`. |
| `main` | yes | Fully qualified name of the class that implements `dev.toprak.sentrix.api.module.SentrixModule`. It needs a public no-argument constructor. Surrounding spaces are removed. |
| `version` | no | Any value, shown in `/sentrix modules` and returned by `ModuleContext#version()`. Default `unknown`. Quote it (`'1.0'`) so YAML does not turn it into a number. |
| `description` | no | One line, returned by `ModuleInfo#description()`. Default empty. |
| `depends` | no | List of module names that must load first. Every entry is a hard dependency, see [03 Lifecycle](03-lifecycle.md). Names are compared without case. |
| `api-version` | yes | Integer, 1 or higher: the Sentrix API version the module was built for. Sentrix 0.1.0 provides `1`. A higher number than the running core provides stops the module from loading, see [16 API versioning](16-api-versioning.md). |

The name `modcheck` is reserved: the mod check used to be a module jar and is built into the core now, so a jar
called `modcheck` is skipped with the hint to delete it.

## Filling in the version from Gradle

The example modules write `version: '${version}'` and let Gradle insert the project version:

```groovy
tasks.named('processResources') {
    inputs.property('version', project.version)
    filesMatching('module.yml') {
        expand(version: project.version)
    }
}
```

## What the loader checks

The checks run in this order, the first one that fails decides the message (the exact texts are listed in
[15 Troubleshooting](15-troubleshooting.md)):

1. The jar contains `module.yml`.
2. It is valid YAML.
3. `name` exists and matches the pattern.
4. `main` exists and is not blank.
5. `api-version` is an integer (`1`, not `"1"` and not `1.0`) and at least 1.
6. The name is not a built-in feature (`modcheck`).
7. `api-version` is not higher than the API version of the running core.
8. No other jar already uses the same name (jars are read in file name order, without case, so the first file wins).

Only after that are the dependencies sorted and the `main` class loaded. A class that cannot be found, does not
implement `SentrixModule` or has no usable no-argument constructor fails at `onLoad` time with
`onLoad failed: ...`.
