package com.example.teachtrack

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns.EMAIL_ADDRESS
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import kotlin.jvm.java

class Principle_Registration : AppCompatActivity() {

    private lateinit var entNamePrinciple: EditText
    private lateinit var entPhPrinciple: EditText
    private lateinit var entEmailPrinciple: EditText
    private lateinit var entPasswordPrinciple: EditText
    private lateinit var entCPasswordPrinciple: EditText
    private lateinit var entAddressPrinciple: EditText
    private lateinit var entGenderPrinciple: EditText
    private lateinit var entDOBPrinciple: EditText
    private lateinit var btnPrincipleRegistration: Button

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var fireStore: FirebaseFirestore

    var gender=arrayOf("Male","Female")


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_principle_registration)

        entNamePrinciple=findViewById(R.id.entNamePrinciple)
        entPhPrinciple=findViewById(R.id.entPhPrinciple)
        entEmailPrinciple=findViewById(R.id.entEmailPrinciple)
        entPasswordPrinciple=findViewById(R.id.entPasswordPrinciple)
        entCPasswordPrinciple=findViewById(R.id.entCPasswordPrinciple)
        entAddressPrinciple=findViewById(R.id.entAddressPrinciple)
        entGenderPrinciple=findViewById(R.id.entGenderPrinciple)
        entDOBPrinciple=findViewById(R.id.entDOBPrinciple)
        btnPrincipleRegistration=findViewById(R.id.btnPrincipleRegistration)

        firebaseAuth= FirebaseAuth.getInstance()
        fireStore= FirebaseFirestore.getInstance()

        entGenderPrinciple.setOnClickListener {
            showGenderDialog(entGenderPrinciple)
        }
        entDOBPrinciple.setOnClickListener {
            showDatePickerDialog(entDOBPrinciple)
        }

        btnPrincipleRegistration.setOnClickListener {
            if (vaildInput()){
                PrincipleRegistration()
            }
        }

    }
    private fun PrincipleRegistration() {
        val progressDialog=ProgressDialog(this)
        progressDialog.setTitle("Please Wait")
        progressDialog.setMessage("Registering User...")
        progressDialog.show()

        val email=entEmailPrinciple.text.toString()
        val password=entPasswordPrinciple.text.toString()

        firebaseAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener { task->
            if(task.isSuccessful){
                firebaseAuth.currentUser?.sendEmailVerification()
                    ?.addOnCompleteListener { emailTask ->
                        progressDialog.dismiss()
                        if (emailTask.isSuccessful) {
                            firebaseAuth.currentUser?.let {
                                savePrincipleToFirebase(it.uid)
                            }
                        }
                        else{
                            Toast.makeText(this,"Failed To Send Email Verification ${emailTask.exception?.message}",Toast.LENGTH_LONG).show()
                        }
                    }
            }else{
                progressDialog.dismiss()
                Toast.makeText(this,"Failed To Register ${task.exception?.message}",Toast.LENGTH_LONG).show()
            }
        }
    }
    private fun savePrincipleToFirebase(uid: String){
        val principleName=entNamePrinciple.text.toString()
        val principleHashMap=hashMapOf(
            "PrincipleName" to principleName,
            "PrincipleEmail" to entEmailPrinciple.text.toString().trim(),
            "PrinciplePhone" to entPhPrinciple.text.toString().trim(),
            "PrinciplePassword" to entPasswordPrinciple.text.toString().trim(),
            "PrincipleConfirmPassword" to entCPasswordPrinciple.text.toString().trim(),
            "PrincipleAddress" to entAddressPrinciple.text.toString().trim(),
            "PrincipleGender" to entGenderPrinciple.text.toString().trim(),
            "PrincipleDOB" to entDOBPrinciple.text.toString().trim()
        )

        fireStore.collection("Principals").document(uid).set(principleHashMap).addOnSuccessListener {
            Toast.makeText(this,"Successfully Registered",Toast.LENGTH_LONG).show()
            startActivity(Intent(this, Principle_Dashbord::class.java))
            finish()
        }.addOnFailureListener {
            Toast.makeText(this,"Failed To Register ${it.message}",Toast.LENGTH_LONG).show()
        }
    }
    private fun vaildInput(): Boolean {
        val name=entNamePrinciple.text.toString().trim()
        val email=entEmailPrinciple.text.toString().trim()
        val phone=entPhPrinciple.text.toString().trim()
        val password=entPasswordPrinciple.text.toString().trim()
        val cpassword=entCPasswordPrinciple.text.toString().trim()
        val address=entAddressPrinciple.text.toString().trim()
        val gender=entGenderPrinciple.text.toString().trim()
        val dob=entDOBPrinciple.text.toString().trim()

        if(name.isEmpty()){
            entNamePrinciple.error="Enter Name"
            entNamePrinciple.requestFocus()
        }
        if(email.isEmpty() || !EMAIL_ADDRESS.matcher(email).matches()){
            entEmailPrinciple.error="Enter Email"
            entEmailPrinciple.requestFocus()
        }
        if(phone.isEmpty() || phone.length!=10) {
            entPhPrinciple.error = "Enter Phone"
            entPhPrinciple.requestFocus()
        }
        if(password.isEmpty() || password.length<6) {
            entPasswordPrinciple.error = "Enter Password"
            entPasswordPrinciple.requestFocus()
        }
        if(cpassword.isEmpty()|| cpassword!= password) {
            entCPasswordPrinciple.error = "Password is not Match"
            entCPasswordPrinciple.requestFocus()
        }
        if(address.isEmpty()) {
            entAddressPrinciple.error = "Enter Address"
            entAddressPrinciple.requestFocus()
        }
        if(gender.isEmpty()) {
            entGenderPrinciple.error = "Select Gender"
            entGenderPrinciple.requestFocus()
        }
        if(dob.isEmpty()) {
            entDOBPrinciple.error = "Select DOB"
            entDOBPrinciple.requestFocus()
        }
        return true
    }
    private fun showGenderDialog(entGenderPrinciple: EditText) {
        var selectGender = ""
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Select Gender")

        builder.setSingleChoiceItems(gender, -1) { _, which ->
            selectGender = gender[which]
        }
        builder.setPositiveButton("OK") { _, _ ->
            entGenderPrinciple.setText(selectGender)
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }
    private fun showDatePickerDialog(entDOBPrinciple: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Create and show the DatePickerDialog
        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                // Format the selected date (adding 1 to month as it's zero-based)
                val formattedDate = "${selectedDay.toString().padStart(2, '0')}/" +
                        "${(selectedMonth + 1).toString().padStart(2, '0')}/" +
                        "$selectedYear"
                // Set the formatted date to the EditText
                entDOBPrinciple.setText(formattedDate)
            },
            year, month, day
        )
        datePickerDialog.show()
    }
}