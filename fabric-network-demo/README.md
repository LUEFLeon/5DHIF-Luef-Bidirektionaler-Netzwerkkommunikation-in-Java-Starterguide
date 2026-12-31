# Fabric custom-payload example

This is path C from the starter guide: a small Fabric mod that demonstrates a two-way message exchange between a Minecraft Java Edition client and server. It targets Minecraft **1.21.11**, Fabric Loader **0.20.1**, Fabric API **0.141.7+1.21.11**, and Java **21 or newer**.

The demo does not open a separate socket or implement Minecraft's low-level packet framing. Fabric sends the mod's custom payload through Minecraft's existing play connection. Minecraft and Fabric handle the connection and encoding; this project defines the payload data and what each side does with it.

## What happens when you use it?

1. Join a world and enter `/networkdemo ping` in chat.
2. The client-side command creates a `DemoRequestPayload` containing `hello from the client`, then sends it to the server.
3. The server receives the payload, checks that its message is no longer than 64 characters, and logs the sender and text.
4. The server creates a `DemoReplyPayload` with `Server received: hello from the client` and sends it back to that player.
5. The client receives the reply, logs it, and displays it in chat.

Expected chat messages:

```text
[Client sent] hello from the client
[Server reply] Server received: hello from the client
```

The `[CLIENT][SEND]`, `[SERVER][RECV]`, `[SERVER][SEND]`, and `[CLIENT][RECV]` log entries let you follow the same exchange in the Minecraft log.

## How is the example organized?

* `NetworkingDemo.java` is the common mod initializer. It registers the client-to-server and server-to-client payload types, handles requests on the server, validates them, and sends replies.
* `NetworkingDemoClient.java` is the client initializer. It registers the `/networkdemo ping` client command and the reply receiver. The receiver schedules the chat update on Minecraft's client thread.
* `payload/DemoRequestPayload.java` and `payload/DemoReplyPayload.java` define the two message types. Each has an identifier and a codec that tells Fabric how to encode and decode its string.
* `fabric.mod.json` declares the common and client entry points and the Minecraft/Fabric dependencies.

In singleplayer, Minecraft still runs an *integrated logical server*. The request and reply cross the same logical client/server boundary, even though both run inside one game process. For multiplayer on a dedicated server, the mod must be installed on both the client and server.

## Requirements

* JDK 21 or newer
* Internet access for the first Gradle build to download Gradle, Minecraft, and Fabric dependencies
* For the in-game check: Minecraft Java Edition 1.21.11

The Gradle wrapper pins Gradle **9.9.4**, so a separate system Gradle installation is not needed.

## Build and run the development client

Open PowerShell in this directory (`fabric-network-demo/`) and build the mod:

```powershell
.\gradlew.bat build
```

The distributable mod JAR is created under `build/libs/`. To launch a disposable development copy of Minecraft with the mod loaded:

```powershell
.\gradlew.bat runClient
```

In the launched game:

1. Create a singleplayer world or join a server that has the mod installed.
2. Open chat, type `/networkdemo ping`, and press Enter.
3. Confirm the two expected messages appear in chat.
4. Check the log for all four client/server send/receive events.

For the Gradle development client, the log is normally `run/logs/latest.log` under this project directory. When using a regular launcher installation, check that Minecraft installation's `logs/latest.log`.

## Use on a dedicated server

Build the mod JAR with `.\gradlew.bat build`, then install that JAR and Fabric API into the `mods` folder for both:

* The Minecraft 1.21.11 client that will send the request.
* The Minecraft 1.21.11 dedicated server that will receive and answer it.

Start the server and connect with the Fabric client. In a world, run `/networkdemo ping`. The server log should show `[SERVER][RECV]` and `[SERVER][SEND]`; the client log should show `[CLIENT][SEND]` and `[CLIENT][RECV]`.

## Troubleshooting and scope

* *Unknown command*: confirm the Fabric mod loaded on the client and check its `latest.log` for initialization errors.
* *This server does not support the networking demo*: the connected server has not registered this payload. Install the matching mod on the server too.
* *No reply*: verify the server log shows it received the request, and that both sides use Minecraft 1.21.11 and the matching Fabric API.

This is a teaching example, not an authorization or gameplay system. It only checks the request's length, sends a fixed demonstration reply, and does not change the world. For custom payloads that cause gameplay effects, the server must validate the sender, permissions, and requested action before changing server state.
