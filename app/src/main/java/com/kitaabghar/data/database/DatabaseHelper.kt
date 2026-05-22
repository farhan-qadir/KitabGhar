package com.kitaabghar.data.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.kitaabghar.data.models.Book
import com.kitaabghar.data.models.User

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "kitaabghar.db"
        private const val DATABASE_VERSION = 2

        // Users table
        private const val TABLE_USERS = "users"
        private const val COLUMN_USER_ID = "id"
        private const val COLUMN_USER_NAME = "name"
        private const val COLUMN_USER_EMAIL = "email"
        private const val COLUMN_USER_PASSWORD = "password"
        private const val COLUMN_USER_PROFILE_PICTURE = "profile_picture"

        // Books table
        private const val TABLE_BOOKS = "books"
        private const val COLUMN_BOOK_ID = "id"
        private const val COLUMN_BOOK_TITLE = "title"
        private const val COLUMN_BOOK_AUTHOR = "author"
        private const val COLUMN_BOOK_DESCRIPTION = "description"
        private const val COLUMN_BOOK_GENRE = "genre"
        private const val COLUMN_BOOK_USER_ID = "user_id"
        private const val COLUMN_BOOK_IS_PREDEFINED = "is_predefined"
        private const val COLUMN_BOOK_COVER_URL = "cover_url"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_NAME TEXT NOT NULL,
                $COLUMN_USER_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_USER_PASSWORD TEXT NOT NULL,
                $COLUMN_USER_PROFILE_PICTURE TEXT
            )
        """.trimIndent()

        val createBooksTable = """
            CREATE TABLE $TABLE_BOOKS (
                $COLUMN_BOOK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_BOOK_TITLE TEXT NOT NULL,
                $COLUMN_BOOK_AUTHOR TEXT NOT NULL,
                $COLUMN_BOOK_DESCRIPTION TEXT,
                $COLUMN_BOOK_GENRE TEXT,
                $COLUMN_BOOK_USER_ID INTEGER,
                $COLUMN_BOOK_IS_PREDEFINED INTEGER DEFAULT 0,
                $COLUMN_BOOK_COVER_URL TEXT,
                FOREIGN KEY($COLUMN_BOOK_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createBooksTable)

        // Insert predefined books
        insertPredefinedBooks(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN $COLUMN_USER_PROFILE_PICTURE TEXT")
        }
    }

    // User Operations
    fun registerUser(user: User): Boolean {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_USER_NAME, user.name)
            put(COLUMN_USER_EMAIL, user.email)
            put(COLUMN_USER_PASSWORD, user.password)
        }
        val result = db.insert(TABLE_USERS, null, contentValues)
        return result != -1L
    }

    fun loginUser(email: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_USER_EMAIL = ? AND $COLUMN_USER_PASSWORD = ?",
            arrayOf(email, password),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val profilePicIdx = cursor.getColumnIndexOrThrow(COLUMN_USER_PROFILE_PICTURE)
            User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                profilePicture = if (cursor.isNull(profilePicIdx)) null else cursor.getString(profilePicIdx)
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun getUserById(userId: Int): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val profilePicIdx = cursor.getColumnIndexOrThrow(COLUMN_USER_PROFILE_PICTURE)
            User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                profilePicture = if (cursor.isNull(profilePicIdx)) null else cursor.getString(profilePicIdx)
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun checkEmailExists(email: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_USER_EMAIL = ?",
            arrayOf(email),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun updateUserName(userId: Int, newName: String): Boolean {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_USER_NAME, newName)
        }
        val result = db.update(TABLE_USERS, contentValues, "$COLUMN_USER_ID = ?", arrayOf(userId.toString()))
        return result > 0
    }

    fun updateUserPassword(userId: Int, newPassword: String): Boolean {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_USER_PASSWORD, newPassword)
        }
        val result = db.update(TABLE_USERS, contentValues, "$COLUMN_USER_ID = ?", arrayOf(userId.toString()))
        return result > 0
    }

    fun updateUserProfilePicture(userId: Int, picturePath: String?): Boolean {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_USER_PROFILE_PICTURE, picturePath)
        }
        val result = db.update(TABLE_USERS, contentValues, "$COLUMN_USER_ID = ?", arrayOf(userId.toString()))
        return result > 0
    }

    // Book Operations
    fun addBook(book: Book): Boolean {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_BOOK_TITLE, book.title)
            put(COLUMN_BOOK_AUTHOR, book.author)
            put(COLUMN_BOOK_DESCRIPTION, book.description)
            put(COLUMN_BOOK_GENRE, book.genre)
            put(COLUMN_BOOK_USER_ID, book.userId)
            put(COLUMN_BOOK_IS_PREDEFINED, if (book.isPredefined) 1 else 0)
            put(COLUMN_BOOK_COVER_URL, book.coverUrl)
        }
        val result = db.insert(TABLE_BOOKS, null, contentValues)
        return result != -1L
    }

    fun getAllPredefinedBooks(): List<Book> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_BOOKS,
            null,
            "$COLUMN_BOOK_IS_PREDEFINED = 1",
            null, null, null, null
        )

        val books = mutableListOf<Book>()
        while (cursor.moveToNext()) {
            val descIdx = cursor.getColumnIndexOrThrow(COLUMN_BOOK_DESCRIPTION)
            val genreIdx = cursor.getColumnIndexOrThrow(COLUMN_BOOK_GENRE)
            val coverIdx = cursor.getColumnIndexOrThrow(COLUMN_BOOK_COVER_URL)
            
            books.add(
                Book(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_TITLE)),
                    author = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_AUTHOR)),
                    description = if (cursor.isNull(descIdx)) "" else cursor.getString(descIdx),
                    genre = if (cursor.isNull(genreIdx)) "" else cursor.getString(genreIdx),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOK_USER_ID)),
                    isPredefined = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOK_IS_PREDEFINED)) == 1,
                    coverUrl = if (cursor.isNull(coverIdx)) "" else cursor.getString(coverIdx)
                )
            )
        }
        cursor.close()
        return books
    }

    fun getUserBooks(userId: Int): List<Book> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_BOOKS,
            null,
            "$COLUMN_BOOK_USER_ID = ? AND $COLUMN_BOOK_IS_PREDEFINED = 0",
            arrayOf(userId.toString()),
            null, null, null
        )

        val books = mutableListOf<Book>()
        while (cursor.moveToNext()) {
            val descIdx = cursor.getColumnIndexOrThrow(COLUMN_BOOK_DESCRIPTION)
            val genreIdx = cursor.getColumnIndexOrThrow(COLUMN_BOOK_GENRE)
            val coverIdx = cursor.getColumnIndexOrThrow(COLUMN_BOOK_COVER_URL)
            
            books.add(
                Book(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_TITLE)),
                    author = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_AUTHOR)),
                    description = if (cursor.isNull(descIdx)) "" else cursor.getString(descIdx),
                    genre = if (cursor.isNull(genreIdx)) "" else cursor.getString(genreIdx),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOK_USER_ID)),
                    isPredefined = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOK_IS_PREDEFINED)) == 1,
                    coverUrl = if (cursor.isNull(coverIdx)) "" else cursor.getString(coverIdx)
                )
            )
        }
        cursor.close()
        return books
    }

    fun deleteBook(bookId: Int): Boolean {
        val db = writableDatabase
        val result = db.delete(TABLE_BOOKS, "$COLUMN_BOOK_ID = ?", arrayOf(bookId.toString()))
        return result > 0
    }

    fun updateBook(book: Book): Boolean {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_BOOK_TITLE, book.title)
            put(COLUMN_BOOK_AUTHOR, book.author)
            put(COLUMN_BOOK_DESCRIPTION, book.description)
            put(COLUMN_BOOK_GENRE, book.genre)
        }
        val result = db.update(TABLE_BOOKS, contentValues, "$COLUMN_BOOK_ID = ?", arrayOf(book.id.toString()))
        return result > 0
    }

    fun getBookById(bookId: Int): Book? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_BOOKS,
            null,
            "$COLUMN_BOOK_ID = ?",
            arrayOf(bookId.toString()),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val descIdx = cursor.getColumnIndexOrThrow(COLUMN_BOOK_DESCRIPTION)
            val genreIdx = cursor.getColumnIndexOrThrow(COLUMN_BOOK_GENRE)
            val coverIdx = cursor.getColumnIndexOrThrow(COLUMN_BOOK_COVER_URL)
            
            Book(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ID)),
                title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_TITLE)),
                author = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_AUTHOR)),
                description = if (cursor.isNull(descIdx)) "" else cursor.getString(descIdx),
                genre = if (cursor.isNull(genreIdx)) "" else cursor.getString(genreIdx),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOK_USER_ID)),
                isPredefined = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOK_IS_PREDEFINED)) == 1,
                coverUrl = if (cursor.isNull(coverIdx)) "" else cursor.getString(coverIdx)
            )
        } else {
            null
        }.also { cursor.close() }
    }

    private fun insertPredefinedBooks(db: SQLiteDatabase) {
        val predefinedBooks = listOf(
            ContentValues().apply {
                put(COLUMN_BOOK_TITLE, "To Kill a Mockingbird")
                put(COLUMN_BOOK_AUTHOR, "Harper Lee")
                put(COLUMN_BOOK_DESCRIPTION, "A gripping tale of racial injustice")
                put(COLUMN_BOOK_GENRE, "Fiction")
                put(COLUMN_BOOK_IS_PREDEFINED, 1)
            },
            ContentValues().apply {
                put(COLUMN_BOOK_TITLE, "1984")
                put(COLUMN_BOOK_AUTHOR, "George Orwell")
                put(COLUMN_BOOK_DESCRIPTION, "A dystopian masterpiece")
                put(COLUMN_BOOK_GENRE, "Science Fiction")
                put(COLUMN_BOOK_IS_PREDEFINED, 1)
            },
            ContentValues().apply {
                put(COLUMN_BOOK_TITLE, "Pride and Prejudice")
                put(COLUMN_BOOK_AUTHOR, "Jane Austen")
                put(COLUMN_BOOK_DESCRIPTION, "A romantic novel of manners")
                put(COLUMN_BOOK_GENRE, "Romance")
                put(COLUMN_BOOK_IS_PREDEFINED, 1)
            },
            ContentValues().apply {
                put(COLUMN_BOOK_TITLE, "The Great Gatsby")
                put(COLUMN_BOOK_AUTHOR, "F. Scott Fitzgerald")
                put(COLUMN_BOOK_DESCRIPTION, "Jazz age romance")
                put(COLUMN_BOOK_GENRE, "Fiction")
                put(COLUMN_BOOK_IS_PREDEFINED, 1)
            },
            ContentValues().apply {
                put(COLUMN_BOOK_TITLE, "Sapiens")
                put(COLUMN_BOOK_AUTHOR, "Yuval Noah Harari")
                put(COLUMN_BOOK_DESCRIPTION, "A brief history of humankind")
                put(COLUMN_BOOK_GENRE, "Non-Fiction")
                put(COLUMN_BOOK_IS_PREDEFINED, 1)
            }
        )

        for (book in predefinedBooks) {
            db.insert(TABLE_BOOKS, null, book)
        }
    }
}
