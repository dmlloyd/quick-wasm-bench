# Quick WASM benchmarker

## Usage

```
$ mvn clean install
$ java -jar target/quarkus-app/quarkus-run.jar [-i] [-s] [-n <cnt>] [-q] <benchmark-name>
```

or to run as a native binary:

```
$ mvn clean install -Pnative
$ ./target/quick-wasm-bench-1.0-SNAPSHOT-runner  [-i] [-s] [-n <cnt>] [-q] <benchmark-name>
```


Supported switches:

* `-i`: run the benchmark in interpreted mode instead of AOT mode
* `-s`: print a summary of nanosecond timings at the end which can be imported into a spreadsheet
* `-n <cnt>`: run `<cnt>` iterations before exiting (default is run until terminated)
* `-q`: do not print any output (except for the summary if `-s` is given)

Supported benchmarks:

* `ShootoutAckermann`
* `ShootoutBase64`
* `ShootoutED25519`
* `ShootoutGimli`
* `ShootoutNestedLoop`
* `ShootoutXChaCha20`

Additional benchmarks may be added by adding the corresponding `.wasm` file to `src/main/resources` and updating the `pom.xml` to generate an AOT stub for it.

To generate the corresponding `.wat` file (useful for reference and debugging), use `wasm2wat` (part of the `wabt` tool kit).

To transform a benchmark file from e.g. the `wasm-score` project which only imports `start` and `end` functions, use `wasm-merge`, e.g.:

```
$ wasm-merge --all-features ~/src/wasm/wasm-score/benchmarks/shootout/shootout-ed25519.wasm benchmark src/misc/stub.wasm bench -o src/wasm/ShootoutED25519.wasm
```
