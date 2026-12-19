# Cicada player

Cicada uses Jetpack Compose for the library, settings and playback panels. The debug launcher also includes Cicada Gallery, which previews artwork, volume, lyrics and track rows using local sample data without a playback session.

## Where to make a change

| Change | Location | Keep stable |
| --- | --- | --- |
| Library tap or play all | core/playback/PlaybackController, PlaybackConnection, QueueStart | Preserve shuffle and repeat on individual taps. Shuffle-all seeks after setting items. |
| Mini player | ui/compose/player/PlayerHost | Collect only while started. The activity owns the Media3 connection. |
| Expanded layout | ui/compose/player/FullPlayer | Check shared controls in portrait and landscape. |
| Artwork | ui/compose/player/ArtworkBackdrop and ui/components/background/BlendArtwork | Avoid duplicate decoding during rapid changes. Keep animation tied to the active panel. |
| Current track and timer | core/playback/SessionDetails | Await replies without blocking. Discard stale sessions. |
| Progress and favorite stars | ui/compose/player and LibraryViewModel | Keep scrubbing separate from the media clock. Rendering a favorite must never write it. |
| Queue | ui/compose/player and ui/components/queue/QueueSnapshot | Map shuffled rows to underlying player indices. Duplicate songs are valid. |
| Lyrics | ui/compose/player and ui/components/lyrics | Keep time selection independent of highlighting, scrolling and gesture handling. |
| Cards and sorting | designsystem/components/cards, ui/compose/library and ui/adapters/LibraryOrder | Preserve native and pinned ordering. |
| Typography, spacing, color, timing | designsystem/foundation, designsystem/motion, designsystem/components/player, res/values and res/values-night | Preserve existing day and night overrides. |

PlayerHost coordinates the mini player, expanded panel and gestures. The library uses LiveData, and the playback connection exposes the Media3 session as a StateFlow. Keep position updates scoped to progress and lyrics, and keep frame-level animation local to the composable that draws it.

## Regression checks

Unit tests cover queue order, selection, library sorting, timestamp boundaries, overlapping voices and progress. The local release entry point is `./build.sh`. The gallery is debug-only.

On a device, compare the same track in both builds with matching system theme, font scale and orientation.

- Start from a song, album and recommendations. Compare play-all, play-next, skip and shuffle.
- Rotate while expanded, drag to collapse, resume from background and restore a shuffled queue.
- Drag the seek bar during playback, pause in a duet, tap a line and rapidly skip tracks with and without lyrics.
- Move and remove duplicate tracks. Toggle the star from both panels and reopen the app.
- Check timer, volume, Bluetooth, notification controls, screen-off playback and process recreation.
- Check image fallback and blur with missing art. Profile frame timing during expansion and check StrictMode logs.
