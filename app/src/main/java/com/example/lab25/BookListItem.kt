package com.example.lab25

import android.os.Parcelable
import kotlinx.parcelize.Parcelize


sealed class BookListItem {
    data class Header(val title: String) : BookListItem()
    @Parcelize
    data class Book(
        val id: Int,
        val title: String,
        val author: String,
        val isRead: Boolean
    ) : BookListItem(), Parcelable
}