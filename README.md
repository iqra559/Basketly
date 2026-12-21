# 🧺 Basketly

Basketly is a native Android app for managing your grocery list, planning weekly meals and keeping your favorite recipes in one place — wrapped in a warm, "Sunrise Basket" design.

## Features

- **Animated splash** and a bottom-navigation main shell
- **Grocery list** with categories, quick add dialog and multiple sort modes
- **Weekly meal planner** with a bottom-sheet editor for each day
- **Favorites** for recipes you want to keep handy
- **Profile & settings** including theme switching (light/dark)

## Tech Stack

- **Language:** Java
- **Platform:** Android (minSdk 24, targetSdk 37)
- **UI:** Material Components, AppCompat, ConstraintLayout, RecyclerView, Fragments
- **Build:** Gradle (Kotlin DSL) with version catalog, Android Gradle Plugin 9.5.3

## Screenshots

| Splash | Grocery List | Meal Planner |
|:---:|:---:|:---:|
| ![Splash](screenshots/splash.png) | ![Grocery List](screenshots/grocery_list.png) | ![Meal Planner](screenshots/meal_planner.png) |

| Favorites | Profile |
|:---:|:---:|
| ![Favorites](screenshots/favorites.png) | ![Profile](screenshots/profile.png) |

## Getting Started

1. Clone the repo: `git clone https://github.com/iqra559/Basketly.git`
2. Open it in Android Studio.
3. Let Gradle sync, then run on an emulator or device (Android 7.0+).

## Project Structure

```
app/src/main/java/com/example/basketly/
├── data/      # models and repository
├── ui/        # grocery, meals, favorites, profile screens
└── util/      # helpers and theme manager
```
