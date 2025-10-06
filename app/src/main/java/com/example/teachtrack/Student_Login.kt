package com.example.teachtrack

import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.jvm.java

class Student_Login : AppCompatActivity() {

    private lateinit var entPhEmailStudent: EditText
    private lateinit var entPasswordStudent: EditText

    private lateinit var btnLogInStudent: Button
    private lateinit var btnSignUpStudent: Button

    private var loadingBar: AlertDialog?=null

    var firebaseAuth=FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_login)

        entPhEmailStudent=findViewById(R.id.entPhEmailStudent)
        entPasswordStudent=findViewById(R.id.entPasswordStudent)
        btnLogInStudent=findViewById(R.id.btnLogInStudent)
        btnSignUpStudent=findViewById(R.id.btngoToRegisStudent)

        btnLogInStudent.setOnClickListener {
            if(valideInput()){
                studentLogin()
            }else{
                Toast.makeText(this,"Failed to Login",Toast.LENGTH_LONG).show()
            }
        }
        btnSignUpStudent.setOnClickListener {
            startActivity(Intent(this, Student_Registration::class.java))
            finish()
        }
    }
    private fun studentLogin() {
        showLoadingDialog()

        val email = entPhEmailStudent.text.toString().trim()
        val password = entPasswordStudent.text.toString().trim()

        firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = firebaseAuth.currentUser
                if (user != null) {
                    if (!user.isEmailVerified) {
                        hideLoadingDialog()
                        Toast.makeText(this, "Please verify your email address", Toast.LENGTH_LONG).show()
                        firebaseAuth.signOut()
                    } else {
                        // Check Firestore approval
                        FirebaseFirestore.getInstance().collection("Students")
                            .document(user.uid)
                            .get()
                            .addOnSuccessListener { document ->
                                hideLoadingDialog()
                                if (document.exists()) {
                                    val isApproved = document.getBoolean("isApproved")
                                    if (isApproved == true) {
                                        Toast.makeText(this, "Login Successful", Toast.LENGTH_LONG).show()
                                        startActivity(Intent(this, MainActivity::class.java))
                                        finish()
                                    } else {
                                        showAlertDialog(
                                            "Approval Pending",
                                            "Your registration is pending admin approval. Please try again later."
                                        )
                                        firebaseAuth.signOut()
                                    }
                                } else {
                                    Toast.makeText(this, "User Not Found", Toast.LENGTH_LONG).show()
                                    firebaseAuth.signOut()
                                }
                            }
                            .addOnFailureListener {
                                hideLoadingDialog()
                                Toast.makeText(this, "Login Failed: ${it.message}", Toast.LENGTH_LONG).show()
                            }
                    }
                } else {
                    hideLoadingDialog()
                    Toast.makeText(this, "Login failed: User not found", Toast.LENGTH_LONG).show()
                }
            } else {
                hideLoadingDialog()
                Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun valideInput(): Boolean {
        val email = entPhEmailStudent.text.toString().trim()
        val password = entPasswordStudent.text.toString().trim()

        if(email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            entPhEmailStudent.setError("Invalid Email")
            entPhEmailStudent.requestFocus()
            return false
        }
        if(password.isEmpty() || password.length<6) {
           entPasswordStudent.setError("Password is not Match")
            entPasswordStudent.requestFocus()
            return false
        }
        return true
    }
    private fun showLoadingDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_loading, null)
        loadingBar = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        loadingBar?.show()
    }

    private fun hideLoadingDialog() {
        loadingBar?.dismiss()
    }
    private fun showAlertDialog(title: String, message: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(title)
        builder.setMessage(message)
        builder.setPositiveButton("OK", null)
        builder.show()
    }
}