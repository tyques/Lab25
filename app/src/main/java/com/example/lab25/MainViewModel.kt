package com.example.lab25

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.lab25.db.AppDatabase
import com.example.lab25.db.BookEntity
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).bookDao()

    val data: LiveData<List<BookEntity>>
        get() = dao.getBookList()


    fun changeBookInfo(book: BookListItem.Book) {
        viewModelScope.launch {
            val newBook = BookEntity(
                id = book.id,
                title = book.title,
                author = book.author,
                isRead = book.isRead
            )
            dao.addBook(newBook)
        }
    }

    fun addBook(title: String, author: String, isRead: Boolean) {
        viewModelScope.launch {
            val newBook = BookEntity(
                title = title,
                author = author,
                isRead = isRead
            )
            dao.addBook(newBook)
        }
    }

    fun removeBook(bookId: Int) {
        viewModelScope.launch {
            dao.deleteBook(bookId)
        }
    }


}