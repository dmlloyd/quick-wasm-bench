package io.github.dmlloyd.wasm;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

import com.dylibso.chicory.runtime.Instance;
import com.dylibso.chicory.runtime.Machine;
import com.dylibso.chicory.runtime.Store;
import com.dylibso.chicory.wasi.WasiOptions;
import com.dylibso.chicory.wasi.WasiPreview1;
import com.dylibso.chicory.wasm.Parser;
import com.dylibso.chicory.wasm.WasmModule;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(name = "quick-wasm-bench", description = "Quick WASM benchmarker", mixinStandardHelpOptions = true)
public class QuickWasmBench implements Runnable {

    private static final HashMap<String, WasmModule> aotModules = new HashMap<>();
    private static final HashMap<String, Function<Instance, Machine>> aotMachineFactories = new HashMap<>();

    static {
        aotModules.put("ShootoutAckermann", ShootoutAckermann.load());
        aotMachineFactories.put("ShootoutAckermann", ShootoutAckermann::create);
        aotModules.put("ShootoutBase64", ShootoutBase64.load());
        aotMachineFactories.put("ShootoutBase64", ShootoutBase64::create);
        aotModules.put("ShootoutED25519", ShootoutED25519.load());
        aotMachineFactories.put("ShootoutED25519", ShootoutED25519::create);
        aotModules.put("ShootoutGimli", ShootoutGimli.load());
        aotMachineFactories.put("ShootoutGimli", ShootoutGimli::create);
        aotModules.put("ShootoutHeapsort", ShootoutHeapsort.load());
        aotMachineFactories.put("ShootoutHeapsort", ShootoutHeapsort::create);
        aotModules.put("ShootoutNestedLoop", ShootoutNestedLoop.load());
        aotMachineFactories.put("ShootoutNestedLoop", ShootoutNestedLoop::create);
        aotModules.put("ShootoutXChaCha20", ShootoutXChaCha20.load());
        aotMachineFactories.put("ShootoutXChaCha20", ShootoutXChaCha20::create);
    }

    @Option(names = "-i", description = "run the benchmark in interpreted mode instead of AOT mode")
    boolean interp = false;

    @Option(names = "-q", description = "do not print any output (except for the summary if -s is given)")
    boolean quiet = false;

    @Option(names = "-s", description = "print a summary of nanosecond timings at the end which can be imported into a spreadsheet")
    boolean summary = false;

    @Option(names = "-n", description = "run <cnt> iterations before exiting (default is run until terminated)")
    int cnt = Integer.MAX_VALUE;

    @Parameters(index = "0", description = "benchmark name")
    String testName;

    @Override
    public void run() {
        try {
            WasiOptions.Builder optBuilder = WasiOptions.builder();
            ByteArrayInputStream stdinStream = null;
            InputStream is = QuickWasmBench.class.getClassLoader().getResourceAsStream(testName + ".stdin");
            if (is != null) {
                // make the input stream repeatable
                try (var ignored = is) {
                    stdinStream = new ByteArrayInputStream(is.readAllBytes()) {
                        public void close() {
                            pos = 0;
                        }
                    };
                    optBuilder.withStdin(stdinStream);
                }
            }
            WasiOptions options = optBuilder.build();
            WasiPreview1 wasi = WasiPreview1.builder().withOptions(options).build();
            WasmModule module;
            Instance.Builder ib;
            if (interp) {
                module = loadModule();
                Store store = new Store().addFunction(wasi.toHostFunctions());
                ib = Instance.builder(module).withImportValues(store.toImportValues());
            } else {
                module = aotModules.get(testName);
                var machineFactory = aotMachineFactories.get(testName);
                if (module == null || machineFactory == null) {
                    throw new IllegalArgumentException("No precompiled module available for: " + testName);
                } else {
                    System.out.printf("Using precompiled module: %s\n", testName);
                }

                Store store = new Store().addFunction(wasi.toHostFunctions());
                ib = Instance.builder(module).withMachineFactory(machineFactory)
                        .withImportValues(store.toImportValues());
            }

            List<Duration> durations = new ArrayList<>();
            if (!quiet) {
                System.out.println("Starting benchmark");
            }
            for (int i = 1; i <= cnt; i++) {
                Instant start = Instant.now();
                ib.build();
                Instant end = Instant.now();
                Duration duration = Duration.between(start, end);
                durations.add(duration);
                if (!quiet) {
                    System.out.printf("Iteration %d time: %s (%d ms)\n", Integer.valueOf(i), duration,
                            Long.valueOf(duration.toMillis()));
                }
                if (stdinStream != null) {
                    stdinStream.reset();
                }
            }
            if (summary) {
                for (Duration d : durations) {
                    System.out.println(d.toNanos());
                }
            }
        } catch (Exception e) {
            System.err.println("Error running benchmark: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private WasmModule loadModule() throws IOException {
        InputStream is;
        WasmModule module;
        is = QuickWasmBench.class.getClassLoader().getResourceAsStream(testName + ".wasm");
        if (is == null) {
            throw new IllegalArgumentException("Wasm file not found: " + testName + ".wasm");
        }
        try (InputStream ignored = is) {
            module = Parser.parse(is);
        }
        return module;
    }

    public static void main(String... args) {
        int exitCode = new CommandLine(new QuickWasmBench()).execute(args);
        System.exit(exitCode);
    }

}
