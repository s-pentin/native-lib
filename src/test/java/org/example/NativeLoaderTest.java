package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class NativeLoaderTest {
    private final Path path = Path.of(System.getProperty("example.library"));

    @Test
    void callsFunctionsWithMixedAndWideArguments() {
        var library = NativeLoader.load(path, ExampleLibrary.class);
        assertEquals(16.0, library.calculate(2, 3.5, 4.0f));
        assertEquals(5_000_000_000L, library.identity64(5_000_000_000L));
        assertEquals(-1.25f, library.half(-2.5f));
    }

    @Test
    void callsAnnotatedVoidAndZeroArgumentFunctions() {
        var library = NativeLoader.load(path, ExampleLibrary.class);
        library.storeValue(42);
        assertEquals(42, library.readValue());
        library.storeValue(-7);
        assertEquals(-7, library.readValue());
    }

    @Test
    void handlesObjectMethodsWithoutBindingNativeFunctions() {
        var library = new CountingLibrary(path);
        var proxy = library.createProxy();
        assertTrue(proxy.toString().contains(ExampleLibrary.class.getName()));
        assertEquals(System.identityHashCode(proxy), proxy.hashCode());
        assertNotEquals(null, proxy);
        assertNotEquals(proxy, library.createProxy());
        assertEquals(0, library.bindCount.get());
    }

    @Test
    void bindsOncePerMethodAndReusesHandleWithNewArguments() {
        var library = new CountingLibrary(path);
        var proxy = library.createProxy();
        assertEquals(17L, proxy.identity64(17L));
        assertEquals(-3L, proxy.identity64(-3L));
        assertEquals(1, library.bindCount.get());
        assertEquals(4f, proxy.half(8f));
        assertEquals(2, library.bindCount.get());
    }

    @Test
    @Timeout(15)
    void bindsOnceOnConcurrentFirstCalls() throws Exception {
        var library = new CountingLibrary(path);
        var proxy = library.createProxy();
        int threads = 8;
        var start = new CyclicBarrier(threads);
        var results = new ArrayList<Future<Float>>();
        try (var pool = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < threads; i++) {
                results.add(pool.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return proxy.half(4f);
                }));
            }
            for (var result : results) {
                assertEquals(2f, result.get().floatValue());
            }
        }
        assertEquals(1, library.bindCount.get());
    }

    private static class CountingLibrary extends NativeLibrary {
        private final AtomicInteger bindCount = new AtomicInteger();

        CountingLibrary(Path path) {
            super(path);
        }

        @Override
        public MethodHandle bind(String name, FunctionDescriptor descriptor) {
            bindCount.incrementAndGet();
            return super.bind(name, descriptor);
        }

        ExampleLibrary createProxy() {
            return (ExampleLibrary) Proxy.newProxyInstance(
                    ExampleLibrary.class.getClassLoader(),
                    new Class<?>[]{ExampleLibrary.class},
                    new NativeInvocationHandler(this));
        }
    }
}
