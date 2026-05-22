# KitaabGhar - Android Book Management Application

## Overview
KitaabGhar is a semester project Android application built with Kotlin that allows users to manage their personal book collection. The application features user authentication, a predefined book database, and user-specific book management with local SQLite database storage.

## Features

### Authentication
- **User Registration**: Users can create a new account with name, email, and password
- **User Login**: Existing users can log in with their credentials
- **Session Management**: Login state is preserved using SharedPreferences

### Home Dashboard
- **Featured Books**: Display predefined books curated by the application
- **My Books**: Users can view their personal book collection
- **Quick Navigation**: Easy access to add books, profile, and logout

### Book Management
- **Add Books**: Users can add new books with title, author, genre, and description
- **View Books**: Browse both predefined and personal books
- **Book Details**: View complete information about any book
- **Edit Books**: Modify details of personally added books
- **Delete Books**: Remove books from personal collection

### User Profile
- View personal information (name and email)
- Access user profile from home dashboard

## Project Structure

```
KitaabGhar/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/kitaabghar/
│   │       │   ├── ui/
│   │       │   │   ├── activities/
│   │       │   │   │   ├── SplashActivity.kt
│   │       │   │   │   ├── LoginActivity.kt
│   │       │   │   │   ├── RegisterActivity.kt
│   │       │   │   │   ├── HomeActivity.kt
│   │       │   │   │   ├── AddBookActivity.kt
│   │       │   │   │   ├── BookDetailActivity.kt
│   │       │   │   │   └── ProfileActivity.kt
│   │       │   │   └── adapters/
│   │       │   │       └── BookAdapter.kt
│   │       │   ├── data/
│   │       │   │   ├── database/
│   │       │   │   │   └── DatabaseHelper.kt
│   │       │   │   └── models/
│   │       │   │       ├── User.kt
│   │       │   │       └── Book.kt
│   │       │   └── utils/
│   │       │       └── SharedPreferenceHelper.kt
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   ├── activity_splash.xml
│   │       │   │   ├── activity_login.xml
│   │       │   │   ├── activity_register.xml
│   │       │   │   ├── activity_home.xml
│   │       │   │   ├── activity_add_book.xml
│   │       │   │   ├── activity_book_detail.xml
│   │       │   │   ├── activity_profile.xml
│   │       │   │   └── item_book.xml
│   │       │   ├── values/
│   │       │   │   ├── strings.xml
│   │       │   │   ├── colors.xml
│   │       │   │   └── themes.xml
│   │       │   └── drawable/
│   │       │       ├── edit_text_background.xml
│   │       │       └── card_background.xml
│   │       └── AndroidManifest.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
└── README.md
```

## Technologies Used
- **Language**: Kotlin
- **Database**: SQLite (Room SQLite wrapper)
- **UI Framework**: Android Material Design
- **Build System**: Gradle
- **API Level**: Min SDK 21, Target SDK 34
- **Architecture**: MVVM with clean separation of concerns

## Database Schema

### Users Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | INTEGER | PRIMARY KEY |
| name | TEXT | NOT NULL |
| email | TEXT | UNIQUE, NOT NULL |
| password | TEXT | NOT NULL |

### Books Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | INTEGER | PRIMARY KEY |
| title | TEXT | NOT NULL |
| author | TEXT | NOT NULL |
| description | TEXT | - |
| genre | TEXT | - |
| user_id | INTEGER | FOREIGN KEY |
| is_predefined | INTEGER | DEFAULT 0 |
| cover_url | TEXT | - |

## Setup Instructions

### Prerequisites
- Android Studio (latest version)
- JDK 11 or higher
- Android SDK (API level 21+)

### Installation Steps
1. Clone or extract the project
2. Open Android Studio
3. Click "Open" and select the project folder
4. Wait for Gradle to sync (File → Sync Now)
5. Connect an Android device or create an emulator (API 21+)
6. Click Run (Shift + F10) to launch the app

## Dependencies

```gradle
// Core Android
androidx.core:core-ktx:1.12.0
androidx.appcompat:appcompat:1.6.1
com.google.android.material:material:1.10.0
androidx.constraintlayout:constraintlayout:2.1.4

// Lifecycle
androidx.lifecycle:lifecycle-runtime-ktx:2.6.2
androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2

// Room Database
androidx.room:room-runtime:2.5.2
androidx.room:room-ktx:2.5.2

// RecyclerView
androidx.recyclerview:recyclerview:1.3.1

// Coroutines
org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3
```

## Predefined Books

The application comes with 5 predefined books:
1. **To Kill a Mockingbird** by Harper Lee
2. **1984** by George Orwell
3. **Pride and Prejudice** by Jane Austen
4. **The Great Gatsby** by F. Scott Fitzgerald
5. **Sapiens** by Yuval Noah Harari

## Security Notes

**Important**: This is a semester project with basic security. For production use:
- Implement password encryption/hashing (bcrypt, scrypt)
- Use secure storage for sensitive data
- Implement HTTPS for any backend communication
- Add input validation and sanitization

## Testing the Application

### Test Credentials
You can create test accounts through the registration screen or use these prepared scenarios:

1. **Registration Test**
   - Enter name, email, password
   - Verify account creation

2. **Login Test**
   - Use registered credentials
   - Verify successful login and dashboard display

3. **Book Management Test**
   - View predefined books
   - Add a new book
   - View book details
   - Delete personal book

## Troubleshooting

### Common Issues

1. **Gradle Sync Fails**
   - Check internet connection
   - Update Android Studio to latest version
   - Clear Gradle cache: File → Invalidate Caches

2. **App Crashes on Launch**
   - Ensure minimum API 21 is used
   - Check permissions in AndroidManifest.xml
   - Review logs in Logcat

3. **Database Issues**
   - Clear app data: Settings → Apps → KitaabGhar → Storage → Clear Data
   - Reinstall the application

## Future Enhancements

- Search and filter functionality
- User ratings and reviews
- Book cover images
- Cloud backup integration
- Social sharing features
- Reading progress tracking
- Wishlist functionality
- Genre-based recommendations

## Author Notes

This project demonstrates:
- Android development fundamentals
- Kotlin programming language
- SQLite database management
- UI/UX design principles
- MVC architecture pattern
- User authentication flow
- Data persistence

## License

This is a semester project created for educational purposes.

## Contact & Support

For questions or issues, please refer to the project documentation or contact your instructor.

---

**Version**: 1.0  
**Last Updated**: May 2026  
**Build Version**: 1
