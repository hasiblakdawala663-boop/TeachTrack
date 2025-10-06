package com.example.teachtrack

import android.app.AlertDialog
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
import kotlin.jvm.java

class Teacher_Login : AppCompatActivity() {

    private lateinit var entPhEmailTeacher: EditText
    private lateinit var entPasswordTeacher: EditText
    private lateinit var btnLogInTeacher: Button
    private lateinit var btnGoToRegisTeacher: Button

    private var loadingBar: AlertDialog?=null

    var firebaseAuth= FirebaseAuth.getInstance()
    var fireStore= FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_teacher_login)

        entPhEmailTeacher=findViewById(R.id.entPhEmailTeacher)
        entPasswordTeacher=findViewById(R.id.entPasswordTeacher)
        btnLogInTeacher=findViewById(R.id.btnLogInTeacher)
        btnGoToRegisTeacher=findViewById(R.id.btngoToRegisTeacher)

        btnLogInTeacher.setOnClickListener {
            if(valiedInput()){
                TeacherLogin()
            }else{
                Toast.makeText(this,"Failed to Login",Toast.LENGTH_LONG).show()

            }
        }
        btnGoToRegisTeacher.setOnClickListener {
            val intent=Intent(this,Teacher_Registration::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun TeacherLogin() {
        showLoadingDialog()
        val email = entPhEmailTeacher.text.toString().trim()
        val password = entPasswordTeacher.text.toString().trim()

        firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if(task.isSuccessful){
                val user=firebaseAuth.currentUser
                if(user!=null){
                    if(!user.isEmailVerified){
                        hideLoadingDialog()
                        Toast.makeText(this,"Please Verify Your Email",Toast.LENGTH_LONG).show()
                        firebaseAuth.signOut()
                    }else{
                        fireStore.collection("Teachers")
                            .document(user.uid)
                            .get()
                            .addOnSuccessListener{ document->
                                hideLoadingDialog()
                                if(document.exists()){
                                    val isApproved=document.getBoolean("isApproved")
                                    if(isApproved==true){
                                        Toast.makeText(this,"Login Successful",Toast.LENGTH_LONG).show()
                                        startActivity(Intent(this, Teacher_Dashborad::class.java))
                                        finish()
                                    }else{
                                        showAlertDialog(
                                            "Approval Pending",
                                            "Your registration is pending admin approval. Please try again later."
                                        )
                                        firebaseAuth.signOut()
                                    }
                                }else{
                                    Toast.makeText(this,"User Not Found",Toast.LENGTH_LONG).show()
                                    firebaseAuth.signOut()
                                }
                            }.addOnFailureListener {
                                hideLoadingDialog()
                                Toast.makeText(this,"Login Failed: ${it.message}",Toast.LENGTH_LONG).show()
                            }
                    }
                }
            }else{
                hideLoadingDialog()
                Toast.makeText(this,"Login Failed(task.exception?.message)",Toast.LENGTH_LONG).show()
            }
        }

    }

    private fun valiedInput(): Boolean {

        val email=entPhEmailTeacher.text.toString().trim()
        val password=entPasswordTeacher.text.toString().trim()

        if(email.isEmpty()){
            Toast.makeText(this,"Enter Email",Toast.LENGTH_LONG).show()
            return false
        }
        if(password.isEmpty()){
            Toast.makeText(this,"Enter Password",Toast.LENGTH_LONG).show()
            return false
        }
        if(!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            Toast.makeText(this,"Enter Valied Email",Toast.LENGTH_LONG).show()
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


