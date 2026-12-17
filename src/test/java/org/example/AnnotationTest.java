package org.example;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnnotationTest {

    @Test
    void usesNativeNameFromAnnotation() throws NoSuchMethodException {
        Method method = ExampleLibrary.class.getMethod("storeValue", int.class);
        NativeMethod nativeMethod = new NativeMethod(method);

        assertEquals("store_value", nativeMethod.getNativeName());
    }

    @Test
    void usesMethodNameWithoutAnnotation() throws NoSuchMethodException {
        Method method = ExampleLibrary.class.getMethod("identity64", long.class);
        NativeMethod nativeMethod = new NativeMethod(method);

        assertEquals("identity64", nativeMethod.getNativeName());
    }
}
