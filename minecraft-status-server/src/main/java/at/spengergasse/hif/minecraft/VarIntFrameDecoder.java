package at.spengergasse.hif.minecraft;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.util.List;

final class VarIntFrameDecoder extends ByteToMessageDecoder {
    private static final int MAX_FRAME_LENGTH = 1 << 20;

    @Override
    protected void decode(ChannelHandlerContext context, ByteBuf input, List<Object> output) {
        input.markReaderIndex();
        int frameLength;
        try {
            frameLength = VarInts.read(input);
        } catch (IllegalArgumentException incompleteOrInvalidVarInt) {
            input.resetReaderIndex();
            if (input.readableBytes() >= 5) {
                throw incompleteOrInvalidVarInt;
            }
            return;
        }

        if (frameLength < 1 || frameLength > MAX_FRAME_LENGTH) {
            throw new IllegalArgumentException("Invalid packet length: " + frameLength);
        }
        if (input.readableBytes() < frameLength) {
            input.resetReaderIndex();
            return;
        }
        output.add(input.readRetainedSlice(frameLength));
    }
}
