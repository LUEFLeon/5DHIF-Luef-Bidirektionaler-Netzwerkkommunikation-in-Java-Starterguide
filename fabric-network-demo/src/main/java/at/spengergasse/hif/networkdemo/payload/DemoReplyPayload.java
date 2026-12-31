package at.spengergasse.hif.networkdemo.payload;

import at.spengergasse.hif.networkdemo.NetworkingDemo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DemoReplyPayload(String message) implements CustomPacketPayload {
    public static final Type<DemoReplyPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(NetworkingDemo.MOD_ID, "demo_reply"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DemoReplyPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            DemoReplyPayload::message,
            DemoReplyPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
