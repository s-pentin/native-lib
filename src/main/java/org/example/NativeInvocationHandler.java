package org.example;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class NativeInvocationHandler implements InvocationHandler {

    private final NativeLibrary library;
    private final Map<Method, MethodHandle> cache = new ConcurrentHashMap<>();

    public NativeInvocationHandler(NativeLibrary library) {
        this.library = library;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return handleObjectMethod(proxy, method, args);
        }

        MethodHandle handle = cache.computeIfAbsent(method, this::bind);

        return handle.invokeWithArguments(args == null ? new Object[0] : args);
    }

    private MethodHandle bind(Method method) {
        NativeMethod nativeMethod = new NativeMethod(method);

        return library.bind(
                nativeMethod.getNativeName(),
                nativeMethod.getDescriptor()
        );
    }

    private Object handleObjectMethod(Object proxy, Method method, Object[] args) {
        return switch (method.getName()) {
            case "toString" -> "NativeProxy[" + proxy.getClass().getInterfaces()[0].getName() + "]";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == args[0];
            default -> throw new UnsupportedOperationException(method.getName());
        };
    }
}
