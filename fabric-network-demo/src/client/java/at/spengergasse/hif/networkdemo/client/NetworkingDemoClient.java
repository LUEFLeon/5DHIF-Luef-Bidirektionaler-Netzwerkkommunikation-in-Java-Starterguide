package at.spengergasse.hif.networkdemo.client;

import at.spengergasse.hif.networkdemo.NetworkingDemo;
import at.spengergasse.hif.networkdemo.payload.DemoReplyPayload;
import at.spengergasse.hif.networkdemo.payload.DemoRequestPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.chat.Component;

public final class NetworkingDemoClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(DemoReplyPayload.TYPE, (payload, context) -> {
            NetworkingDemo.LOGGER.info("[CLIENT][RECV] payload={}", payload.message());
            context.client().execute(() -> {
                if (context.client().player != null) {
                    context.client().player.displayClientMessage(
                            Component.literal("[Server reply] " + payload.message()), false);
                }
            });
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("networkdemo")
                        .then(ClientCommandManager.literal("ping").executes(context -> {
                            if (!ClientPlayNetworking.canSend(DemoRequestPayload.TYPE)) {
                                context.getSource().sendFeedback(
                                        Component.literal("This server does not support the networking demo."));
                                return 0;
                            }
                            DemoRequestPayload request = new DemoRequestPayload("hello from the client");
                            ClientPlayNetworking.send(request);
                            NetworkingDemo.LOGGER.info("[CLIENT][SEND] payload={}", request.message());
                            context.getSource().sendFeedback(
                                    Component.literal("[Client sent] " + request.message()));
                            return 1;
                        }))));
    }
}
