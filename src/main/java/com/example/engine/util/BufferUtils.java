package com.example.engine.util;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class BufferUtils {

    private BufferUtils() {
    }

    public static ByteBuffer directByteBuffer(int bytes) {
        return ByteBuffer.allocateDirect(bytes).order(ByteOrder.nativeOrder());
    }
}
