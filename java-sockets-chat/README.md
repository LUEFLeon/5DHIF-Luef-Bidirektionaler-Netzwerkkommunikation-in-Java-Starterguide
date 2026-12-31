# Java sockets chat

This is path A from the guide: a small line-framed chat server using Java's `ServerSocket` and `Socket` APIs. It accepts multiple local clients, uses one Java 21 virtual thread per connection, and broadcasts received lines back to every connected client.

## Run

Use JDK 21 or newer. In one terminal, start the server:

```powershell
mvn compile exec:java "-Dexec.mainClass=at.spengergasse.hif.sockets.SocketChatServer"
```

In two more terminals, start a client in each:

```powershell
mvn compile exec:java "-Dexec.mainClass=at.spengergasse.hif.sockets.SocketChatClient"
```

The first line entered by each client is its display name; subsequent lines are chat messages. The server and clients log sent and received text. Enter end-of-file to leave the chat.

The service binds only to `127.0.0.1:25566`; it is a learning example, not a public chat service. Newline is the message delimiter, illustrating the importance of framing and maximum message lengths.
