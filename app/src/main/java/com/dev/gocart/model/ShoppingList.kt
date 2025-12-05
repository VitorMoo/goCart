package com.dev.gocart.model

import android.os.Parcelable
import com.google.firebase.firestore.DocumentId
import kotlinx.parcelize.Parcelize

@Parcelize
data class ShoppingList(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val userId: String = "",
    val imageUrl: String = ""
) : Parcelable
