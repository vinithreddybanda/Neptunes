# Third-party notices

Neptunes is distributed under GNU GPL version 3.

## Source projects reviewed for backend integration

- https://github.com/maxrave-dev/SimpMusic — GPL-3.0. Reviewed for repository boundaries, typed search parsers, feature-specific catalog repositories, and browse/search data flows. Neptunes' current catalog parser is independently implemented.
- https://github.com/MetrolistGroup/Metrolist — reviewed as an implementation reference; no source files copied in this commit.
- https://github.com/vivizzz007/vivi-music — GPL-3.0. Reviewed for InnerTube client profiles, visitor-data/session handling, retry behavior, home shelves, search summaries, and catalog page parsing. Neptunes' transport and parser are adapted independently under the repository's GPL-3.0 license.
- https://github.com/Ngoni-Sama/Convx — GPL-3.0. Reviewed for explicit InnerTube repository operations, typed result mapping, request fallback, and transient-failure handling. Neptunes' implementation is adapted independently under the repository's GPL-3.0 license.
- https://github.com/yuuichi-s/AsterTune — the downloader/signature bridge in `core/innertube/.../NewPipeStreamUrlResolver.kt` is adapted from its GPL-3.0 InnerTube/NewPipe bridge: https://github.com/yuuichi-s/AsterTune/blob/dev/innertube/src/main/java/com/zionhuang/innertube/NewPipe.kt. The implementation is adapted to Neptunes' namespace and retains the upstream project's GPL-3.0 licensing.

## Application dependencies added for the UI

- Coil 3 (Compose image loading and OkHttp networking): https://github.com/coil-kt/coil — Apache-2.0.

## Third-party libraries and services

- NewPipeExtractor: https://github.com/TeamNewPipe/NewPipeExtractor — GPL-3.0.
- Ktor, OkHttp, Kotlinx Serialization, AndroidX Room, and AndroidX Media3 retain their respective upstream licenses. Keep the generated dependency-license inventory current before publishing release binaries.
- LRCLIB, the Better Lyrics API, song.link, and SponsorBlock are remote services. Respect each service's API terms, rate limits, and attribution requirements.
