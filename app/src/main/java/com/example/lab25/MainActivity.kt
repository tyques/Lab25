package com.example.lab25

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.lab25.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), BookItemDialogFragment.OnDialogClickListener {

    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    private val viewModel by lazy {
        ViewModelProvider(this)[MainViewModel::class.java]
    }

    private val adapter = BookAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setupRV()
        setOnClickListeners()

        observeViewModel()

    }

    private fun setOnClickListeners() {
        binding.fabAddBook.setOnClickListener {
            BookItemDialogFragment.addDialogFragment().show(supportFragmentManager, null)
        }
    }

    private fun setupRV() {
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT + ItemTouchHelper.RIGHT
        ) {
            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                val position = viewHolder.absoluteAdapterPosition
                if (position == RecyclerView.NO_POSITION) {
                    return 0
                }

                val item = adapter.booksItems[position]

                return if (item is BookListItem.Book) {
                    val swipeFlags = ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
                    makeMovementFlags(0, swipeFlags)
                } else {
                    makeMovementFlags(0, 0)
                }
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.absoluteAdapterPosition

                if (position != RecyclerView.NO_POSITION) {
                    val item = adapter.booksItems[position]

                    if (item is BookListItem.Book) {
                        viewModel.removeBook(item.id)
                    }
                }
            }
        }
        val swipeHelper = ItemTouchHelper(swipeCallback)
        swipeHelper.attachToRecyclerView(binding.rvBooks)
        binding.rvBooks.adapter = adapter
        adapter.onItemClickListener = {
            BookItemDialogFragment.editDialogFragment(it).show(supportFragmentManager, null)
        }
    }

    private fun observeViewModel() {
        viewModel.data.observe(this) {
            val list = ArrayList<BookListItem>()

            var addedReadTitle = false
            var addedUnreadTitle = false

            for (book in it) {
                if (!addedUnreadTitle && !book.isRead) {
                    list.add(BookListItem.Header("Новые:"))
                    addedUnreadTitle = true
                }
                if (!addedReadTitle && book.isRead) {
                    list.add(BookListItem.Header("Прочитано:"))
                    addedReadTitle = true
                }
                list.add(
                    BookListItem.Book(
                        id = book.id,
                        title = book.title,
                        author = book.author,
                        isRead = book.isRead
                    )
                )
            }
            adapter.booksItems = list
        }
    }

    override fun onItemAdd(title: String, author: String, isRead: Boolean) {
        viewModel.addBook(title, author, isRead)
    }

    override fun onItemEdit(book: BookListItem.Book) {
        viewModel.changeBookInfo(book)
    }
}