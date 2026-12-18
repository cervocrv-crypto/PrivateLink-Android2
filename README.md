# Private Link — Android prototype 0.2.0

## This iteration adds
- Dark Android interface (Kotlin + Jetpack Compose).
- Individual/group and audio/video invitation choices.
- Cryptographically random 96-bit invitation token.
- QR invitation payload with version, mode and room type.
- In-app QR scanning using ZXing Android Embedded.
- Validation of scanned Private Link QR payloads.
- Android `FLAG_SECURE` for the app window.
- No user-account flow.

## Important status
This is still an early prototype, not a calling application. Scanning a QR code currently validates and displays the invitation metadata; it does not connect devices or transmit audio/video. No APK has been built or device-tested in this environment.

## Serverless Internet constraint
A QR-only, no-server global WebRTC setup needs a return exchange: the host must send an SDP offer, the guest must return an SDP answer, and ICE candidates must be exchanged. A practical QR-only flow therefore needs at least a multi-step or chunked QR exchange. Without STUN, only host candidates are available and usually cannot cross mobile carrier NAT/CGNAT. STUN can help discover public mappings but is still an external network service; TURN relays media and violates the strict no-relay requirement. The app must never imply that global direct connectivity is guaranteed.

## Group-call constraint
A phone acting as a mesh host cannot realistically distribute 99 simultaneous audio/video streams. 100 participants remains a design target, not a supported feature. The first real calling milestone should be a two-device audio-only direct connection, tested on public IPv4/reachable networks, then video, then group experiments.

## Build
Open the `PrivateLink` folder in Android Studio with JDK 17 and Android SDK 35. Allow Gradle sync, then use **Build > Build APK(s)**. This environment does not include Gradle or Android SDK, so compilation and APK generation have not been verified here.
