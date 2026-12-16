# Cicada player

The release UI uses Android Views. The debug launcher also includes Cicada Gallery, a Compose screen that previews real library rows, lyrics, volume and artwork against local sample data. It doesn't need an active playback session.

## Where to make a change

| Change | Location | Keep stable |
| --- | --- | --- |
| Library tap or play all | core/playback/PlaybackController, PlaybackConnection, QueueStart | Preserve shuffle and repeat on individual taps. Shuffle-all seeks after setting items. |
| Mini player | ui/components/PlayerBottomSheet | Collect only while started. The activity owns the Media3 connection. |
| Expanded layout | layout/full_player and layout-land/full_player | Edit shared player_* include files once. Keep parent layout parameters in each orientation. |
| Artwork | ui/components/background/PlayerArtwork, BlendArtwork, BlendView | Avoid duplicate decode during rapid changes. Stop work on detach. |
| Current track and timer | core/playback/SessionDetails | Await replies without blocking. Discard stale sessions. |
| Progress and favorite stars | ui/components/controls and LibraryViewModel | Keep scrubbing separate from the media clock. Rendering a favorite must never write it. |
| Queue | ui/components/queue | Map shuffled rows to underlying player indices. Duplicate songs are valid. |
| Lyrics | ui/components/lyrics | Keep time selection independent of highlighting, scrolling and gesture handling. |
| Cards and sorting | ui/adapters/MediaCardBinding and LibraryOrder | Preserve native and pinned ordering. |
| Typography, spacing, color, timing | values/cicada_design.xml, values/colors.xml, values-night and designsystem/CicadaMotion | Preserve existing day and night overrides. |

FullBottomSheet coordinates the current panels and gestures. The library uses LiveData, the playback connection exposes StateFlow and the expanded view listens to Media3 for timeline changes. The 100 ms position clock updates only progress and lyrics. Keep frame-level animation local to the view.

## Regression checks

Run `python3 tools/check_player_layouts.py` to compare the original XML trees against the shared layouts. This checks the structural refactor against commit 22b64a8e622f. Change the reference when intentionally redesigning. The comparison does not render pixels.

Unit tests cover queue order, selection, library sorting, timestamp boundaries, overlapping voices and progress. The local release entry point is `./build.sh`. The gallery is debug-only.

On a device, compare the same track in both builds with matching system theme, font scale and orientation.

- Start from a song, album and recommendations. Compare play-all, play-next, skip and shuffle.
- Rotate while expanded, drag to collapse, resume from background and restore a shuffled queue.
- Drag the seek bar during playback, pause in a duet, tap a line and rapidly skip tracks with and without lyrics.
- Move and remove duplicate tracks. Toggle the star from both panels and reopen the app.
- Check timer, volume, Bluetooth, notification controls, screen-off playback and process recreation.
- Check image fallback and blur with missing art. Profile frame timing during expansion and check StrictMode logs.
