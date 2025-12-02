package com.example.astra

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {
    private var isRePasswordVisible = false
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etRePassword = findViewById<EditText>(R.id.etRePassword)
        val ivRePasswordToggle = findViewById<ImageView>(R.id.ivRePasswordToggle)
        val btnResetPassword = findViewById<AppCompatButton>(R.id.btnResetPassword)
        val ivBack = findViewById<ImageView>(R.id.ivBack)

        ivRePasswordToggle.setOnClickListener {
            isRePasswordVisible = !isRePasswordVisible
            if (isRePasswordVisible) {
                etRePassword.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivRePasswordToggle.setImageResource(R.drawable.ic_visibility)
            } else {
                etRePassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivRePasswordToggle.setImageResource(R.drawable.ic_visibility_off)
            }
            etRePassword.setSelection(etRePassword.text.length)
        }

        btnResetPassword.setOnClickListener {
            val email = etUsername.text.toString().trim()

            // Validation
            if (email.isEmpty()) {
                etUsername.error = "Email is required"
                etUsername.requestFocus()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etUsername.error = "Please enter a valid email"
                etUsername.requestFocus()
                return@setOnClickListener
            }

            // Show loading
            btnResetPassword.isEnabled = false
            btnResetPassword.text = "Sending..."

            // Send password reset email
            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    btnResetPassword.isEnabled = true
                    btnResetPassword.text = "Reset Password"

                    if (task.isSuccessful) {
                        Toast.makeText(
                            this,
                            "Password reset email sent! Check your inbox.",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this,
                            "Failed to send reset email: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        ivBack.setOnClickListener {
            finish()
        }
    }
}
