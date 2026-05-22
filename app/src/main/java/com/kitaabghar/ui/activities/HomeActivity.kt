package com.kitaabghar.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.widget.addTextChangedListener
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.kitaabghar.R
import com.kitaabghar.data.database.DatabaseHelper
import com.kitaabghar.ui.adapters.BookCardAdapter
import com.kitaabghar.utils.SharedPreferenceHelper
import com.kitaabghar.utils.CartHelper
import android.graphics.BitmapFactory

class HomeActivity : AppCompatActivity() {

    private lateinit var profileIconImageView: ImageView
    private lateinit var cartIconContainer: FrameLayout
    private lateinit var cartBadge: TextView
    private lateinit var welcomeTextView: TextView
    private lateinit var searchEditText: EditText
    private lateinit var booksHeaderTextView: TextView
    private lateinit var userBooksRecyclerView: RecyclerView
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var sharedPrefHelper: SharedPreferenceHelper
    private lateinit var cartHelper: CartHelper
    private var userId: Int = -1
    private var allBooks: List<Any> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        databaseHelper = DatabaseHelper(this)
        sharedPrefHelper = SharedPreferenceHelper(this)
        cartHelper = CartHelper(this)
        userId = sharedPrefHelper.getUserId()

        profileIconImageView = findViewById(R.id.profileIconImageView)
        cartIconContainer = findViewById(R.id.cartIconContainer)
        cartBadge = findViewById(R.id.cartBadge)
        welcomeTextView = findViewById(R.id.welcomeTextView)
        searchEditText = findViewById(R.id.searchEditText)
        booksHeaderTextView = findViewById(R.id.booksHeaderTextView)
        userBooksRecyclerView = findViewById(R.id.userBooksRecyclerView)
        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        val userName = sharedPrefHelper.getUserName()
        welcomeTextView.text = "Welcome, $userName!"

        profileIconImageView.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        cartIconContainer.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        setupUserBooks()
        setupSearch()
        loadProfilePicture()
        updateCartBadge()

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
                    // Already on home, refresh books
                    setupUserBooks()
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
    }

    override fun onResume() {
        super.onResume()
        loadProfilePicture()
        updateCartBadge()
    }

    private fun updateCartBadge() {
        val cartCount = cartHelper.getCartCount()
        if (cartCount > 0) {
            cartBadge.text = cartCount.toString()
            cartBadge.visibility = android.view.View.VISIBLE
        } else {
            cartBadge.visibility = android.view.View.GONE
        }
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

    private fun setupUserBooks() {
        val books = databaseHelper.getUserBooks(userId)
        allBooks = books
        displayBooks(books)
    }

    private fun displayBooks(books: List<Any>) {
        userBooksRecyclerView.layoutManager = LinearLayoutManager(this)
        userBooksRecyclerView.adapter = BookCardAdapter(books as List<com.kitaabghar.data.models.Book>,
            onAddToCart = { book ->
                cartHelper.addToCart(book)
                updateCartBadge()
                Toast.makeText(this, "${book.title} added to cart", Toast.LENGTH_SHORT).show()
            },
            onBookClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book_id", book.id)
                startActivity(intent)
            }
        )
    }

    private fun setupSearch() {
        searchEditText.addTextChangedListener { query ->
            val searchText = query.toString().lowercase()
            if (searchText.isEmpty()) {
                displayBooks(allBooks)
                booksHeaderTextView.text = "My Books"
            } else {
                val filteredBooks = (allBooks as List<com.kitaabghar.data.models.Book>).filter {
                    it.title.lowercase().contains(searchText) ||
                    it.author.lowercase().contains(searchText) ||
                    it.genre.lowercase().contains(searchText)
                }
                displayBooks(filteredBooks)
                booksHeaderTextView.text = "Search Results (${filteredBooks.size})"
            }
        }
    }
}
