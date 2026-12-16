package org.example;

import java.lang.reflect.Proxy;
import java.nio.file.Path;

public class NativeLoader {

    public static <T> T load(Path path, Class<T> interfaceType) {
        if (!interfaceType.isInterface()) {
            throw new IllegalArgumentException("Expected an interface: " + interfaceType.getName());
        }

        NativeLibrary library = new NativeLibrary(path);

        return interfaceType.cast(
                Proxy.newProxyInstance(
                        interfaceType.getClassLoader(),
                        new Class<?>[]{interfaceType},
                        new NativeInvocationHandler(library)
                )
        );
    }
}
