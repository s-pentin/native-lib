package org.example;

import java.lang.foreign.ValueLayout;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

public enum NativeType {
    INT("int32_t", JAVA_INT),
    LONG("int64_t", JAVA_LONG),
    FLOAT("float", JAVA_FLOAT),
    DOUBLE("double", JAVA_DOUBLE);

    private final String cType;
    private final ValueLayout layout;

    NativeType(String cType, ValueLayout layout) {
        this.cType = cType;
        this.layout = layout;
    }

    public String cType() {
        return cType;
    }

    public ValueLayout layout() {
        return layout;
    }

    public static NativeType fromJavaType(Class<?> type) {
        for (NativeType nativeType : values()) {
            if (nativeType.layout.carrier() == type) {
                return nativeType;
            }
        }
        throw new IllegalArgumentException("Unsupported native value type: " + type.getTypeName());
    }
}
