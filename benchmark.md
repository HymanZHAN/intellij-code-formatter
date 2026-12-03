# Native vs JVM JAR benchmark

Measured on **2026-12-02**, using the installed, feature-parity-corrected IntelliJ IDEA **2026.3.0.1** formatter builds on Linux x86-64.

## Workload and method

- Project: `/SAPDev/Work/pjm-srv/`.
- Command arguments: `--all --check`.
- Both wrappers selected the same **1,050 maintained Java files**, using the project's `.idea/codeStyles/Project.xml`.
- Every run reported **262 files needing formatting** and exited with status `1` (expected for check differences).
- Java source hashes were unchanged after the benchmark.
- Three fresh-process runs per variant, executed sequentially in this order: native, JAR, JAR, native, native, JAR.
- GNU `/usr/bin/time` recorded elapsed time, user CPU time, system CPU time, and maximum resident set size (RSS).
- Both wrappers used identical Git selection, temporary staging, and live-output handling. Output was redirected to log files for measurement.
- JVM: **SapMachine OpenJDK 25.0.5.1+2-LTS**, with no explicit heap or GC tuning in the invocation.

## Results

Times are seconds; peak RSS is MiB (GNU time's RSS value divided by 1,024).

| Variant | Run | Elapsed | User CPU | System CPU | Peak RSS |
| --- | ---: | ---: | ---: | ---: | ---: |
| Native | 1 | 11.40 | 11.12 | 0.28 | 142.41 |
| Native | 2 | 12.32 | 11.99 | 0.30 | 131.07 |
| Native | 3 | 11.50 | 11.26 | 0.22 | 251.71 |
| JVM JAR | 1 | 11.98 | 41.19 | 0.67 | 641.76 |
| JVM JAR | 2 | 12.42 | 47.81 | 0.68 | 583.27 |
| JVM JAR | 3 | 12.05 | 42.42 | 0.68 | 574.74 |

### Medians

Each column is calculated independently. Total CPU is the median of each run's user + system CPU time.

| Metric | Native | JVM JAR |
| --- | ---: | ---: |
| Elapsed time | **11.50 s** | 12.05 s |
| User CPU time | **11.26 s** | 42.42 s |
| System CPU time | **0.28 s** | 0.68 s |
| Total CPU time | **11.48 s** | 43.10 s |
| Peak RSS | **142.41 MiB** | 583.27 MiB |

## Interpretation

- **Memory:** native's median peak RSS was approximately **76% lower**, or **4.1× smaller**.
- **CPU consumption:** native used approximately **73% less total CPU time**, or **3.8× less**.
- **Elapsed time:** native was approximately **5% faster** in this sample. The elapsed-time ranges overlap, so the stronger observed benefits are lower memory and CPU consumption, not a decisive throughput advantage.
- JVM CPU time includes work across runtime threads, such as JIT compilation and garbage collection. CPU time exceeding elapsed time does not establish that files are formatted concurrently.
- Native requires no installed JVM, but its executable must remain alongside the distribution's shared libraries.

These are observations from three runs per variant on one machine, not performance guarantees. Filesystem caches were not reset, and background load was not controlled. Native peak RSS varied from 131 to 252 MiB. RSS is resident memory, not configured heap size or total allocations; the measurement is not a sum of simultaneous RSS across the wrapper and its child processes.

## Reproduce

The installed wrappers invoke these artifacts:

- Native: `~/.local/lib/idea-format/idea-format`.
- JAR: `java -jar ~/.local/lib/idea-format/intellij-code-formatter.jar`.

Run from fish using the installed wrappers:

```fish
cd /SAPDev/Work/pjm-srv
/usr/bin/time -v idea-format --all --check
/usr/bin/time -v idea-format-jar --all --check
```

Look for `Maximum resident set size (kbytes)` and divide by 1,024 for MiB. Both commands are expected to exit with status `1` while formatting differences remain. Use GNU `/usr/bin/time` explicitly rather than fish's built-in `time` to record RSS.

## Artifact identification

SHA-256 digests of the measured artifacts and project style:

| Artifact | SHA-256 |
| --- | --- |
| Native executable | `dcb6365bb60d3b59c21122e85cdf9a40f992a78f73b4002cc593248bdeb5c1f6` |
| JVM JAR | `adf36e592919f4104b3104829d58eb7fedcffee6ced2f8e337142700ab82ceb7` |
| Project code style | `c4b21cbf050435eb187671c48782f30e90fdb1fe571eaa1a3fec12e79ad95731` |

Raw CSV, metadata, per-run timings, and formatter output were recorded locally at `/tmp/idea-format-rss-20261202-175028-dh_mp0dj/`. That temporary directory is not part of the repository and may be removed by system cleanup; the measurements are preserved in this document.

## Single large-file check — five rounds

Measured on **2026-12-02**, using the same installed artifacts, JVM, project style, and GNU time measurement method as above.

### Workload

Selected the largest maintained Java file by byte size in `/SAPDev/Work/pjm-srv/`:

```text
integration-tests/src/test/java/com/sap/calm/imp/pjm/srv/steps/ReleaseAndVersion.java
```

- Size: **100,445 bytes**, **2,102 lines**.
- Checked only this explicit file, without `--all`.
- Five fresh-process rounds per variant, with native first in odd rounds and JAR first in even rounds. Runs were sequential, not concurrent.
- Timing includes the wrapper's Git selection and staging overhead, engine startup, and checking the selected file. Output was redirected to per-run logs.
- All ten runs selected exactly one file, reported **1 of 1 files not formatted correctly**, and exited with status `1` as expected.
- The source file's SHA-256 digest was unchanged after every run; no source formatting was written back.

### Per-round results

Times are seconds; peak RSS is MiB.

| Variant | Round | Elapsed | User CPU | System CPU | Peak RSS |
| --- | ---: | ---: | ---: | ---: | ---: |
| Native | 1 | 0.48 | 0.45 | 0.03 | 105.41 |
| Native | 2 | 0.92 | 0.40 | 0.04 | 105.65 |
| Native | 3 | 0.55 | 0.50 | 0.04 | 105.36 |
| Native | 4 | 0.48 | 0.43 | 0.04 | 105.46 |
| Native | 5 | 0.48 | 0.44 | 0.03 | 105.73 |
| JVM JAR | 1 | 2.01 | 9.18 | 0.30 | 332.55 |
| JVM JAR | 2 | 2.11 | 9.35 | 0.31 | 342.07 |
| JVM JAR | 3 | 1.87 | 8.88 | 0.32 | 334.48 |
| JVM JAR | 4 | 1.94 | 8.77 | 0.32 | 336.88 |
| JVM JAR | 5 | 2.38 | 10.31 | 0.33 | 345.39 |

### Medians and interpretation

As above, medians are calculated independently; total CPU is the median of each run's user + system CPU time.

| Metric | Native | JVM JAR |
| --- | ---: | ---: |
| Elapsed time | **0.48 s** | 2.01 s |
| User CPU time | **0.44 s** | 9.18 s |
| System CPU time | **0.04 s** | 0.32 s |
| Total CPU time | **0.47 s** | 9.48 s |
| Peak RSS | **105.46 MiB** | 336.88 MiB |

For this single-file workload, native was approximately **4.2× faster**, consumed **95% less CPU time** (about **20× less**), and had **69% lower peak RSS** (about **3.2× smaller**) by the medians.

Unlike the full-project check, a fresh JVM has little work over which to amortize startup and JIT compilation. These results are consistent with native's startup advantage, but the benchmark does not isolate startup from formatting time. Native elapsed times ranged from 0.48 to 0.92 seconds, while JVM elapsed times ranged from 1.87 to 2.38 seconds. Background load was not controlled and filesystem caches were not reset.

### Reproduce

Run each command once per round, alternating which variant runs first:

```fish
cd /SAPDev/Work/pjm-srv
/usr/bin/time -v idea-format --check integration-tests/src/test/java/com/sap/calm/imp/pjm/srv/steps/ReleaseAndVersion.java
/usr/bin/time -v idea-format-jar --check integration-tests/src/test/java/com/sap/calm/imp/pjm/srv/steps/ReleaseAndVersion.java
```

Raw CSV, metadata (including the selected file's SHA-256 digest), timings, and output logs were recorded locally at `/tmp/idea-format-single-file-20261202-175725-82oesoz6/`. This temporary directory is not part of the repository; the results are preserved above.
