# Changelog

## 2.0.0

Clients and servers must both update.

### Breaking changes

- The base package is now `fr.nathanaelle2611.modularvoicechat`. Addons must update their imports.
- `VoiceServer.CONNECTIONS_MAP` is no longer public. Use `getConnectedPlayers()` and `getPlayerConnection(player)`.
- The voice handshake needs a token, so 1.x clients cannot join a 2.x voice server.

### Security

- Anyone who could reach the voice port could speak as any online player by sending their name. The server now gives each player a random token through the Minecraft connection and rejects voice clients without it.
- Names received from unauthenticated connections are no longer written to the logs.
- Each connection allocated 20 MB of buffers, before any authentication. It now allocates 72 KB.

### Fixes

- Global mode: players heard their own voice back.
- Proximity mode: players in another dimension at the same coordinates heard each other.
- The end of speech was never sent to the server.
- The bitrate from the client config was ignored.
- Volumes above 100 % wrapped around into noise instead of clipping.
- When no audio output line could be opened, the thread of each speaker heard spun on a CPU core.
- The voice server's connection table was changed from two threads without a lock, and any exception while handling a packet stopped voice for every player.
- KryoNet threads were never stopped, on the client or the server. The reconnect task could die silently.
- "Not connected to vocal-server" stayed on screen in single player and on servers without the mod.
- Settings screen: the device tooltips were swapped, button ids were duplicated, and the screen was drawn twice.
- An invalid JSON config was silently replaced by the defaults. It is now kept as `<name>.broken`.
- Unmuting a player could leave a duplicate entry in the muted list.

### Build

- Gradle 9.1 and Unimined instead of ForgeGradle 2.
- Kryo, KryoNet and their dependencies are relocated inside the jar, so they cannot conflict with another mod's copy.
- The licenses of the bundled libraries ship with the jar.
