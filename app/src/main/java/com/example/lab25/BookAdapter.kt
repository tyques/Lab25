package com.example.lab25

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.example.lab25.databinding.BookItemBinding
import com.example.lab25.databinding.HeaderBinding


class BookAdapter() : RecyclerView.Adapter<ViewHolder>() {

    lateinit var onItemClickListener: ((BookListItem.Book) -> Unit)

    var booksItems: List<BookListItem> = ArrayList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }
        get() {
            return ArrayList(field)
        }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_BOOK = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (booksItems[position]) {
            is BookListItem.Header -> TYPE_HEADER
            is BookListItem.Book -> TYPE_BOOK
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> {
                val binding = HeaderBinding.inflate(inflater, parent, false)
                HeaderViewHolder(binding)
            }

            TYPE_BOOK -> {
                val binding = BookItemBinding.inflate(inflater, parent, false)
                BookViewHolder(binding)
            }

            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> {
                val headerItem = booksItems[position] as BookListItem.Header
                holder.bind(headerItem)
            }

            is BookViewHolder -> {
                val bookItem = booksItems[position] as BookListItem.Book
                holder.bind(bookItem)
            }
        }
    }

    override fun getItemCount(): Int = booksItems.size

    inner class HeaderViewHolder(private val binding: HeaderBinding) :
        ViewHolder(binding.root) {

        fun bind(header: BookListItem.Header) {
            binding.tvHeader.text = header.title
        }
    }

    inner class BookViewHolder(private val binding: BookItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(book: BookListItem.Book) {
            binding.root.setOnClickListener {
                onItemClickListener(book)
            }
            binding.tvBookTitle.text = book.title
            binding.tvAuthor.text = book.author

            if (book.isRead) {
                binding.imageView.setImageResource(R.drawable.book_read)
            } else {
                binding.imageView.setImageResource(R.drawable.book_unread)
            }
        }
    }
}