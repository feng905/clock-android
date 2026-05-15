# Timer Android - Project Rules

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3
- **Architecture**: MVVM (ViewModel + StateFlow)
- **Database**: Room (SQLite)
- **Scheduling**: AlarmManager (Android framework)
- **Navigation**: Navigation Compose
- **No third-party libraries** unless absolutely necessary (Jetpack libraries are first-party Google/Android)

## Design Tokens

### Color Palette
| Token | Hex | Usage |
|-------|-----|-------|
| Primary | #C67A52 | Accent, active tabs, FAB, toggle-on, save button |
| Background | #FAF8F4 | Screen background |
| Card | #FFFFFF | Card backgrounds |
| Border | #E5E2DC | Card borders, dividers |
| Text Primary | #2C2C2C | Headings, body text |
| Text Secondary | #6B6B6B | Subtitles, labels |
| Text Tertiary | #9A9A9A | Captions, timestamps |
| Success | #5A9E6F | "已提醒" status |
| Error | #C4574C | "已暂停" status, delete button |
| Tab Inactive | #F5F2EC | Inactive filter tabs, weekday pills |
| Icon BG Green | #EBF5EE | Timer card icon background |
| Icon BG Orange | #FDE8E0 | Timer card icon background |
| Icon BG Blue | #E8EEF5 | Timer card icon background |
| Icon BG Beige | #F5F0E8 | Timer card icon background |

### Typography
- Font: IBM Plex Sans (or system sans-serif fallback)
- Hero title: 28sp, weight 600, letterSpacing -0.5
- Section label: 14sp, weight 600
- Body text: 14sp, weight 400
- Tab text: 13sp, weight 500
- Caption: 12sp, weight 400/500
- Tab bar label: 10sp, weight 500

### Spacing & Shape
- Card corner radius: 16dp
- Button corner radius: 12dp (small), 26dp (large)
- Pill corner radius: 20dp
- FAB: 56x56dp, corner radius 28dp
- Screen horizontal padding: 24dp
- Card padding: 20dp
- Card gap: 14dp
- Section gap: 16dp

## Screens
1. **Home (Timer List)** - Filter tabs (全部/每周/每月/自定义), timer cards with toggle, FAB, bottom tab bar
2. **Create Timer** - Form: name, repeat type (每天/每周/每月/自定义), weekday picker, time picker, ringtone, notes
3. **Timer Detail** - Hero card with accent bg, countdown display, history records, delete button

## Project Structure
```
app/src/main/java/com/timer/app/
├── MainActivity.kt
├── TimerApp.kt
├── data/
│   ├── local/        # Room entity, DAO, database
│   └── repository/   # Repository pattern
├── model/            # Domain models + enums
├── ui/
│   ├── theme/        # Color, Type, Theme
│   ├── navigation/   # Nav graph
│   ├── home/         # HomeScreen + ViewModel
│   ├── create/       # CreateTimerScreen + ViewModel
│   └── detail/       # TimerDetailScreen + ViewModel
└── alarm/            # AlarmScheduler + AlarmReceiver
```

## Conventions
- Package: `com.timer.app`
- Min SDK: 26 (Android 8.0)
- Target SDK: 35
- Immutable data classes only
- StateFlow for reactive UI state
- Repository pattern for data access
- Single Activity, Compose Navigation for screen routing
- android相关的sdk、工具包、虚拟机等全部放到/Volumes/sanxing/tools/android目录下
- adb使用: /Volumes/sanxing/tools/android/platform-tools/adb

## Testing
- 使用真机测试
