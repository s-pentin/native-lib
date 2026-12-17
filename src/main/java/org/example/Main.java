package org.example;

import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        Path path = Path.of(System.getProperty("example.library"));
        ExampleLibrary library = NativeLoader.load(path, ExampleLibrary.class);

        double result = library.calculate(2, 3.5, 4.0f);
        System.out.println("calculate(2, 3.5, 4.0f) = " + result);

        long identity64 = library.identity64(3L);
        System.out.println("identity64(3L) = " + identity64);

        float half = library.half(-2.5f);
        System.out.println("half(-2.5f) = " + half);

        library.storeValue(42);
        System.out.println("storeValue(42)");

        int stored = library.readValue();
        System.out.println("readValue() = " + stored);
    }
}
