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

class CartItemAdapter(
    private val books: List<Book>,
    private val onRemoveFromCart: (Book) -> Unit,
    private val onBookClick: (Book) -> Unit
) : RecyclerView.Adapter<CartItemAdapter.CartItemViewHolder>() {

    inner class CartItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val bookCoverImageView: ImageView = itemView.findViewById(R.id.bookCoverImageView)
        private val bookTitleTextView: TextView = itemView.findViewById(R.id.bookTitleTextView)
        private val bookAuthorTextView: TextView = itemView.findViewById(R.id.bookAuthorTextView)
        private val removeButton: Button = itemView.findViewById(R.id.removeFromCartButton)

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

            removeButton.setOnClickListener {
                onRemoveFromCart(book)
            }

            itemView.setOnClickListener {
                onBookClick(book)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart_book, parent, false)
        return CartItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartItemViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount(): Int = books.size
}
