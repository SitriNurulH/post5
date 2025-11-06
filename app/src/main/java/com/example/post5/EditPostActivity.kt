package com.example.post5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.post5.databinding.ActivityEditPostBinding

class EditPostActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditPostBinding
    private var imageUri: Uri? = null
    private var postId: Int = -1

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imageUri = it
            binding.ivPreview.setImageURI(it)
            binding.ivPreview.visibility = android.view.View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditPostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadPostData()

        binding.btnTambahGambar.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSimpan.setOnClickListener {
            updatePost()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadPostData() {
        postId = intent.getIntExtra("POST_ID", -1)
        val username = intent.getStringExtra("USERNAME") ?: ""
        val caption = intent.getStringExtra("CAPTION") ?: ""
        val imageRes = intent.getIntExtra("IMAGE_RES", -1)

        binding.etUsername.setText(username)
        binding.etCaption.setText(caption)

        if (imageRes != -1) {
            binding.ivPreview.setImageResource(imageRes)
            binding.ivPreview.visibility = android.view.View.VISIBLE
        }
    }

    private fun updatePost() {
        val username = binding.etUsername.text.toString().trim()
        val caption = binding.etCaption.text.toString().trim()

        if (username.isEmpty() || caption.isEmpty()) {
            Toast.makeText(this, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
            return
        }

        val resultIntent = Intent().apply {
            putExtra("POST_ID", postId)
            putExtra("USERNAME", username)
            putExtra("CAPTION", caption)
            if (imageUri != null) {
                putExtra("IMAGE_URI", imageUri.toString())
            }
        }
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }
}