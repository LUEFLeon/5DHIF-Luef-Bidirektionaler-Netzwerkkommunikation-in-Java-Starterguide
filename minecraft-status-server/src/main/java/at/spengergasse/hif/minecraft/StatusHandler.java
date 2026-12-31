package at.spengergasse.hif.minecraft;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.nio.charset.StandardCharsets;

final class StatusHandler extends SimpleChannelInboundHandler<ByteBuf> {
    private static final String STATUS_JSON = """
            {"version":{"name":"1.21.4","protocol":769},"players":{"max":20,"online":0},"description":{"text":"Java networking starter example"}}
            """.strip();

    private boolean statusState;

    @Override
    protected void channelRead0(ChannelHandlerContext context, ByteBuf packet) {
        String packetHex = ByteBufUtil.hexDump(packet, packet.readerIndex(), packet.readableBytes());
        int packetId = VarInts.read(packet);
        if (!statusState) {
            handleHandshake(context, packetId, packet, packetHex);
            return;
        }
        if (packetId == 0x00) {
            System.out.printf("[SERVER][RECV] status-request packet=0x00 bytes=%s%n", packetHex);
            sendStatus(context, packet);
        } else if (packetId == 0x01) {
            sendPong(context, packet);
        } else {
            System.out.printf("[SERVER][REJECT] unexpected status packet id=0x%02x%n", packetId);
            context.close();
        }
    }

    private void handleHandshake(ChannelHandlerContext context, int packetId, ByteBuf packet, String packetHex) {
        if (packetId != 0x00) {
            System.out.printf("[SERVER][REJECT] expected handshake, packet id=0x%02x%n", packetId);
            context.close();
            return;
        }

        int protocolVersion = VarInts.read(packet);
        String host = readString(packet);
        if (packet.readableBytes() < Short.BYTES) {
            context.close();
            return;
        }
        int port = packet.readUnsignedShort();
        int nextState = VarInts.read(packet);
        if (packet.isReadable() || nextState != 1) {
            System.out.printf("[SERVER][REJECT] unsupported handshake state=%d bytes=%s%n",
                    nextState, packetHex);
            context.close();
            return;
        }
        System.out.printf("[SERVER][RECV] handshake protocol=%d host=%s port=%d nextState=status bytes=%s%n",
                protocolVersion, host, port, packetHex);
        statusState = true;
    }

    private void sendStatus(ChannelHandlerContext context, ByteBuf packet) {
        if (packet.isReadable()) {
            context.close();
            return;
        }
        byte[] json = STATUS_JSON.getBytes(StandardCharsets.UTF_8);
        ByteBuf response = Unpooled.buffer();
        VarInts.write(response, 0x00);
        VarInts.write(response, json.length);
        response.writeBytes(json);
        System.out.printf("[SERVER][SEND] status-response version=1.21.4 protocol=769 jsonBytes=%d%n",
                json.length);
        context.writeAndFlush(response);
    }

    private void sendPong(ChannelHandlerContext context, ByteBuf packet) {
        if (packet.readableBytes() != Long.BYTES) {
            context.close();
            return;
        }
        long timestamp = packet.readLong();
        ByteBuf response = Unpooled.buffer(1 + Long.BYTES);
        VarInts.write(response, 0x01);
        response.writeLong(timestamp);
        System.out.printf("[SERVER][RECV] ping timestamp=%d%n", timestamp);
        System.out.printf("[SERVER][SEND] pong timestamp=%d%n", timestamp);
        context.writeAndFlush(response);
    }

    private String readString(ByteBuf packet) {
        int length = VarInts.read(packet);
        if (length < 0 || length > 255 || packet.readableBytes() < length) {
            throw new IllegalArgumentException("Invalid handshake address length");
        }
        byte[] bytes = new byte[length];
        packet.readBytes(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext context, Throwable cause) {
        System.err.println("Closing connection after invalid packet: " + cause.getMessage());
        context.close();
    }

    @Override
    public void channelActive(ChannelHandlerContext context) throws Exception {
        System.out.printf("[SERVER][CONNECT] remote=%s%n", context.channel().remoteAddress());
        context.fireChannelActive();
    }

    @Override
    public void channelInactive(ChannelHandlerContext context) throws Exception {
        System.out.printf("[SERVER][DISCONNECT] remote=%s%n", context.channel().remoteAddress());
        context.fireChannelInactive();
    }
}
