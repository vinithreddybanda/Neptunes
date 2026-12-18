# Third-party notices

Neptunes is distributed under GNU GPL version 3.

## Source projects reviewed for backend integration

- https://github.com/maxrave-dev/SimpMusic — reviewed as an implementation reference; no source files copied in this commit.
- https://github.com/MetrolistGroup/Metrolist — reviewed as an implementation reference; no source files copied in this commit.
- https://github.com/yuuichi-s/AsterTune — the downloader/signature bridge in `core/innertube/.../NewPipeStreamUrlResolver.kt` is adapted from its GPL-3.0 InnerTube/NewPipe bridge: https://github.com/yuuichi-s/AsterTune/blob/dev/innertube/src/main/java/com/zionhuang/innertube/NewPipe.kt. The implementation is adapted to Neptunes' namespace and retains the upstream project's GPL-3.0 licensing.

## Third-party libraries and services

- NewPipeExtractor: https://github.com/TeamNewPipe/NewPipeExtractor — GPL-3.0.
- Ktor, OkHttp, Kotlinx Serialization, AndroidX Room, and AndroidX Media3 retain their respective upstream licenses. Keep the generated dependency-license inventory current before publishing release binaries.
- LRCLIB, the Better Lyrics API, song.link, and SponsorBlock are remote services. Respect each service's API terms, rate limits, and attribution requirements.
