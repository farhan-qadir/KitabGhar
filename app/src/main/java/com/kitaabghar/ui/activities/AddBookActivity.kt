package com.kitaabghar.ui.activities

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.kitaabghar.R
import com.kitaabghar.data.database.DatabaseHelper
import com.kitaabghar.data.models.Book
import com.kitaabghar.utils.SharedPreferenceHelper
import java.io.File
import java.io.FileOutputStream

class AddBookActivity : AppCompatActivity() {

    private lateinit var profileIconImageView: ImageView
    private lateinit var bookCoverImageView: ImageView
    private lateinit var titleEditText: EditText
    private lateinit var authorEditText: EditText
    private lateinit var descriptionEditText: EditText
    private lateinit var genreEditText: EditText
    private lateinit var selectCoverButton: Button
    private lateinit var uploadButton: Button
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var sharedPrefHelper: SharedPreferenceHelper
    private var selectedBookCoverPath: String? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = contentResolver.openInputStream(it)
                val imageFile = File(filesDir, "book_cover_${System.currentTimeMillis()}.jpg")
                val outputStream = FileOutputStream(imageFile)
                inputStream?.copyTo(outputStream)
                outputStream.close()
                inputStream?.close()

                selectedBookCoverPath = imageFile.absolutePath
                val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
                bookCoverImageView.setImageBitmap(bitmap)
                Toast.makeText(this, "Cover selected", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to load image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_book)

        databaseHelper = DatabaseHelper(this)
        sharedPrefHelper = SharedPreferenceHelper(this)

        profileIconImageView = findViewById(R.id.profileIconImageView)
        bookCoverImageView = findViewById(R.id.bookCoverImageView)
        titleEditText = findViewById(R.id.titleEditText)
        authorEditText = findViewById(R.id.authorEditText)
        descriptionEditText = findViewById(R.id.descriptionEditText)
        genreEditText = findViewById(R.id.genreEditText)
        selectCoverButton = findViewById(R.id.selectCoverButton)
        uploadButton = findViewById(R.id.uploadButton)
        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        bottomNavigationView.selectedItemId = R.id.nav_add_book

        profileIconImageView.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        loadProfilePicture()

        selectCoverButton.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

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
                    true
                }
                R.id.nav_profile -> {
                    drawerLayout.openDrawer(GravityCompat.START)
                    true
                }
                else -> false
            }
        }

        uploadButton.setOnClickListener {
            val title = titleEditText.text.toString().trim()
            val author = authorEditText.text.toString().trim()
            val genre = genreEditText.text.toString().trim()
            val description = descriptionEditText.text.toString().trim()

            when {
                title.isEmpty() -> {
                    Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show()
                }
                author.isEmpty() -> {
                    Toast.makeText(this, "Author cannot be empty", Toast.LENGTH_SHORT).show()
                }
                genre.isEmpty() -> {
                    Toast.makeText(this, "Genre cannot be empty", Toast.LENGTH_SHORT).show()
                }
                description.isEmpty() -> {
                    Toast.makeText(this, "Description cannot be empty", Toast.LENGTH_SHORT).show()
                }
                selectedBookCoverPath.isNullOrEmpty() -> {
                    Toast.makeText(this, "Please select a book cover", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    uploadBook(title, author, genre, description, selectedBookCoverPath!!)
                }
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

    private fun uploadBook(title: String, author: String, genre: String, description: String, coverPath: String) {
        val userId = sharedPrefHelper.getUserId()
        val book = Book(
            title = title,
            author = author,
            description = description,
            genre = genre,
            userId = userId,
            isPredefined = false,
            coverUrl = coverPath
        )

        val success = databaseHelper.addBook(book)
        if (success) {
            Toast.makeText(this, "Book uploaded successfully", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Failed to upload book", Toast.LENGTH_SHORT).show()
        }
    }
}
