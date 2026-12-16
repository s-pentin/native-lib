package org.example;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.nio.file.Path;

public class NativeLibrary {

    private final SymbolLookup library;
    private final Linker linker;

    public NativeLibrary(Path path) {
        Arena arena = Arena.ofAuto();
        try {
            this.library = SymbolLookup.libraryLookup(path.toAbsolutePath().toString(), arena);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Failed to load native library: " + path, e);
        }
        this.linker = Linker.nativeLinker();
    }

    public MethodHandle bind(String name, FunctionDescriptor descriptor) {
        MemorySegment address = library.find(name)
                .orElseThrow(() -> new IllegalArgumentException("Native function not found: " + name));

        return linker.downcallHandle(address, descriptor);
    }
}
