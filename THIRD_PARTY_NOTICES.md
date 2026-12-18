# Third-party notices

Neptunes is distributed under GNU GPL version 3.

## Source projects reviewed for backend integration

- https://github.com/maxrave-dev/SimpMusic — reviewed as an implementation reference for Home/Search/Library information architecture and YouTube Music data flows. No SimpMusic source files are copied into the UI implementation; the Neptunes UI and InnerTube repository adapter are independently implemented.
- https://github.com/MetrolistGroup/Metrolist — reviewed as an implementation reference; no source files copied in this commit.
- https://github.com/yuuichi-s/AsterTune — the downloader/signature bridge in `core/innertube/.../NewPipeStreamUrlResolver.kt` is adapted from its GPL-3.0 InnerTube/NewPipe bridge: https://github.com/yuuichi-s/AsterTune/blob/dev/innertube/src/main/java/com/zionhuang/innertube/NewPipe.kt. The implementation is adapted to Neptunes' namespace and retains the upstream project's GPL-3.0 licensing.

## Application dependencies added for the UI

- Coil 3 (Compose image loading and OkHttp networking): https://github.com/coil-kt/coil — Apache-2.0.

## Third-party libraries and services

- NewPipeExtractor: https://github.com/TeamNewPipe/NewPipeExtractor — GPL-3.0.
- Ktor, OkHttp, Kotlinx Serialization, AndroidX Room, and AndroidX Media3 retain their respective upstream licenses. Keep the generated dependency-license inventory current before publishing release binaries.
- LRCLIB, the Better Lyrics API, song.link, and SponsorBlock are remote services. Respect each service's API terms, rate limits, and attribution requirements.
