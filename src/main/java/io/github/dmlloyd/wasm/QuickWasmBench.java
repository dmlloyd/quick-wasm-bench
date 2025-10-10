package io.github.dmlloyd.wasm;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.UndeclaredThrowableException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

import com.dylibso.chicory.compiler.MachineFactoryCompiler;
import com.dylibso.chicory.runtime.Instance;
import com.dylibso.chicory.runtime.Machine;
import com.dylibso.chicory.runtime.Store;
import com.dylibso.chicory.wasi.WasiOptions;
import com.dylibso.chicory.wasi.WasiPreview1;
import com.dylibso.chicory.wasm.Parser;
import com.dylibso.chicory.wasm.WasmModule;

public final class QuickWasmBench {
    private static final Thread mainThread = Thread.currentThread();
    private static volatile boolean quit;

    private static HashMap<String, WasmModule> aotModules = new HashMap<>();
    private static HashMap<String, Function<Instance, Machine>> aotMachineFactories = new HashMap<>();

    static {
        aotModules.put("ShootoutAckermann", ShootoutAckermann.load());
        aotMachineFactories.put("ShootoutAckermann",  ShootoutAckermann::create);
        aotModules.put("ShootoutBase64", ShootoutBase64.load());
        aotMachineFactories.put("ShootoutBase64",  ShootoutBase64::create);
        aotModules.put("ShootoutED25519", ShootoutED25519.load());
        aotMachineFactories.put("ShootoutED25519",  ShootoutED25519::create);
        aotModules.put("ShootoutGimli", ShootoutGimli.load());
        aotMachineFactories.put("ShootoutGimli",  ShootoutGimli::create);
        aotModules.put("ShootoutHeapsort", ShootoutHeapsort.load());
        aotMachineFactories.put("ShootoutHeapsort",  ShootoutHeapsort::create);
        aotModules.put("ShootoutNestedLoop", ShootoutNestedLoop.load());
        aotMachineFactories.put("ShootoutNestedLoop",  ShootoutNestedLoop::create);
        aotModules.put("ShootoutXChaCha20", ShootoutXChaCha20.load());
        aotMachineFactories.put("ShootoutXChaCha20",  ShootoutXChaCha20::create);
    }

    public static void main(String[] argsArray) throws Throwable {
        ArrayDeque<String> args = new ArrayDeque<>(Arrays.asList(argsArray));
        String arg = args.removeFirst();
        boolean interp = false;
        boolean quiet = false;
        boolean summary = false;
        int cnt = Integer.MAX_VALUE;
        while (arg.startsWith("-")) {
            switch (arg) {
                case "-i" -> interp = true;
                case "-q" -> quiet = true;
                case "-s" -> summary = true;
                case "-n" -> cnt = Integer.parseInt(args.removeFirst());
                default -> throw new IllegalArgumentException("Unknown argument: " + arg);
            }
            arg = args.removeFirst();
        }
        String testName = arg;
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
            is = QuickWasmBench.class.getClassLoader().getResourceAsStream(testName + ".wasm");
            if (is == null) {
                throw new IllegalArgumentException("Wasm file not found: " + testName + ".wasm");
            }
            try (InputStream ignored = is) {
                module = Parser.parse(is);
            }
            Store store = new Store().addFunction(wasi.toHostFunctions());
            ib = Instance.builder(module).withImportValues(store.toImportValues());
        } else {
            module = aotModules.get(testName);
            var machineFactory = aotMachineFactories.get(testName);
            if ( module == null || machineFactory == null ) {
                System.out.printf("Runtime compiling: %s\n", testName);

                is = QuickWasmBench.class.getClassLoader().getResourceAsStream(testName + ".wasm");
                if (is == null) {
                    throw new IllegalArgumentException("Wasm file not found: " + testName + ".wasm");
                }
                try (InputStream ignored = is) {
                    module = Parser.parse(is);
                }
                machineFactory = MachineFactoryCompiler::compile;
            } else {
                System.out.printf("Using precompiled module: %s\n", testName);
            }

            Store store = new Store().addFunction(wasi.toHostFunctions());
            ib = Instance.builder(module).withMachineFactory(machineFactory).withImportValues(store.toImportValues());
        }
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            quit = true;
            for (;;) {
                try {
                    mainThread.join();
                    return;
                } catch (InterruptedException ignored) {
                }
            }
        }));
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
                System.out.printf("Iteration %d time: %s (%d ms)\n", Integer.valueOf(i), duration, Long.valueOf(duration.toMillis()));
            }
            if (quit) {
                break;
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
    }
}
