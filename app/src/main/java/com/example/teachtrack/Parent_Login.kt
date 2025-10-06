package com.example.teachtrack

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Parent_Login : AppCompatActivity() {

    private lateinit var entPasswordParent: EditText
    private lateinit var entPhEmailParent: EditText
    private lateinit var btnParentLogin: Button
    private lateinit var btnParentSignUp: Button

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var fireStore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_parent_login)

        entPasswordParent = findViewById(R.id.entPasswordParent)
        entPhEmailParent = findViewById(R.id.entPhEmailParent)
        btnParentLogin = findViewById(R.id.btnLogInParent)
        btnParentSignUp = findViewById(R.id.btngoToRegisParent)

        firebaseAuth = FirebaseAuth.getInstance()

        btnParentLogin.setOnClickListener {
            if (valideInput()) {
                ParentLogin()
            }
        }

        btnParentSignUp.setOnClickListener {
            startActivity(Intent(this, Parent_Registration::class.java))
            finish()

        }

        cheackParentState()

    }

    private fun ParentLogin() {
        val email = entPhEmailParent.text.toString()
        val password = entPasswordParent.text.toString()

        firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                if(firebaseAuth.currentUser?.isEmailVerified==true){
                    startActivity(Intent(this, Parent_Dashboard::class.java))
                    Toast.makeText(this, "Successfully Login", Toast.LENGTH_LONG).show()
                    finish()
                }
                else {
                    Toast.makeText(this, "Please Verify Your Email", Toast.LENGTH_LONG).show()
                    firebaseAuth.signOut()
                }
            } else {
                val errorMessage = when (task.exception?.message) {
                    "There is no user record corresponding to this identifier." -> "User not found. Please sign up."
                    "The password is invalid or the user does not have a password." -> "Incorrect password. Please try again."
                    "A network error (such as timeout, interrupted connection or unreachable host) has occurred." -> "Network error. Please check your connection."
                    else -> "Login failed. Please try again."
                }
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }
    private fun valideInput(): Boolean {
        val email = entPhEmailParent.text.toString().trim()
        val password = entPasswordParent.text.toString().trim()

        if(email.isEmpty()){
            entPhEmailParent.error="Enter Email"
            entPhEmailParent.requestFocus()
            return false
        }
        if(password.isEmpty()){
            entPasswordParent.error="Enter Password"
            entPasswordParent.requestFocus()
            return false
        }
        return true

    }
    private fun cheackParentState() {
        val currentUser = firebaseAuth.currentUser
        if (currentUser != null) {
            if (currentUser.isEmailVerified) {
                startActivity(Intent(this, Parent_Dashboard::class.java))
                finish()
            }
        }
    }
}