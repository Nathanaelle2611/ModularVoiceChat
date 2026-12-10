# ModularVoiceChat

Proximity voice chat for Minecraft Forge 1.12.2. Players hold a key to talk and hear each other according to distance, placed left or right in stereo. Audio is encoded with Opus and travels over UDP to a voice server that runs inside the Minecraft server. Addons change who hears whom, and how, through Forge events.

Download: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/modularvoicechat). Questions and help: [Discord](https://discord.gg/kSu7eFE).

## Features

- Proximity or global voice, chosen in the server config. With proximity, the volume fades with distance.
- Push-to-talk (`V` by default) or toggle-to-talk.
- A settings screen, bound to a key: microphone and output device, volumes up to 150 %, stereo, and an audio test that plays your microphone back to you.
- `/voicemute <mute|unmute|list> [player]` for operators, and `/localvoicemute` to mute someone for yourself only.
- An optional microphone icon above the players who are speaking.

## How it works

```mermaid
sequenceDiagram
    participant C as Client
    participant M as Minecraft server
    participant V as Voice server (same process)
    C->>M: joins
    M->>C: voice address and port, session token (Forge packet)
    C->>V: connects (TCP), then hello with name and token (UDP)
    V->>C: accepted
    loop while the talk key is held
        C->>V: Opus frame, every 20 ms (UDP)
        Note over V: VoiceDispatchEvent, then the dispatcher<br/>picks the hearers and a volume for each
        V->>C: frame and volume, to each hearer (UDP)
    end
```

The voice server listens on a single port, 7656 by default, for both TCP and UDP. When a player joins, the Minecraft server hands them a random token over the Minecraft connection. The voice server only accepts a client that presents the token of the player it claims to be, and revokes the token when the player leaves. This keeps anyone who can reach the voice port from speaking as someone else. Voice packets themselves are not encrypted.

On the client, the microphone is recorded in 20 ms frames and encoded with Opus. Each speaker is decoded on a thread of its own and played on an audio line of its own, which closes after 30 seconds of silence.

## Server setup

The voice server only runs on dedicated servers. Open the voice port for TCP and UDP, then edit `config/ModularVoiceChat/ServerConfig.cfg` if needed:

| Option | Default | |
|---|---|---|
| `port` | `7656` | TCP and UDP |
| `dispatchType` | `distanced` | `distanced` for proximity, `global` for everyone |
| `maxDistance` | `15` | in blocks, with `distanced` |
| `fadeOut` | `true` | lower the volume with distance, with `distanced` |
| `showWhoSpeak` | `false` | microphone icon above speaking players |
| `forcedHostname` | empty | address clients connect to for voice; empty means the one they joined with |

Clients and the server must run the same major version.

## Writing an addon

Add the mod jar to your compile classpath and subscribe to its events on `MinecraftForge.EVENT_BUS`.

| Event | Side | Posted | Lets you |
|---|---|---|---|
| `VoiceServerStartEvent` | server | when the voice server starts | replace the dispatcher with your own `IVoiceDispatcher` |
| `VoiceDispatchEvent` | server | before each frame is forwarded | add hearers with `dispatchTo(...)`, or cancel the dispatcher and choose them all yourself |
| `HearDistanceEvent` | server | for each speaker and hearer pair, with `distanced` | change the distance at which this hearer hears this speaker |
| `VoiceKeyEvent` | client | every tick | cancel the talk key, or switch between push and toggle |
| `StartVoiceRecordEvent`, `StopVoiceRecordEvent` | client | when the player starts or stops talking | react to it |
| `VoiceRecordedEvent` | client | for each recorded frame, before encoding | cancel it or change the samples |
| `VoicePlayEvent` | client | for each received frame, before playback | cancel it, change the samples or the volume |

`VoiceProperties` carries integers and booleans from the server dispatch to the client's `VoicePlayEvent`, for instance to muffle a voice heard through a wall.

The server events come from the voice server's network thread, and `VoiceRecordedEvent` and `VoicePlayEvent` from audio threads. Read what you need from them, but schedule any change to the world on the game thread.

Sneaking players whisper:

```java
@Mod.EventBusSubscriber
public class Whisper
{
    @SubscribeEvent
    public static void onHearDistance(HearDistanceEvent event)
    {
        if (event.getSpeaker().isSneaking())
        {
            event.setDistance(event.getDistance() / 2);
        }
    }
}
```

### Upgrading from 1.x

- The base package is now `fr.nathanaelle2611.modularvoicechat`: update your imports.
- `VoiceServer.CONNECTIONS_MAP` is gone. Use `getConnectedPlayers()` and `getPlayerConnection(player)`.
- The handshake now needs a token, so 1.x clients cannot join a 2.x voice server.

## Building

Gradle needs Java 17 or later to run, and a JDK 8 installed to compile the mod.

```
./gradlew build
```

The jar to install is `build/libs/ModularVoiceChat-<version>.jar`. The `-all` jar next to it keeps development names and only works in a development environment.

## License

ModularVoiceChat is released under the [Apache License 2.0](LICENSE). Part of the audio code comes from [U-Team's Voice-Chat](https://github.com/MC-U-Team/Voice-Chat), under the same license. The release jar bundles libraries under the BSD, Apache 2.0 and LGPL 3.0 licenses: [NOTICE](NOTICE) lists them, and their texts are in [licenses](licenses).
