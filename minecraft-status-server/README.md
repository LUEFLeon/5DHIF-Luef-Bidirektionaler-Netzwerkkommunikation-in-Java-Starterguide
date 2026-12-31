# Minecraft status-ping server

A small Java/Netty example of Minecraft Java Edition's server-list status exchange. It implements handshake-to-status, status request/response, and ping/pong only. It is not a playable Minecraft server.

## Requirements

- JDK 21 or newer
- Maven 3.8+
- Minecraft Java Edition client version matching the sample's advertised version (1.21.4 / protocol 769)

## Run

```powershell
mvn compile exec:java
```

The server binds to `127.0.0.1:25565`, so it is reachable only from the same computer. Add `localhost` to the multiplayer server list to request status. The sample does not accept a login.

## Structure

- `MinecraftStatusServer` starts the Netty listener and configures each channel.
- `VarIntFrameDecoder` buffers TCP bytes until a complete Minecraft packet is available.
- `VarIntFrameEncoder` writes the packet length prefix.
- `StatusHandler` processes the handshake, status request, and ping.

This teaching example has no authentication, encryption, compression, login, or play support. Keep it local and use an established server implementation for an actual game server.
