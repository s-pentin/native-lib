package org.example;

import org.junit.jupiter.api.Test;

import java.lang.foreign.FunctionDescriptor;

import static java.lang.foreign.ValueLayout.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class NativeMethodTest {
    @Test
    void preservesParameterOrderAndReturnType() throws NoSuchMethodException {
        var method = ExampleLibrary.class.getMethod("calculate", int.class, double.class, float.class);
        assertEquals(FunctionDescriptor.of(JAVA_DOUBLE, JAVA_INT, JAVA_DOUBLE, JAVA_FLOAT),
                new NativeMethod(method).getDescriptor());
    }

    @Test
    void describesVoidReturn() throws NoSuchMethodException {
        var method = ExampleLibrary.class.getMethod("storeValue", int.class);
        assertEquals(FunctionDescriptor.ofVoid(JAVA_INT), new NativeMethod(method).getDescriptor());
    }

    @Test
    void describesFunctionWithoutArguments() throws NoSuchMethodException {
        var method = ExampleLibrary.class.getMethod("readValue");
        assertEquals(FunctionDescriptor.of(JAVA_INT), new NativeMethod(method).getDescriptor());
    }
}
