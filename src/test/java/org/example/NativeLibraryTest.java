package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NativeLibraryTest {
    interface SystemLibrary {
        int abs(int value);

        @NativeName("getpid")
        int getProcessId();
    }

    @Test
    @EnabledOnOs({OS.MAC, OS.LINUX})
    void callsSystemAndExampleLibrariesInterleaved() {
        var system = NativeLoader.load(systemLibraryPath(), SystemLibrary.class);
        var example = NativeLoader.load(Path.of(System.getProperty("example.library")), ExampleLibrary.class);

        assertEquals(42, system.abs(-42));
        assertEquals(16.0, example.calculate(2, 3.5, 4f));
        assertEquals(ProcessHandle.current().pid(), system.getProcessId());
        assertEquals(-1.25f, example.half(-2.5f));
        assertEquals(7, system.abs(-7));
    }

    private Path systemLibraryPath() {
        if (System.getProperty("os.name").startsWith("Mac")) {
            return Path.of("/usr/lib/libSystem.B.dylib");
        }
        return Stream.of("/lib/x86_64-linux-gnu", "/lib/aarch64-linux-gnu", "/lib64", "/lib", "/usr/lib")
                .map(directory -> Path.of(directory, "libc.so.6"))
                .filter(Files::isRegularFile)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Cannot locate libc.so.6"));
    }
}
