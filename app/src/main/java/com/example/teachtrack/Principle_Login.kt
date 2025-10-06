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

class Principle_Login : AppCompatActivity() {

    private lateinit var entPasswordPrinciple: EditText
    private lateinit var entPhEmailPrinciple: EditText
    private lateinit var btnLogInPrinciple: Button
    private lateinit var btnSignUpPrinciple: Button

    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_principle_login)

        entPhEmailPrinciple=findViewById(R.id.entPhEmailPrinciple)
        entPasswordPrinciple=findViewById(R.id.entPasswordPrinciple)
        btnLogInPrinciple=findViewById(R.id.btnLogInPrinciple)
        btnSignUpPrinciple=findViewById(R.id.btngoToRegisPrinciple)

        firebaseAuth=FirebaseAuth.getInstance()

        btnLogInPrinciple.setOnClickListener {
            if(valideInput()){
                PrincipleLogin()
            }else{
                Toast.makeText(this,"Failed to Login",Toast.LENGTH_LONG).show()
            }
        }
        btnSignUpPrinciple.setOnClickListener {
            startActivity(Intent(this, Principle_Registration::class.java))
            finish()
        }

    }
    private fun PrincipleLogin() {
        val email=entPhEmailPrinciple.text.toString().trim()
        val password=entPasswordPrinciple.text.toString().trim()

        firebaseAuth.signInWithEmailAndPassword(email,password).addOnCompleteListener { task->
            if(task.isSuccessful){
                if(firebaseAuth.currentUser?.isEmailVerified==true){
                    startActivity(Intent(this, Principle_Dashbord::class.java))
                    Toast.makeText(this,"Successfully Login",Toast.LENGTH_LONG).show()
                    finish()
                }
                else{
                    Toast.makeText(this,"Please Verify Your Email",Toast.LENGTH_LONG).show()
                    firebaseAuth.signOut()
                }
            }else{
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
        val email=entPhEmailPrinciple.text.toString().trim()
        val password=entPasswordPrinciple.text.toString().trim()

        if(email.isEmpty()){
            entPhEmailPrinciple.error="Enter Email"
            entPhEmailPrinciple.requestFocus()
            return false
        }
        if(password.isEmpty()){
            entPasswordPrinciple.error="Enter Password"
            entPasswordPrinciple.requestFocus()
            return false
        }
        return true

    }
}