package com.rany.post5.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.rany.post5.R
import com.rany.post5.model.PostModel

class PostAdapter(
    private val posts: MutableList<PostModel>,
    private val listener: OnPostActionListener
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    interface OnPostActionListener {
        fun onEdit(post: PostModel, position: Int)
        fun onDelete(position: Int)
    }

    inner class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val profileImage: ImageView = view.findViewById(R.id.profileImage)
        val postImage: ImageView = view.findViewById(R.id.postImage)
        val postUsername: TextView = view.findViewById(R.id.postUsername)
        val postCaption: TextView = view.findViewById(R.id.postCaption)
        val optionMenu: ImageView = view.findViewById(R.id.optionMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        holder.postUsername.text = post.username
        holder.postCaption.text = post.caption

        // foto postingan
        holder.postImage.setImageURI(Uri.parse(post.imageUri))

        // foto profil
        try {
            holder.profileImage.setImageURI(Uri.parse(post.profileUri))
        } catch (e: Exception) {
            holder.profileImage.setImageResource(R.drawable.ic_launcher_foreground)
        }

        holder.optionMenu.setOnClickListener { v ->
            val popup = PopupMenu(v.context, v)
            popup.inflate(R.menu.post_menu)
            popup.setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.edit_post -> {
                        listener.onEdit(post, position)
                        true
                    }
                    R.id.delete_post -> {
                        listener.onDelete(position)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun getItemCount(): Int = posts.size
}
