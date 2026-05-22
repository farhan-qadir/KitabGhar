package com.kitaabghar.ui.adapters

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.kitaabghar.R
import com.kitaabghar.data.models.Book

class BookCardAdapter(
    private val books: List<Book>,
    private val onAddToCart: (Book) -> Unit,
    private val onBookClick: (Book) -> Unit
) : RecyclerView.Adapter<BookCardAdapter.BookCardViewHolder>() {

    inner class BookCardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val bookCoverImageView: ImageView = itemView.findViewById(R.id.bookCoverImageView)
        private val bookTitleTextView: TextView = itemView.findViewById(R.id.bookTitleTextView)
        private val bookAuthorTextView: TextView = itemView.findViewById(R.id.bookAuthorTextView)
        private val addToCartButton: Button = itemView.findViewById(R.id.addToCartButton)

        fun bind(book: Book) {
            bookTitleTextView.text = book.title
            bookAuthorTextView.text = "By: ${book.author}"

            // Load book cover image
            if (!book.coverUrl.isNullOrEmpty()) {
                try {
                    val bitmap = BitmapFactory.decodeFile(book.coverUrl)
                    if (bitmap != null) {
                        bookCoverImageView.setImageBitmap(bitmap)
                    }
                } catch (e: Exception) {
                    bookCoverImageView.setBackgroundColor(itemView.context.getColor(R.color.lightGray))
                }
            }

            addToCartButton.setOnClickListener {
                onAddToCart(book)
            }

            itemView.setOnClickListener {
                onBookClick(book)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookCardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book_card, parent, false)
        return BookCardViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookCardViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount(): Int = books.size
}
