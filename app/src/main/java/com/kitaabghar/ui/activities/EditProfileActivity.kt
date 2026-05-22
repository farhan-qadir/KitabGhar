package com.kitaabghar.ui.activities

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.kitaabghar.R
import com.kitaabghar.data.database.DatabaseHelper
import com.kitaabghar.utils.SharedPreferenceHelper
import java.io.File
import java.io.FileOutputStream

class EditProfileActivity : AppCompatActivity() {

    private lateinit var nameEditText: EditText
    private lateinit var profileImageView: ImageView
    private lateinit var changePhotoButton: Button
    private lateinit var updateButton: Button
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var sharedPrefHelper: SharedPreferenceHelper
    private var userId: Int = -1
    private var selectedImagePath: String? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = contentResolver.openInputStream(it)
                val imageFile = File(filesDir, "profile_${userId}_${System.currentTimeMillis()}.jpg")
                val outputStream = FileOutputStream(imageFile)
                inputStream?.copyTo(outputStream)
                outputStream.close()
                inputStream?.close()
                
                selectedImagePath = imageFile.absolutePath
                val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
                profileImageView.setImageBitmap(bitmap)
                Toast.makeText(this, "Photo selected. Click Save to confirm.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to load image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        databaseHelper = DatabaseHelper(this)
        sharedPrefHelper = SharedPreferenceHelper(this)
        userId = sharedPrefHelper.getUserId()

        nameEditText = findViewById(R.id.nameEditText)
        profileImageView = findViewById(R.id.profileImageView)
        changePhotoButton = findViewById(R.id.changePhotoButton)
        updateButton = findViewById(R.id.updateButton)
        //edit profile
        val user = databaseHelper.getUserById(userId)
        if (user != null) {
            nameEditText.setText(user.name)
            if (!user.profilePicture.isNullOrEmpty()) {
                val bitmap = BitmapFactory.decodeFile(user.profilePicture)
                profileImageView.setImageBitmap(bitmap)
                selectedImagePath = user.profilePicture
            }
        }

        changePhotoButton.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        updateButton.setOnClickListener {
            val newName = nameEditText.text.toString().trim()
            if (newName.isEmpty()) {
                Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show()
            } else {
                var success = true
                
                // Update name
                if (!databaseHelper.updateUserName(userId, newName)) {
                    success = false
                } else {
                    sharedPrefHelper.setUserName(newName)
                }
                
                // Update profile picture if changed
                if (selectedImagePath != null && selectedImagePath?.isNotEmpty() == true) {
                    if (!databaseHelper.updateUserProfilePicture(userId, selectedImagePath)) {
                        success = false
                    } else {
                        sharedPrefHelper.setUserProfilePicture(selectedImagePath)
                    }
                }
                
                if (success) {
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
