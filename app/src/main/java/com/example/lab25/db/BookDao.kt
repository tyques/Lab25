package com.example.lab25.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BookDao {

    @Query("SELECT * FROM books ORDER BY isRead ASC")
    fun getBookList(): LiveData<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id=:bookId LIMIT 1")
    fun getBookById(bookId: Int): BookEntity

    @Query("DELETE FROM books WHERE id=:bookId")
    suspend fun deleteBook(bookId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBook(note: BookEntity)
}