package at.spengergasse.hif.networkdemo;

import at.spengergasse.hif.networkdemo.payload.DemoReplyPayload;
import at.spengergasse.hif.networkdemo.payload.DemoRequestPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NetworkingDemo implements ModInitializer {
    public static final String MOD_ID = "networking_demo";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final int MAX_MESSAGE_LENGTH = 64;

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(DemoRequestPayload.TYPE, DemoRequestPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(DemoReplyPayload.TYPE, DemoReplyPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(DemoRequestPayload.TYPE, (payload, context) -> {
            String message = payload.message();
            if (message.length() > MAX_MESSAGE_LENGTH) {
                LOGGER.warn("[SERVER][REJECT] oversized request from {}", context.player().getName().getString());
                return;
            }

            String playerName = context.player().getName().getString();
            LOGGER.info("[SERVER][RECV] player={} payload={}", playerName, message);
            DemoReplyPayload reply = new DemoReplyPayload("Server received: " + message);
            ServerPlayNetworking.send(context.player(), reply);
            LOGGER.info("[SERVER][SEND] player={} payload={}", playerName, reply.message());
        });
    }
}
