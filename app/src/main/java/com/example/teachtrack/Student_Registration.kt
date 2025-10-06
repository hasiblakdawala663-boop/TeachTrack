package com.example.teachtrack

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Patterns.EMAIL_ADDRESS
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.trusted.Token
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream
import java.util.Calendar
import android.util.Base64

class Student_Registration : AppCompatActivity() {

    private lateinit var entNameStudent: EditText
    private lateinit var entPhStudent: EditText
    private lateinit var entEmailStudent: EditText
    private lateinit var entPasswordStudent: EditText
    private lateinit var entCPasswordStudent: EditText
    private lateinit var entAddressStudent: EditText
    private lateinit var entGenderStudent: AutoCompleteTextView
    private lateinit var entDOBStudent: EditText
    private lateinit var entStudSelectClass: AutoCompleteTextView
    private lateinit var entStudAccedemicYear: EditText
    private lateinit var btnStudentRegistration: Button


    private lateinit var firebaseAuth: FirebaseAuth

    var gender=arrayOf("Male","Female")
    var classess=arrayOf("1","2","3","4","5","6","7","8","9","10","11","12")


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_registration)

        entNameStudent = findViewById(R.id.entNameStudent)
        entPhStudent = findViewById(R.id.entPhStudent)
        entEmailStudent = findViewById(R.id.entEmailStudent)
        entPasswordStudent = findViewById(R.id.entPasswordStudent)
        entCPasswordStudent = findViewById(R.id.entCPasswordStudent)
        entAddressStudent = findViewById(R.id.entAddressStudent)
        entGenderStudent = findViewById(R.id.entGenderStudent)
        entDOBStudent = findViewById(R.id.entDOBStudent)
        entStudAccedemicYear = findViewById(R.id.entStudAccedemicYear)
        entStudSelectClass = findViewById(R.id.entStudSelectClass)
        btnStudentRegistration = findViewById(R.id.btnStudentRegistration)


        firebaseAuth = FirebaseAuth.getInstance()

        btnStudentRegistration.setOnClickListener {
           if(valideInput()){
               StudentRegistration()
           }else{
               Toast.makeText(this,"Failed to Register",Toast.LENGTH_LONG).show()
           }
        }


        entStudSelectClass.setOnClickListener {
            showDialogClasses(entStudSelectClass)
        }

        entGenderStudent.setOnClickListener {
            showGenderDialog(entGenderStudent)
        }

        entDOBStudent.setOnClickListener {
            showDatePickerDialog(entDOBStudent)
        }

        entStudAccedemicYear.setOnClickListener {
            showDatePickerDialog(entStudAccedemicYear)
        }

    }
    private fun StudentRegistration() {
        val progressDialog= ProgressDialog(this)
        progressDialog.setTitle("Please Wait")
        progressDialog.setMessage("Registering User...")
        progressDialog.show()

        //val phone=entPhStudent.text.toString().trim()
        val email=entEmailStudent.text.toString().trim()
        val password=entPasswordStudent.text.toString().trim()

        firebaseAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener {
            task ->
            if(task.isSuccessful){
                firebaseAuth.currentUser?.sendEmailVerification()
                    ?.addOnCompleteListener { emailTask ->
                        progressDialog.dismiss()
                        if (emailTask.isSuccessful) {
                            firebaseAuth.currentUser?.let {
                                saveStudentRequestToFirebase(it.uid)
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
    private fun saveStudentRequestToFirebase(uid: String) {
        val studentName = entNameStudent.text.toString().trim()
        val studentRequestHashMap=hashMapOf(
            "StudentUID" to uid,
            "StudentName" to studentName,
            "StudentEmail" to entEmailStudent.text.toString().trim(),
            "StudentPhone" to entPhStudent.text.toString().trim(),
            "StudentPassword" to entPasswordStudent.text.toString().trim(),
            "StudentConfirmPassword" to entCPasswordStudent.text.toString().trim() ,
            "StudentAddress" to entAddressStudent.text.toString().trim(),
            "StudentGender" to entGenderStudent.text.toString().trim(),
            "StudentDOB" to entDOBStudent.text.toString().trim(),
            "StudentClass" to entStudSelectClass.text.toString().trim(),
            "StudentAccedemicYear" to entStudAccedemicYear.text.toString().trim(),
            "isApproved" to false,
            "Time" to FieldValue.serverTimestamp(),
            "Status" to "Pending"
        )
        val db=FirebaseFirestore.getInstance()
        db.collection("StudentRequests").document(uid).set(studentRequestHashMap).addOnSuccessListener {
            showCustomMessageDialog("Pending Approval", "Your registration request was submitted. Please wait for principal approval.")
        }.addOnFailureListener {
            Toast.makeText(this,"Failed To Submit Request. ${it.message}",Toast.LENGTH_LONG).show()
        }

    }
    private fun valideInput(): Boolean {
        val name=entNameStudent.text.toString().trim()
        val phone=entPhStudent.text.toString().trim()
        val email=entEmailStudent.text.toString().trim()
        val password=entPasswordStudent.text.toString().trim()
        val cpassword=entCPasswordStudent.text.toString().trim()
        val address=entAddressStudent.text.toString().trim()
        val gender=entGenderStudent.text.toString().trim()
        val dob=entDOBStudent.text.toString().trim()
        val classess=entStudSelectClass.text.toString().trim()
        val year=entStudAccedemicYear.text.toString().trim()

        if(name.isEmpty()){
            Toast.makeText(this,"Enter Name",Toast.LENGTH_LONG).show()
            return false
        }
        if(email.isEmpty() || !EMAIL_ADDRESS.matcher(email).matches()){
            Toast.makeText(this,"Enter Email",Toast.LENGTH_LONG).show()
            return false
        }
        if(phone.isEmpty() || phone.length!=10) {
            Toast.makeText(this, "Enter Phone", Toast.LENGTH_LONG).show()
            return false
        }
        if(password.isEmpty() || password.length<6) {
            Toast.makeText(this, "Enter Password", Toast.LENGTH_LONG).show()
            return false
        }
        if(cpassword.isEmpty()|| cpassword!= password) {
            Toast.makeText(this, "Password is not Match", Toast.LENGTH_LONG).show()
            return false
        }
        if(address.isEmpty()) {
            Toast.makeText(this, "Enter Address", Toast.LENGTH_LONG).show()
            return false
        }
        if(gender.isEmpty()) {
            Toast.makeText(this, "Select Gender", Toast.LENGTH_LONG).show()
            return false
        }
        if(dob.isEmpty()) {
            Toast.makeText(this, "Select DOB", Toast.LENGTH_LONG).show()
            return false
        }
        if(classess.isEmpty()) {
            Toast.makeText(this, "Select Class", Toast.LENGTH_LONG).show()
            return false
        }
        if(year.isEmpty()) {
            Toast.makeText(this, "Select Accedemic Year", Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }
    private fun showDatePickerDialog(editText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog =
            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                editText.setText(formattedDate)
            }, year, month, dayOfMonth)
        datePickerDialog.datePicker.maxDate = calendar.timeInMillis
        datePickerDialog.show()
    }
    private fun showCustomMessageDialog(title: String, message: String){
        val builder= AlertDialog.Builder(this)
        builder.setTitle(title)
        builder.setMessage(message)
        builder.setPositiveButton("OK") { dialog, _ ->
            dialog.dismiss()
        }
        val dialog=builder.create()
        dialog.show()
    }
    private fun showGenderDialog(entGenderStudent: AutoCompleteTextView) {
        var selectGender = ""
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Select Gender")

        builder.setSingleChoiceItems(gender, -1) { _, which ->
            selectGender = gender[which]
        }
        builder.setPositiveButton("OK") { _, _ ->
            entGenderStudent.setText(selectGender)
            }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }
    private fun showDialogClasses(entStudSelectClass: AutoCompleteTextView) {
        var selectedClass = ""
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Select Class")

        builder.setSingleChoiceItems(classess, -1) { _, which ->
            selectedClass = classess[which]
        }
        builder.setPositiveButton("OK") { _, _ ->
            entStudSelectClass.setText(selectedClass)
            }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }

}
