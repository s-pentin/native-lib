package org.example;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.reflect.Method;

public final class NativeMethod {

    private final Method method;

    public NativeMethod(Method method) {
        this.method = method;
    }

    public FunctionDescriptor getDescriptor() {
        MemoryLayout[] parameters = getParameterLayouts();
        Class<?> returnType = method.getReturnType();

        if (returnType == void.class) {
            return FunctionDescriptor.ofVoid(parameters);
        }

        return FunctionDescriptor.of(NativeType.fromJavaType(returnType).layout(), parameters);
    }

    private MemoryLayout[] getParameterLayouts() {
        Class<?>[] parameterTypes = method.getParameterTypes();
        MemoryLayout[] layouts = new MemoryLayout[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            layouts[i] = NativeType.fromJavaType(parameterTypes[i]).layout();
        }

        return layouts;
    }

    public String getNativeName() {
        var annotation = method.getAnnotation(NativeName.class);
        return annotation == null ? method.getName() : annotation.value();
    }
}