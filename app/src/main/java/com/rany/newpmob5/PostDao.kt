package com.rany.post5.data

import androidx.room.*
import com.rany.post5.model.PostModel

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY id DESC")
    fun getAllPosts(): List<PostModel>

    @Insert
    fun insertPost(post: PostModel)

    @Update
    fun updatePost(post: PostModel)

    @Delete
    fun deletePost(post: PostModel)
}
