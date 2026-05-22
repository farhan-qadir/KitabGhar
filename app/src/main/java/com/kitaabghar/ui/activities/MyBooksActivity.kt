package com.kitaabghar.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.kitaabghar.R
import com.kitaabghar.data.database.DatabaseHelper
import com.kitaabghar.ui.adapters.BookAdapter
import com.kitaabghar.utils.SharedPreferenceHelper

class MyBooksActivity : AppCompatActivity() {

    private lateinit var booksRecyclerView: RecyclerView
    private lateinit var emptyTextView: TextView
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var sharedPrefHelper: SharedPreferenceHelper
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_books)

        databaseHelper = DatabaseHelper(this)
        sharedPrefHelper = SharedPreferenceHelper(this)
        userId = sharedPrefHelper.getUserId()

        booksRecyclerView = findViewById(R.id.booksRecyclerView)
        emptyTextView = findViewById(R.id.emptyTextView)

        setupBooks()
    }

    private fun setupBooks() {
        val books = databaseHelper.getUserBooks(userId)
        
        if (books.isEmpty()) {
            emptyTextView.visibility = android.view.View.VISIBLE
            booksRecyclerView.visibility = android.view.View.GONE
        } else {
            emptyTextView.visibility = android.view.View.GONE
            booksRecyclerView.visibility = android.view.View.VISIBLE
            booksRecyclerView.layoutManager = LinearLayoutManager(this)
            booksRecyclerView.adapter = BookAdapter(books) { book ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book_id", book.id)
                startActivity(intent)
            }
        }
    }
}
