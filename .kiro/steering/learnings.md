---
inclusion: always
---

# Android Development Learnings

Use this learnings while developing with Android. Update this document when you solved bugs, to not run into them again later. 

## Gradle Testing Commands

- Use `./gradlew app:testDebugUnitTest` for unit tests
- Use `./gradlew app:connectedAndroidTest` for instrumentation tests
- Never use `--test`
- Never use `--test`
- NEVER USE `--test` !!!!!!!!!!!!!!!
- Add `--info` for detailed output when debugging test failures

## Code Verification Strategy

Always verify existing implementations before starting new work:

1. **File Exploration**: Check if components already exist and are complete
2. **Test Execution**: Run relevant tests to confirm functionality
3. **Requirements Mapping**: Verify implementation meets documented requirements
4. **Integration Testing**: Ensure components work together properly

## Architecture Patterns

This codebase follows Clean Architecture with:

- **Domain Layer**: Models, repositories (interfaces), use cases
- **Data Layer**: Repository implementations, DAOs, entities, mappers
- **Presentation Layer**: ViewModels, UI states, Compose components
- **DI**: Hilt modules for dependency injection

## Testing Guidelines

### Test Expectations vs Implementation
- When tests fail, analyze if the issue is incorrect test expectations rather than implementation bugs
- Trial subscriptions are considered active subscriptions in analytics
- Trend calculations return TrendPoint objects with zero values, not null
- Verify test assertions match actual business logic

### Test Structure
- Unit tests in `app/src/test/`
- Integration tests in `app/src/androidTest/`
- Use descriptive test names that explain the scenario being tested
- Mock external dependencies, test real business logic

## Room Database Conventions

- Use type converters for LocalDate, LocalDateTime, and Currency
- Include proper error handling in type converters
- Configure database with @Database annotation, entities, and converters
- Use Hilt for database dependency injection with @Singleton scope

## Analytics Implementation

- Monthly/yearly spending calculations should handle edge cases
- Category analytics include breakdown and specific metrics
- Trend analysis provides historical data with proper data points
- Handle zero-subscription scenarios gracefully

## Navigation Best Practices

### Bottom Navigation
- For bottom navigation tabs, use aggressive back stack clearing with `popUpTo(0)` and `inclusive = true` to ensure consistent navigation
- This prevents issues where clicking a tab doesn't navigate properly after using in-app navigation links
- Example implementation:
  ```kotlin
  navController.navigate(route) {
      // Clear the entire back stack and start fresh
      popUpTo(0) {
          inclusive = true
      }
      // Avoid multiple copies of the same destination
      launchSingleTop = true
  }
  ```

### Navigation Debugging
- Add logging to track navigation events and route changes
- Check both the current route and target route when debugging navigation issues
- Monitor the back stack to ensure proper navigation state