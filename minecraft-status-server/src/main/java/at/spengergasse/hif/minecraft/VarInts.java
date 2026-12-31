package at.spengergasse.hif.minecraft;

import io.netty.buffer.ByteBuf;

final class VarInts {
    private VarInts() {
    }

    static int read(ByteBuf input) {
        int value = 0;
        int position = 0;
        byte current;
        do {
            if (!input.isReadable()) {
                throw new IllegalArgumentException("Incomplete VarInt");
            }
            current = input.readByte();
            value |= (current & 0x7F) << position;
            position += 7;
            if ((current & 0x80) == 0) {
                return value;
            }
            if (position >= 35) {
                throw new IllegalArgumentException("VarInt is longer than five bytes");
            }
        } while (true);
    }

    static void write(ByteBuf output, int value) {
        do {
            int current = value & 0x7F;
            value >>>= 7;
            if (value != 0) {
                current |= 0x80;
            }
            output.writeByte(current);
        } while (value != 0);
    }
}
