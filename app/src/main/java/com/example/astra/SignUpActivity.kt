package com.example.astra

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.firebase.auth.FirebaseAuth

class SignUpActivity : AppCompatActivity() {
    private var isRePasswordVisible = false
    private lateinit var auth: FirebaseAuth
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etRePassword = findViewById<EditText>(R.id.etRePassword)
        val ivRePasswordToggle = findViewById<ImageView>(R.id.ivRePasswordToggle)
        val btnSignUp = findViewById<AppCompatButton>(R.id.btnSignUp)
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

        btnSignUp.setOnClickListener {
            val email = etUsername.text.toString().trim()
            val password = etPassword.text.toString()
            val rePassword = etRePassword.text.toString()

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

            if (password.isEmpty()) {
                etPassword.error = "Password is required"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            if (password.length < 6) {
                etPassword.error = "Password must be at least 6 characters"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            if (password != rePassword) {
                etRePassword.error = "Passwords do not match"
                etRePassword.requestFocus()
                return@setOnClickListener
            }

            // Show loading
            btnSignUp.isEnabled = false
            btnSignUp.text = "Signing up..."

            // Create user with Firebase
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    btnSignUp.isEnabled = true
                    btnSignUp.text = "Sign up"

                    if (task.isSuccessful) {
                        Toast.makeText(
                            this,
                            "Account created successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish() // Go back to login
                    } else {
                        Toast.makeText(
                            this,
                            "Sign up failed: ${task.exception?.message}",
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
