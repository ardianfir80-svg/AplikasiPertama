# Music & Video Player Pro

The original launcher app in this repository is being converted into a standalone local music and video player.

## Current implementation
- Local audio and video discovery through Android MediaStore
- Playback using AndroidX Media3 ExoPlayer
- Music, video, and equalizer sections
- Device-supported Android Equalizer and BassBoost effects
- Dark navy interface with blue/purple accents
- Runtime media permissions for modern Android versions

## Build
Open this repository in Android Studio and run the `:app` configuration, or run:

```bash
gradle assembleDebug
```

## Important validation notes
The equalizer uses Android's real audio-effect API. The number of available bands and supported effects depends on the device/audio output; the app reports what the device exposes rather than pretending unsupported bands work.

Physical-device playback, background playback/notification controls, and APK installation still require device testing and are not claimed as verified here.
