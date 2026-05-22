# KitaabGhar - Android Kotlin Project

## Project Overview
KitaabGhar is a semester-project Android application built with Kotlin that allows users to manage their book collection. The app features user authentication, a predefined book database, and user-specific book management using SQLite.

## Project Structure Complete ✓

```
KitaabGhar/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/kitaabghar/
│   │   │   │   ├── ui/
│   │   │   │   │   ├── activities/ (7 activities)
│   │   │   │   │   └── adapters/ (BookAdapter)
│   │   │   │   ├── data/
│   │   │   │   │   ├── database/ (DatabaseHelper)
│   │   │   │   │   └── models/ (User, Book)
│   │   │   │   └── utils/ (SharedPreferenceHelper)
│   │   │   ├── res/
│   │   │   │   ├── layout/ (8 layouts)
│   │   │   │   ├── values/ (strings, colors, themes)
│   │   │   │   └── drawable/ (2 backgrounds)
│   │   │   └── AndroidManifest.xml
│   │   └── debug/
│   │       └── AndroidManifest.xml
│   ├── build.gradle (dependencies configured)
│   └── src/
├── build.gradle (root)
├── settings.gradle
├── .gitignore
├── .vscode/
│   └── tasks.json
├── proguard-rules.pro
└── README.md (comprehensive documentation)
```

## Implementation Status

### ✓ Completed Components

**Activities (7)**
- SplashActivity - Startup with 2-second delay
- LoginActivity - User authentication
- RegisterActivity - New user creation
- HomeActivity - Main dashboard
- AddBookActivity - Add new books
- BookDetailActivity - Book details & management
- ProfileActivity - User profile view

**Database**
- DatabaseHelper with SQLite implementation
- Users table with unique email constraint
- Books table with foreign key to users
- 5 predefined books auto-inserted
- All CRUD operations implemented

**Authentication**
- Registration with validation
- Login with email/password verification
- Session persistence via SharedPreferences
- Logout functionality

**Book Management**
- Add personal books
- View predefined books (featured)
- View user's personal books
- Edit book details
- Delete personal books
- Book details display

**UI Components**
- Material Design theme
- RecyclerView for book listings
- EditText with custom styling
- Buttons with proper colors
- Navigation between activities
- Input validation and error messages

**Resources**
- All string constants
- Color scheme (Primary: #6200EE)
- Material theme configuration
- Drawable backgrounds

## Key Features
✓ User Registration and Login with SQLite authentication
✓ Home Dashboard with featured and personal books
✓ Add/Edit/Remove personal books
✓ View book details
✓ Local SQLite database management
✓ Session management with SharedPreferences
✓ Material Design UI
✓ 5 predefined books included

## Technologies Used
- **Language**: Kotlin 1.9.10
- **Database**: SQLite with Room
- **UI Framework**: Android Material Design 3
- **Build System**: Gradle 8.1.2
- **Min API**: 21
- **Target API**: 34
- **Architecture**: MVC with clean separation

## Setup Instructions

### Requirements
- Android Studio (latest)
- JDK 11+
- Android SDK API 21+

### Steps
1. Open project in Android Studio
2. Sync Gradle files
3. Create Android emulator (API 21+) or connect device
4. Run app (Shift + F10)

## Database
SQLite database stores:
- **User credentials** (name, email, password)
- **Predefined books** (5 featured books)
- **User's personal books** (title, author, genre, description)

