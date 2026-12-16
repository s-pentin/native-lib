package org.example;

import org.junit.jupiter.api.Test;

import java.lang.foreign.ValueLayout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NativeTypeTest {
    @Test
    void mapsPrimitiveTypesToNativeLayouts() {
        checkMapping(int.class, "int32_t", ValueLayout.JAVA_INT);
        checkMapping(long.class, "int64_t", ValueLayout.JAVA_LONG);
        checkMapping(float.class, "float", ValueLayout.JAVA_FLOAT);
        checkMapping(double.class, "double", ValueLayout.JAVA_DOUBLE);
    }

    private void checkMapping(Class<?> type, String cType, ValueLayout layout) {
        NativeType nativeType = NativeType.fromJavaType(type);
        assertEquals(cType, nativeType.cType());
        assertEquals(layout, nativeType.layout());
    }

    @Test
    void rejectsUnsupportedValueTypes() {
        for (Class<?> type : new Class<?>[]{void.class, boolean.class, Integer.class}) {
            var error = assertThrows(IllegalArgumentException.class, () -> NativeType.fromJavaType(type));
            assertTrue(error.getMessage().contains(type.getTypeName()));
        }
    }
}
