package com.kitaabghar.ui.activities

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kitaabghar.R
import com.kitaabghar.data.database.DatabaseHelper
import com.kitaabghar.utils.SharedPreferenceHelper

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var currentPasswordEditText: EditText
    private lateinit var newPasswordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var changeButton: Button
    private lateinit var cancelButton: Button
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var sharedPrefHelper: SharedPreferenceHelper
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        databaseHelper = DatabaseHelper(this)
        sharedPrefHelper = SharedPreferenceHelper(this)
        userId = sharedPrefHelper.getUserId()

        currentPasswordEditText = findViewById(R.id.currentPasswordEditText)
        newPasswordEditText = findViewById(R.id.newPasswordEditText)
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText)
        changeButton = findViewById(R.id.changeButton)
        cancelButton = findViewById(R.id.cancelButton)

        changeButton.setOnClickListener {
            val currentPassword = currentPasswordEditText.text.toString()
            val newPassword = newPasswordEditText.text.toString()
            val confirmPassword = confirmPasswordEditText.text.toString()

            when {
                currentPassword.isEmpty() -> {
                    Toast.makeText(this, "Current password cannot be empty", Toast.LENGTH_SHORT).show()
                }
                newPassword.isEmpty() -> {
                    Toast.makeText(this, "New password cannot be empty", Toast.LENGTH_SHORT).show()
                }
                newPassword.length < 6 -> {
                    Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                }
                newPassword != confirmPassword -> {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    changePassword(currentPassword, newPassword)
                }
            }
        }

        cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun changePassword(currentPassword: String, newPassword: String) {
        val user = databaseHelper.getUserById(userId)
        if (user != null && user.password == currentPassword) {
            val success = databaseHelper.updateUserPassword(userId, newPassword)
            if (success) {
                Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to change password", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show()
        }
    }
}
