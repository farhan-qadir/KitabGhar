package com.kitaabghar.ui.activities

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.kitaabghar.R
import com.kitaabghar.ui.adapters.BookCardAdapter
import com.kitaabghar.ui.adapters.CartItemAdapter
import com.kitaabghar.utils.SharedPreferenceHelper
import com.kitaabghar.utils.CartHelper
import android.graphics.BitmapFactory
import android.content.Intent

class CartActivity : AppCompatActivity() {

    private lateinit var cartRecyclerView: RecyclerView
    private lateinit var emptyCartTextView: TextView
    private lateinit var cartTotalTextView: TextView
    private lateinit var checkoutButton: Button
    private lateinit var clearCartButton: Button
    private lateinit var profileIconImageView: ImageView
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var cartContainerLayout: android.widget.LinearLayout
    private lateinit var cartHelper: CartHelper
    private lateinit var sharedPrefHelper: SharedPreferenceHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        cartHelper = CartHelper(this)
        sharedPrefHelper = SharedPreferenceHelper(this)

        cartRecyclerView = findViewById(R.id.cartRecyclerView)
        emptyCartTextView = findViewById(R.id.emptyCartTextView)
        cartTotalTextView = findViewById(R.id.cartTotalTextView)
        checkoutButton = findViewById(R.id.checkoutButton)
        clearCartButton = findViewById(R.id.clearCartButton)
        profileIconImageView = findViewById(R.id.profileIconImageView)
        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)
        cartContainerLayout = findViewById(R.id.cartContainerLayout)

        profileIconImageView.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        setupCartItems()
        setupButtons()
        loadProfilePicture()
        setupNavigation()
    }

    override fun onResume() {
        super.onResume()
        setupCartItems()
        loadProfilePicture()
    }

    private fun setupCartItems() {
        val cartItems = cartHelper.getCartItems()

        if (cartItems.isEmpty()) {
            emptyCartTextView.visibility = android.view.View.VISIBLE
            cartContainerLayout.visibility = android.view.View.GONE
            checkoutButton.isEnabled = false
            clearCartButton.isEnabled = false
        } else {
            emptyCartTextView.visibility = android.view.View.GONE
            cartContainerLayout.visibility = android.view.View.VISIBLE
            checkoutButton.isEnabled = true
            clearCartButton.isEnabled = true

            cartRecyclerView.layoutManager = LinearLayoutManager(this)
            cartRecyclerView.adapter = CartItemAdapter(cartItems,
                onRemoveFromCart = { book ->
                    cartHelper.removeFromCart(book.id)
                    setupCartItems()
                    Toast.makeText(this, "${book.title} removed from cart", Toast.LENGTH_SHORT).show()
                },
                onBookClick = { book ->
                    val intent = Intent(this, BookDetailActivity::class.java)
                    intent.putExtra("book_id", book.id)
                    startActivity(intent)
                }
            )

            cartTotalTextView.text = "Total Items: ${cartItems.size}"
        }
    }

    private fun setupButtons() {
        checkoutButton.setOnClickListener {
            Toast.makeText(this, "Proceeding to checkout with ${cartHelper.getCartCount()} items...", Toast.LENGTH_SHORT).show()
            // TODO: Implement actual checkout flow
        }

        clearCartButton.setOnClickListener {
            cartHelper.clearCart()
            setupCartItems()
            Toast.makeText(this, "Cart cleared", Toast.LENGTH_SHORT).show()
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

    private fun setupNavigation() {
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
    }
}
