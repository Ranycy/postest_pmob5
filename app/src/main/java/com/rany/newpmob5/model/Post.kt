package com.rany.post5.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostModel(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val profileUri: String,   // foto profil baru
    val imageUri: String,     // foto postingan
    val caption: String
)
