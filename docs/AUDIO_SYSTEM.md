# Audio System Documentation

**Last Updated**: January 20, 2026 | **Status**: Implementation Complete, Audio Files Pending (placeholder MP3s to be replaced)

## Overview
This project uses a low-latency audio system optimized for game audio with ~10-50ms playback delay.

## Architecture
- **SoundPool**: Short sound effects (<5 seconds)
- **MediaPlayer**: Background music (looping)
- **AudioManager Interface**: SOLID principle-based abstraction
- **Koin DI Integration**: Automatic dependency injection

## Audio Files Required

### Sound Effects (SoundPool)
Replace the placeholder `.mp3` files with actual audio:

| File Name | Purpose | Recommended Duration | Trigger |
|-----------|---------|---------------------|---------|
| `button_click.mp3` | UI button click | < 0.5s | Menu buttons, general UI |
| `answer_selected.mp3` | Answer option selected | < 1s | When user taps answer |
| `answer_correct.mp3` | Correct answer celebration | 1-3s | Correct answer state |
| `answer_wrong.mp3` | Wrong answer sound | 1-3s | Wrong answer state |
| `lifeline_used.mp3` | Lifeline activation | < 2s | 50:50, Audience, AI assist |
| `timer_warning.mp3` | Timer warning | < 1s | Last 10 seconds countdown |
| `victory.mp3` | Game victory fanfare | 2-5s | Winning the game |
| `game_over.mp3` | Game over sound | 2-5s | Losing the game |

### Background Music (MediaPlayer)
| File Name | Purpose | Duration | Behavior |
|-----------|---------|----------|----------|
| `background_music.mp3` | Continuous game music | Any | Loops continuously throughout app |

## File Format Requirements
- **Format**: MP3 or OGG (MP3 recommended for broad compatibility)
- **Bitrate**: 128-192 kbps (good quality/size balance)
- **Sample Rate**: 44.1 kHz
- **Naming**: Lowercase with underscores only (Android resource convention)

## How to Replace Audio Files
1. Prepare your audio files in MP3 format
2. Rename them to match the required filenames (lowercase, underscores)
3. Replace the placeholder files in `app/src/main/res/raw/`
4. Rebuild the project

## Testing Audio
- Enable/disable sound via Settings → Sound toggle
- Enable/disable music via Settings → Music toggle
- Audio automatically initializes during splash screen
- Background music starts after splash (respects Music setting)

## Code References
- **AudioManager Interface**: `biz/repo/audio/AudioManager.kt`
- **Implementation**: `biz/repo/audio/SoundPoolAudioManager.kt`
- **Audio Types**: `biz/repo/audio/AudioType.kt`
- **DI Setup**: `di/AppModule.kt`
- **Game Integration**: `ui/viewmodel/GameViewModel.kt`
- **Settings Integration**: `ui/viewmodel/SettingViewModel.kt`

## Performance Notes
- All sound effects preloaded during splash screen for instant playback
- Background music uses MediaPlayer for memory efficiency
- Max 5 simultaneous sounds (SoundPool limit)
- Audio respects user settings (sound/music toggles)

## Known Limitations
- Placeholder files are minimal MP3 headers only (4 bytes each)
- Background music will fail to play with placeholder file
- Replace with actual audio files for full functionality
