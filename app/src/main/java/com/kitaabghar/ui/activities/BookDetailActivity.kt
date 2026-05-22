package com.kitaabghar.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.kitaabghar.R
import com.kitaabghar.data.database.DatabaseHelper
import com.kitaabghar.data.models.Book
import com.kitaabghar.utils.SharedPreferenceHelper
import android.graphics.BitmapFactory

class BookDetailActivity : AppCompatActivity() {

    private lateinit var profileIconImageView: ImageView
    private lateinit var titleTextView: TextView
    private lateinit var authorTextView: TextView
    private lateinit var descriptionTextView: TextView
    private lateinit var genreTextView: TextView
    private lateinit var deleteButton: Button
    private lateinit var editButton: Button
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var sharedPrefHelper: SharedPreferenceHelper
    private var bookId: Int = -1
    private var userId: Int = -1
    private var book: Book? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail)

        databaseHelper = DatabaseHelper(this)
        sharedPrefHelper = SharedPreferenceHelper(this)
        userId = sharedPrefHelper.getUserId()

        titleTextView = findViewById(R.id.titleTextView)
        authorTextView = findViewById(R.id.authorTextView)
        descriptionTextView = findViewById(R.id.descriptionTextView)
        genreTextView = findViewById(R.id.genreTextView)
        deleteButton = findViewById(R.id.deleteButton)
        editButton = findViewById(R.id.editButton)
        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        profileIconImageView = findViewById(R.id.profileIconImageView)
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        bookId = intent.getIntExtra("book_id", -1)

        if (bookId != -1) {
            loadBookDetails()
        }

        profileIconImageView.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        loadProfilePicture()

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.menu_edit_profile -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    startActivity(Intent(this, EditProfileActivity::class.java))
                    true
                }
                R.id.menu_change_password -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    startActivity(Intent(this, ChangePasswordActivity::class.java))
                    true
                }
                R.id.menu_my_books -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    startActivity(Intent(this, MyBooksActivity::class.java))
                    true
                }
                R.id.menu_logout -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    sharedPrefHelper.logout()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        bottomNavigationView.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_add_book -> {
                    startActivity(Intent(this, AddBookActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    drawerLayout.openDrawer(GravityCompat.START)
                    true
                }
                else -> false
            }
        }

        deleteButton.setOnClickListener {
            if (book != null && book!!.userId == userId) {
                deleteBook()
            } else {
                Toast.makeText(this, "You can only delete your own books", Toast.LENGTH_SHORT).show()
            }
        }

        editButton.setOnClickListener {
            if (book != null && book!!.userId == userId) {
                Toast.makeText(this, "Edit feature coming soon", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "You can only edit your own books", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfilePicture()
    }

    private fun loadProfilePicture() {
        val picturePath = sharedPrefHelper.getUserProfilePicture()
        if (!picturePath.isNullOrEmpty()) {
            try {
                val bitmap = BitmapFactory.decodeFile(picturePath)
                if (bitmap != null) {
                    profileIconImageView.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                // Keep default icon if image fails to load
            }
        }
    }

    private fun loadBookDetails() {
        book = databaseHelper.getBookById(bookId)
        if (book != null) {
            titleTextView.text = book!!.title
            authorTextView.text = "By: ${book!!.author}"
            descriptionTextView.text = book!!.description
            genreTextView.text = "Genre: ${book!!.genre}"

            if (book!!.isPredefined || book!!.userId != userId) {
                deleteButton.isEnabled = false
                editButton.isEnabled = false
            }
        }
    }

    private fun deleteBook() {
        val success = databaseHelper.deleteBook(bookId)
        if (success) {
            Toast.makeText(this, "Book deleted successfully", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Failed to delete book", Toast.LENGTH_SHORT).show()
        }
    }
}
