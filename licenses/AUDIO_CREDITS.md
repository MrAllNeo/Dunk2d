# Audio credits — dunk2d 0.4.0

The game works offline. All audio is bundled; no streaming from external services.

## Basketball field recordings

The following Freesound recordings are offered under **CC0 1.0** by their uploaders. Source URLs, public HQ preview URLs and original downloaded files are retained in `audio-source/foley-sources.json` and `audio-source/`. No claim is made that these recordings were made by this project's author.

| Sound | Creator | Source |
|---|---|---|
| Outdoor swish, nylon net | fattirewhitey | https://freesound.org/people/fattirewhitey/sounds/381410/ |
| Ball striking metal rim | reedhos | https://freesound.org/people/reedhos/sounds/244348/ |
| Basketball bounce | zmobie | https://freesound.org/people/zmobie/sounds/319765/ |
| Backboard hit | PerMagnusLindborg | https://freesound.org/people/PerMagnusLindborg/sounds/324247/ |

License: https://creativecommons.org/publicdomain/zero/1.0/

Edits: isolate a single event, remove low-frequency ambient rumble, normalize and fade edges, mono PCM 32kHz. Release and menu taps are short filtered cuts from the basketball bounce. `coin.wav` is the legacy asset filename for the purchase tap; clean baskets no longer play an electronic coin chime.

Reproduce: `python3 audio-source/process_foley.py` (Python, NumPy, SciPy, FFmpeg).

## Original background music

`street_loop.ogg`: an original 8-bar, 86 BPM instrumental hip-hop loop created for this project using synthesized kick, snare, swung hats, bass and electric-piano-style FM tones. No third-party song, sample, artist imitation or SoundFont is included. It is an original composition, not a recording of street ambience. The music is quiet by default and can be switched off independently from game sounds.

Reproduce: `python3 audio-source/compose_music.py` (Python, NumPy, SciPy, FFmpeg). The 22.3256-second loop is encoded as Vorbis and streamed using Android MediaPlayer. Synthesis wraps the tail into the start; see `audio-source/music-metadata.json` for level and seam measurements. The source WAV is not shipped in the APK.
