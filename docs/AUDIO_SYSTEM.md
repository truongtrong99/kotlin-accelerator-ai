# Audio System Documentation

**Last Updated**: February 12, 2026 | **Status**: Implementation Complete, All Audio Files Production-Ready

## Overview
This project uses a low-latency audio system optimized for game audio with ~10-50ms playback delay.

## Architecture
- **SoundPool**: Short sound effects (<5 seconds)
- **MediaPlayer**: Background music (looping)
- **AudioManager Interface**: SOLID principle-based abstraction
- **Koin DI Integration**: Automatic dependency injection

## Production Audio Files (10 total, 1.8 MB)

All audio files are production-ready in `app/src/main/res/raw/`:

### Sound Effects (SoundPool) - 8 files
| File Name | Size | Purpose | Trigger |
|-----------|------|---------|---------|
| `button_click.mp3` | 24 KB | UI button click | Menu buttons, general UI |
| `answer_selected.mp3` | 24 KB | Answer option selected | When user taps answer |
| `answer_correct.mp3` | 34 KB | Correct answer celebration | Correct answer state |
| `answer_wrong.mp3` | 27 KB | Wrong answer sound | Wrong answer state |
| `lifeline_used.mp3` | 34 KB | Lifeline activation | 50:50, Audience, AI assist |
| `timer_warning.mp3` | 131 KB | Timer warning | Last 10 seconds countdown |
| `victory.mp3` | 73 KB | Game victory fanfare | Winning the game |
| `game_over.mp3` | 39 KB | Game over sound | Losing the game |

### Background Music (MediaPlayer) - 2 files
| File Name | Size | Purpose | Behavior |
|-----------|------|---------|----------|
| `background_music.mp3` | 453 KB | Main game music | Loops during gameplay |
| `home_theme.mp3` | 453 KB | Home/menu music | Loops on splash/menu |

### Utility Sound
| File Name | Size | Purpose | Trigger |
|-----------|------|---------|---------|
| `level_up.mp3` | 38 KB | Achievement/progression | Quiz level advancement |
| `question_opening.mp3` | 67 KB | Question reveal | Question display animation |

## File Format (Production)
- **Format**: MP3 (128-192 kbps, 44.1 kHz)
- **Total Size**: ~1.8 MB for all 10 files
- **Location**: `app/src/main/res/raw/`
- **Naming**: Lowercase with underscores (Android convention)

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

## Audio System Features
- All sound effects preloaded during splash screen for instant playback
- Background music uses MediaPlayer for memory efficiency
- Max 5 simultaneous sounds (SoundPool limit)
- Audio respects user Settings toggles (Sound/Music)
- ~10-50ms playback latency for responsive game feel
