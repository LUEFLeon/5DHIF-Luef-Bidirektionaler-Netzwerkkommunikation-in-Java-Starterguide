package at.spengergasse.hif.minecraft;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatusProtocolTest {
    @Test
    void answersStatusRequestAndEchoesPingTimestamp() {
        EmbeddedChannel server = new EmbeddedChannel(
                new VarIntFrameDecoder(),
                new VarIntFrameEncoder(),
                new StatusHandler());

        ByteBuf handshake = Unpooled.buffer();
        VarInts.write(handshake, 0x00);
        VarInts.write(handshake, 769);
        writeString(handshake, "localhost");
        handshake.writeShort(25565);
        VarInts.write(handshake, 1);
        ByteBuf statusRequest = Unpooled.buffer();
        VarInts.write(statusRequest, 0x00);

        ByteBuf clientBytes = Unpooled.buffer();
        writeFrame(clientBytes, handshake);
        writeFrame(clientBytes, statusRequest);
        System.out.printf("[TEST][SEND] handshake + status request bytes=%s%n",
                ByteBufUtil.hexDump(clientBytes, clientBytes.readerIndex(), clientBytes.readableBytes()));
        server.writeInbound(clientBytes);

        ByteBuf statusResponse = server.readOutbound();
        assertTrue(statusResponse.isReadable());
        System.out.printf("[TEST][RECV] status response bytes=%s%n",
                ByteBufUtil.hexDump(statusResponse, statusResponse.readerIndex(), statusResponse.readableBytes()));
        ByteBuf statusBody = readFrameBody(statusResponse);
        assertEquals(0x00, VarInts.read(statusBody));
        int jsonLength = VarInts.read(statusBody);
        byte[] json = new byte[jsonLength];
        statusBody.readBytes(json);
        String statusJson = new String(json, StandardCharsets.UTF_8);
        assertTrue(statusJson.contains("\"name\":\"1.21.4\""));
        assertTrue(statusJson.contains("\"protocol\":769"));
        assertEquals(0, statusBody.readableBytes());
        statusResponse.release();

        long timestamp = 1_735_689_600_123L;
        ByteBuf ping = Unpooled.buffer();
        VarInts.write(ping, 0x01);
        ping.writeLong(timestamp);
        ByteBuf pingBytes = Unpooled.buffer();
        writeFrame(pingBytes, ping);
        System.out.printf("[TEST][SEND] ping timestamp=%d bytes=%s%n", timestamp,
                ByteBufUtil.hexDump(pingBytes, pingBytes.readerIndex(), pingBytes.readableBytes()));
        server.writeInbound(pingBytes);

        ByteBuf pongResponse = server.readOutbound();
        assertTrue(pongResponse.isReadable());
        System.out.printf("[TEST][RECV] pong bytes=%s%n",
                ByteBufUtil.hexDump(pongResponse, pongResponse.readerIndex(), pongResponse.readableBytes()));
        ByteBuf pongBody = readFrameBody(pongResponse);
        assertEquals(0x01, VarInts.read(pongBody));
        assertEquals(timestamp, pongBody.readLong());
        assertEquals(0, pongBody.readableBytes());
        pongResponse.release();
        server.finishAndReleaseAll();
    }

    private static void writeString(ByteBuf output, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        VarInts.write(output, bytes.length);
        output.writeBytes(bytes);
    }

    private static void writeFrame(ByteBuf output, ByteBuf packet) {
        VarInts.write(output, packet.readableBytes());
        output.writeBytes(packet);
        packet.release();
    }

    private static ByteBuf readFrameBody(ByteBuf frame) {
        int length = VarInts.read(frame);
        assertEquals(length, frame.readableBytes());
        return frame;
    }
}
