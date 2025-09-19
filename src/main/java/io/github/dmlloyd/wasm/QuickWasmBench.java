package io.github.dmlloyd.wasm;

import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.UndeclaredThrowableException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Arrays;

import com.dylibso.chicory.runtime.Instance;
import com.dylibso.chicory.runtime.Machine;
import com.dylibso.chicory.runtime.Store;
import com.dylibso.chicory.wasi.WasiOptions;
import com.dylibso.chicory.wasi.WasiPreview1;
import com.dylibso.chicory.wasm.WasmModule;

public final class QuickWasmBench {
    public static void main(String[] argsArray) throws Throwable {
        ArrayDeque<String> args = new ArrayDeque<>(Arrays.asList(argsArray));
        String arg = args.removeFirst();
        WasiOptions.Builder optBuilder = WasiOptions.builder();
        InputStream is = QuickWasmBench.class.getClassLoader().getResourceAsStream(arg + ".stdin");
        if (is != null) {
            optBuilder.withStdin(is);
        }
        WasiOptions options = optBuilder.build();
        WasiPreview1 wasi = WasiPreview1.builder().withOptions(options).build();
        Class<?> genClass = Class.forName(QuickWasmBench.class.getPackageName() + "." + arg);
        System.out.printf("Loaded class %s\n", genClass.getName());
        WasmModule module = (WasmModule) genClass.getMethod("load").invoke(null);
        Store store = new Store().addFunction(wasi.toHostFunctions());
        Instance.Builder ib = Instance.builder(module).withMachineFactory(instance -> {
            try {
                return ((Machine)genClass.getMethod("create", Instance.class).invoke(null, instance));
            } catch (IllegalAccessException e) {
                throw new IllegalAccessError(e.getMessage());
            } catch (InvocationTargetException e) {
                try {
                    throw e.getCause();
                } catch (RuntimeException | Error e2) {
                    throw e2;
                } catch (Throwable ex) {
                    throw new UndeclaredThrowableException(ex);
                }
            } catch (NoSuchMethodException e) {
                throw new NoSuchMethodError(e.getMessage());
            }
        }).withImportValues(store.toImportValues());
        for (int i = 1;; i++) {
            Instant start = Instant.now();
            ib.build();
            Instant end = Instant.now();
            Duration duration = Duration.between(start, end);
            System.out.printf("Iteration %d time: %s (%d ms)\n", Integer.valueOf(i), duration, Long.valueOf(duration.toMillis()));
        }
    }
}
