# Native Image metadata

`reachability-metadata.json` was collected with the GraalVM JDK 25 tracing agent while checking this project's Java sources and formatting disposable copies with the bundled, two-space, and tabs code styles.

Java's Javadoc and forced-brace processors are registered alongside the formatting model. The brace processor is package-private, so its constructor is explicitly registered for reflection. The metadata also covers the range-marker fields and resource-bundle internals reached when these processors change PSI text.

The public fields of `CodeStyleSettings`, `CommonCodeStyleSettings`, `CommonCodeStyleSettings.IndentOptions`, and `JavaCodeStyleSettings` are explicitly registered so custom XML options are not limited to the training styles.

After changing IntelliJ or the bootstrap, collect a fresh trace into a temporary directory and review it against this file:

```bash
"$JAVA_HOME/bin/java" \
  -agentlib:native-image-agent=config-output-dir=/tmp/formatter-native-config-new \
  -jar formatter-core/target/intellij-code-formatter.jar \
  --check formatter-core/src
```

Repeat with `config-merge-dir` and different styles and representative Java files. Use disposable copies for runs without `--check`. Retain the four `allPublicFields` registrations when updating metadata.

`../scripts/build-native` enables all charsets because IntelliJ's `CharsetToolkit` initializes UTF-32 charsets even though the CLI reads source files as UTF-8. It uses strict reachability metadata and disables JVM fallback. `../scripts/test-native` exits on missing metadata and verifies native/JVM output parity, including expected Javadoc alignment and forced braces (not just agreement between the two executables).

This metadata has only been validated on Linux x86-64 with GraalVM 25. The generated AWT shared libraries must travel with the executable.
