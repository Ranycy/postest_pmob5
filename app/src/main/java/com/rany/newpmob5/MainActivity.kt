package com.rany.post5

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.rany.post5.adapter.PostAdapter
import com.rany.post5.adapter.StoryAdapter
import com.rany.post5.model.PostModel
import com.rany.post5.model.StoryModel
import android.content.pm.PackageManager

class MainActivity : AppCompatActivity() {

    private lateinit var postAdapter: PostAdapter
    private val posts = mutableListOf<PostModel>()

    private var imageUri: Uri? = null
    private lateinit var imgPreviewGlobal: ImageView

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                imageUri = it
                imgPreviewGlobal.setImageURI(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val storyRecyclerView = findViewById<RecyclerView>(R.id.storyRecyclerView)
        val postRecyclerView = findViewById<RecyclerView>(R.id.postRecyclerView)
        val btnAddPost = findViewById<FloatingActionButton>(R.id.btnAddPost)

        val stories = listOf(
            StoryModel("junghyuk", R.drawable.p1),
            StoryModel("g.eiser", R.drawable.p2),
            StoryModel("shii.yan", R.drawable.p3),
            StoryModel("jiwoo._", R.drawable.p4),
            StoryModel("arshaal", R.drawable.p5),
            StoryModel("lucasz", R.drawable.p6)
        )

        posts.addAll(
            listOf(
                PostModel(
                    0,
                    "avenchen",
                    "android.resource://${packageName}/${R.drawable.c3}",
                    "android.resource://${packageName}/${R.drawable.c1}",
                    "makan bang!"
                ),
                PostModel(
                    0,
                    "itsnoctis",
                    "android.resource://${packageName}/${R.drawable.p7}",
                    "android.resource://${packageName}/${R.drawable.c2}",
                    "a little something for my sunshine.."
                ),
                PostModel(
                    0,
                    "jae.hyng",
                    "android.resource://${packageName}/${R.drawable.p8}",
                    "android.resource://${packageName}/${R.drawable.c5}",
                    "beautiful. fearless. mine. \uD83D\uDDA4"
                ),
                PostModel(
                    0,
                    "sho.",
                    "android.resource://${packageName}/${R.drawable.p9}",
                    "android.resource://${packageName}/${R.drawable.c4}",
                    "dua bocah sengklek sedang menggila _-"
                )
            )
        )

        storyRecyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        storyRecyclerView.adapter = StoryAdapter(stories)

        postRecyclerView.layoutManager = LinearLayoutManager(this)
        postAdapter = PostAdapter(posts, object : PostAdapter.OnPostActionListener {
            override fun onEdit(post: PostModel, position: Int) {
                showEditDialog(post, position)
            }

            override fun onDelete(position: Int) {
                confirmDelete(position)
            }
        })

        postRecyclerView.adapter = postAdapter

        btnAddPost.setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun showEditDialog(post: PostModel, position: Int) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_post, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etCaption = dialogView.findViewById<EditText>(R.id.etCaption)
        val imgPreview = dialogView.findViewById<ImageView>(R.id.imgPreview)
        val btnAddImage = dialogView.findViewById<Button>(R.id.btnAddImage)
        val btnSavePost = dialogView.findViewById<Button>(R.id.btnSavePost)

        etUsername.setText(post.username)
        etCaption.setText(post.caption)
        imgPreview.setImageURI(Uri.parse(post.imageUri))
        imgPreviewGlobal = imgPreview

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnAddImage.setOnClickListener {
            checkPermissionAndPickImage()
        }

        btnSavePost.setOnClickListener {
            val updatedUsername = etUsername.text.toString().trim()
            val updatedCaption = etCaption.text.toString().trim()
            val updatedImageUri = imageUri?.toString() ?: post.imageUri

            val updatedPost = post.copy(
                username = updatedUsername,
                caption = updatedCaption,
                imageUri = updatedImageUri
            )

            posts[position] = updatedPost
            postAdapter.notifyItemChanged(position)
            dialog.dismiss()

            showAlert("Berhasil", "Postingan berhasil diperbarui!")
        }
    }

    private fun showAddPostDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_post, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etCaption = dialogView.findViewById<EditText>(R.id.etCaption)
        val imgPreview = dialogView.findViewById<ImageView>(R.id.imgPreview)
        val btnAddImage = dialogView.findViewById<Button>(R.id.btnAddImage)
        val btnSavePost = dialogView.findViewById<Button>(R.id.btnSavePost)

        imgPreviewGlobal = imgPreview

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnAddImage.setOnClickListener {
            checkPermissionAndPickImage()
        }

        btnSavePost.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty()) {
                Toast.makeText(this, "Lengkapi semua data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val imageUriString =
                imageUri?.toString() ?: "android.resource://${packageName}/${R.drawable.c1}"

            val randomProfileId = when ((1..5).random()) {
                1 -> R.drawable.p1
                2 -> R.drawable.p2
                3 -> R.drawable.p3
                4 -> R.drawable.p4
                else -> R.drawable.p5
            }
            val profileUriString = "android.resource://${packageName}/$randomProfileId"

            val newPost = PostModel(0, username, profileUriString, imageUriString, caption)
            posts.add(0, newPost)
            postAdapter.notifyItemInserted(0)
            dialog.dismiss()

            showAlert("Berhasil", "Postingan baru telah ditambahkan!")
        }
    }

    private fun confirmDelete(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Postingan?")
            .setMessage("Apakah kamu yakin ingin menghapus postingan ini?")
            .setPositiveButton("Ya") { _, _ ->
                posts.removeAt(position)
                postAdapter.notifyItemRemoved(position)
                showAlert("Dihapus", "Postingan telah berhasil dihapus.")
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun checkPermissionAndPickImage() {
        val permission =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                Manifest.permission.READ_MEDIA_IMAGES
            else
                Manifest.permission.READ_EXTERNAL_STORAGE

        if (ContextCompat.checkSelfPermission(this, permission)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(permission), 200)
        } else {
            pickImageLauncher.launch("image/*")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 200 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            pickImageLauncher.launch("image/*")
        } else {
            Toast.makeText(this, "Izin akses galeri ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAlert(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
