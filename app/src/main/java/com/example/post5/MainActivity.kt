package com.example.post5

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.post5.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter
    private val posts = mutableListOf<Post>()
    private val stories = mutableListOf<Story>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStories()
        setupPosts()
        setupRecyclerViews()

        binding.fabAddPost.setOnClickListener {
            val intent = Intent(this, AddPostActivity::class.java)
            addPostLauncher.launch(intent)
        }
    }

    private fun setupStories() {
        stories.apply {
            add(Story("intan_dwi", R.drawable.profile1_background))
            add(Story("minda_04", R.drawable.profile2_background))
            add(Story("rubi_community", R.drawable.profile3_background))
            add(Story("rizka", R.drawable.profile4_background))
            add(Story("amanda", R.drawable.profile5_background))
            add(Story("yorsyd", R.drawable.profile1_background))
            add(Story("sarah", R.drawable.profile2_background))
        }
    }

    private fun setupPosts() {
        posts.apply {
            add(Post(
                1,
                "intan_dwi",
                R.drawable.profile1_background,
                R.drawable.post1_background,
                "Liburan ke pantai 🏖️"
            ))
            add(Post(
                2,
                "minda_04",
                R.drawable.profile2_background,
                R.drawable.post2_background,
                "Hari yang menyenangkan! ☀️"
            ))
            add(Post(
                3,
                "rubi_community",
                R.drawable.profile3_background,
                R.drawable.post3_background,
                "Edukasi anak SD 💚"
            ))
        }
    }

    private fun setupRecyclerViews() {
        // Setup story RecyclerView (horizontal)
        storyAdapter = StoryAdapter(stories)
        binding.rvStories.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = storyAdapter
        }

        // Setup post RecyclerView (vertical)
        postAdapter = PostAdapter(
            posts,
            onEditClick = { post -> editPost(post) },
            onDeleteClick = { post -> deletePost(post) }
        )
        binding.rvPosts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
        }
    }

    private fun editPost(post: Post) {
        val intent = Intent(this, EditPostActivity::class.java).apply {
            putExtra("POST_ID", post.id)
            putExtra("USERNAME", post.username)
            putExtra("CAPTION", post.caption)
            putExtra("IMAGE_RES", post.imageRes)
        }
        editPostLauncher.launch(intent)
    }

    private fun deletePost(post: Post) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Post")
            .setMessage("Apakah Anda yakin ingin menghapus post ini?")
            .setPositiveButton("Hapus") { _, _ ->
                val position = posts.indexOf(post)
                posts.remove(post)
                postAdapter.notifyItemRemoved(position)
                Toast.makeText(this, "Post dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private val addPostLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val username = result.data?.getStringExtra("USERNAME") ?: ""
            val caption = result.data?.getStringExtra("CAPTION") ?: ""
            val imageUri = result.data?.getStringExtra("IMAGE_URI") ?: ""

            if (username.isNotEmpty() && caption.isNotEmpty() && imageUri.isNotEmpty()) {
                val newPost = Post(
                    posts.size + 1,
                    username,
                    R.drawable.profile1_background,
                    R.drawable.post1_background, // In real app, save imageUri
                    caption
                )
                posts.add(0, newPost)
                postAdapter.notifyItemInserted(0)
                binding.rvPosts.scrollToPosition(0)
                Toast.makeText(this, "Post berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val editPostLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val postId = result.data?.getIntExtra("POST_ID", -1) ?: -1
            val username = result.data?.getStringExtra("USERNAME") ?: ""
            val caption = result.data?.getStringExtra("CAPTION") ?: ""

            val post = posts.find { it.id == postId }
            post?.let {
                it.username = username
                it.caption = caption
                postAdapter.notifyItemChanged(posts.indexOf(it))
                Toast.makeText(this, "Post diperbarui", Toast.LENGTH_SHORT).show()
            }
        }
    }
}