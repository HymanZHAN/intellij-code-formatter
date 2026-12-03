# IntelliJ IDEA Java Formatter (Standalone)

A Java-only CLI that uses IntelliJ IDEA's formatting engine without a full IDE installation. It recursively formats or checks `.java` files under a directory.

## Features

- IntelliJ IDEA 2026.3.0.1 Java formatting
- Recursive directory traversal; `.git`, `build`, `target`, `out`, and `node_modules` are skipped
- `--check` verifies formatting without changing files
- Bundled ICIJ code style, or a custom IntelliJ code-style XML export
- Headless operation and a self-contained JVM JAR
- Preserves source-file line endings

The Maven-plugin module and non-Java language formatters have been removed. XML remains the format for code-style configuration, not a supported source language.

## Build and JVM Requirements

- **Java 25** or higher
- **Maven 3.9+** (wrapper included)

## Build

On a fresh checkout, or after cleaning, run these as separate commands:

```bash
./mvnw generate-sources
./mvnw package
```

The first command downloads IntelliJ IDEA (~1.7 GB, cached) and extracts the required JARs. Maven resolves the local system-scoped dependencies before compilation, so combining these phases in one invocation does not work on a fresh checkout.

The runnable JAR is `formatter-core/target/intellij-code-formatter.jar`.

```bash
# Run tests
./mvnw test

# Clean, including the extracted IntelliJ JARs
./mvnw clean
```

After `clean`, repeat `generate-sources` before `package`.

## Native CLI (Linux x86-64)

Install **GraalVM for JDK 25**, plus GCC and zlib development headers. The parity tests also need Python 3 (standard library only). After building the JVM JAR:

```bash
# With SDKMAN, select your installed GraalVM version for this shell
sdk use java 25.0.5.1-graal
./formatter-core/scripts/build-native
./formatter-core/scripts/test-native

./formatter-core/target/native/idea-format --check src/main/java
```

Alternatively, set `GRAALVM_HOME` explicitly when running `build-native`. The script uses a 4 GB builder heap and four compiler threads; additional Native Image options can be passed as arguments.

The `scripts/idea-format` launcher automatically prefers the native binary when it exists. Rebuild native after changing the JVM JAR; to explicitly use the JVM, invoke `java -jar`.

The native CLI needs **no installed JVM**, but is not a single-file executable: keep all generated `.so` files beside `idea-format`. `formatter-core/target/idea-format-native.tar.gz` packages this directory for distribution. It requires a compatible Linux/glibc system and the system libraries used by headless AWT. Other operating systems have not been validated.

Reachability metadata lives in `formatter-core/native/`. Native/JVM parity tests cover bundled and custom styles, Javadoc normalization, forced braces, modern Java syntax, malformed source, CRLF, ignored files, and CLI errors.

A local Linux source-tree check, using five fresh processes with a warm filesystem cache, measured median times of **0.184 s native vs 1.723 s JVM**. Sample peak RSS was **95 MiB vs 283 MiB**. These are observations on one machine, not performance guarantees.

## Usage

```bash
# Format every .java file recursively
./formatter-core/scripts/idea-format src/main/java

# Check without writing changes
./formatter-core/scripts/idea-format --check src/main/java

# Use a custom code-style XML export
./formatter-core/scripts/idea-format --style my-codestyle.xml src/main/java
```

Export a style from IntelliJ IDEA with **Settings > Editor > Code Style > Export > IntelliJ IDEA code style XML**. Without `--style`, the CLI uses `formatter-core/src/main/resources/icij-codestyle.xml`.

The JAR can also be run directly:

```bash
java -jar formatter-core/target/intellij-code-formatter.jar --check src/main/java
```

### Exit codes

| Code | Meaning |
|------|---------|
| `0` | Success; all files formatted or already compliant |
| `1` | `--check` found formatting differences |
| `2` | Invalid arguments, or a file failed to read or format |

Non-Java files are ignored during directory traversal.

## Architecture

```text
pom.xml                         # Parent build and release configuration
formatter-core/
  pom.xml                       # CLI build and IntelliJ extraction
  src/main/java/com/intellij/formatter/
    JetbrainsFormatterApplication.java
    bootstrap/                  # Minimal IntelliJ application and Java registration
    config/                     # Code-style XML loading
    core/                       # Java formatting and directory traversal
    services/                   # Headless IntelliJ service implementations
  src/main/resources/icij-codestyle.xml
  src/test/                     # Java formatting, configuration, and CLI tests
  native/                       # Native Image reachability metadata
  scripts/idea-format           # Native-first launcher, with JVM fallback
  scripts/build-native          # Compile and package the Linux native CLI
  scripts/test-native           # Native/JVM parity checks
  target/                       # Generated artifacts (gitignored)
```

The formatter creates a mock IntelliJ application and project, parses Java into PSI trees, and applies `CodeStyleManager` under a write action. It does not compile or execute the source being formatted.

## Troubleshooting

- Missing local IntelliJ JAR: run `./mvnw generate-sources` before building.
- Java version error: use Java 25 or higher.
- Reflective-access error: use the launcher, which supplies the JVM `--add-opens` flags.

For verbose bootstrap logging:

```bash
java -Didea.log.debug=true -jar formatter-core/target/intellij-code-formatter.jar --check src/main/java
```

## Releases

```bash
make release NEW_VERSION=x.y.z
git push origin main --tags
```

This updates the root POM's `revision`, commits and tags the release. GitHub Actions builds and tests both CLI variants, attaches the runnable JAR and Linux x86-64 native archive to the GitHub Release, and publishes the core JAR artifact to Maven Central. Deployment requires the Sonatype and GPG repository secrets configured in `.github/workflows/maven.yml`.

## License

MIT License. Built on IntelliJ IDEA by JetBrains; bundled dependencies retain their respective licenses.
