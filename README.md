# Subscription Manager

A privacy-focused Android subscription management application built with Kotlin and Jetpack Compose.

## Project Structure

The project follows Clean Architecture principles with the following structure:

### Data Layer (`data/`)
- `local/database/` - Room database entities, DAOs, and configuration
- `local/preferences/` - DataStore preferences and settings
- `local/notification/` - Notification management and WorkManager workers
- `repository/` - Repository implementations

### Domain Layer (`domain/`)
- `model/` - Domain models and entities
- `repository/` - Repository interfaces
- `usecase/` - Use cases and business logic

### Presentation Layer (`presentation/`)
- `ui/dashboard/` - Dashboard screen and components
- `ui/subscriptions/` - Subscription list and detail screens
- `ui/analytics/` - Analytics screen and charts
- `ui/settings/` - Settings screen and preferences
- `ui/theme/` - Material Design 3 theme configuration

### Dependency Injection (`di/`)
- Hilt modules for dependency injection configuration

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material Design 3
- **Architecture**: MVVM with Clean Architecture
- **Database**: Room
- **Dependency Injection**: Hilt
- **Background Tasks**: WorkManager
- **Preferences**: DataStore
- **Testing**: JUnit, MockK, Compose Testing

## Requirements

- Android 15+ (API level 35)
- Kotlin 1.9.10+
- Android Gradle Plugin 8.2.0+

## Features

- Local-only data storage for privacy
- Subscription tracking and management
- Renewal notifications
- Spending analytics
- Multi-language support
- Material Design 3 theming
- Accessibility support