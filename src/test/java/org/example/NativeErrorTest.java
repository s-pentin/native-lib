package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class NativeErrorTest {
    private final Path path = Path.of(System.getProperty("example.library"));

    interface InvalidLibrary {
        @NativeName("absent_function")
        int missing();

        int unsupportedArgument(boolean value);

        boolean unsupportedResult();
    }

    @Test
    void rejectsConcreteClass() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> NativeLoader.load(path, String.class));
        assertTrue(error.getMessage().contains("interface"));
    }

    @Test
    void reportsMissingLibrary(@TempDir Path directory) {
        assertLoadFailure(directory.resolve("missing"));
    }

    @Test
    void reportsInvalidLibrary(@TempDir Path directory) throws IOException {
        assertLoadFailure(Files.writeString(directory.resolve("invalid"), "plain text"));
    }

    private void assertLoadFailure(Path file) {
        var error = assertThrows(IllegalArgumentException.class,
                () -> NativeLoader.load(file, ExampleLibrary.class));
        assertTrue(error.getMessage().contains(file.toString()));
        assertNotNull(error.getCause());
    }

    @Test
    void reportsMissingNativeNameOnInvocation() {
        var library = NativeLoader.load(path, InvalidLibrary.class);
        var error = assertThrows(IllegalArgumentException.class, library::missing);
        assertTrue(error.getMessage().contains("absent_function"));
    }

    @Test
    void rejectsUnsupportedParameter() {
        var library = NativeLoader.load(path, InvalidLibrary.class);
        var error = assertThrows(IllegalArgumentException.class,
                () -> library.unsupportedArgument(true));
        assertTrue(error.getMessage().contains("boolean"));
    }

    @Test
    void rejectsUnsupportedReturnType() {
        var library = NativeLoader.load(path, InvalidLibrary.class);
        var error = assertThrows(IllegalArgumentException.class, library::unsupportedResult);
        assertTrue(error.getMessage().contains("boolean"));
    }
}
