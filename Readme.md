# Bidirectional network communication in Java

Starter guide for bidirectional Java networking, with a Minecraft Java Edition status-ping example.

## Repository layout

- `asciidoctor-diplomathesis-seed/` - AsciiDoc source and PDF build template.
- `minecraft-status-server/` - local-only Netty status server for the Minecraft status protocol.
- `java-sockets-chat/` - Java sockets chat example (path A).
- `fabric-network-demo/` - Fabric custom-payload example for Minecraft 1.21.11 (path C).

The guide and all three sample projects are in this repository; provide this repository as the side Git repository for the sample code.

## Build the paper PDF

From `asciidoctor-diplomathesis-seed/`, run:

```powershell
.\mvnw.cmd
```

The PDF is generated under `target/asciidoc/pdf/`. Rename the delivered file to `SY2627.5DHIF.Luef.Bidirektionaler-Netzwerkkommunikation.pdf`.

## Run the sample

From `minecraft-status-server/`, run `mvn compile exec:java`. The sample listens only on `127.0.0.1:25565`, responds to Minecraft Java Edition status and ping packets, and intentionally does not implement login or gameplay. See its README for details.

Run its automated protocol test with `mvn test`; it prints the framed handshake, request, response, and ping/pong data it checks.

The sockets chat and Fabric examples have separate READMEs with startup instructions. Together, the examples show paths A, B, and C without merging their different networking layers into one project.
