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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class Parent_Registration : AppCompatActivity() {

    private lateinit var entNameParent: EditText
    private lateinit var entPhParent: EditText
    private lateinit var entEmailParent: EditText
    private lateinit var entPasswordParent: EditText
    private lateinit var entCPasswordParent: EditText
    private lateinit var entAddressParent: EditText
    private lateinit var entGenderParent: EditText
    private lateinit var entDOBParent: EditText
    private lateinit var entChildNameParent: EditText
    private lateinit var entRelationshipToStudent: EditText
    private lateinit var btnParentRegistration: Button

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var fireStore: FirebaseFirestore

    var gender=arrayOf("Male","Female")
    var relationToStudent=arrayOf("Father","Mother","Brother","Sister","Aunt","Uncle","GrandFather","GrandMother")


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_parent_registration)

        entNameParent = findViewById(R.id.entNameParent)
        entPhParent = findViewById(R.id.entPhParent)
        entEmailParent = findViewById(R.id.entEmailParent)
        entPasswordParent = findViewById(R.id.entPasswordParent)
        entCPasswordParent = findViewById(R.id.entCPasswordParent)
        entAddressParent = findViewById(R.id.entAddressParent)
        entGenderParent = findViewById(R.id.entGenderParent)
        entDOBParent = findViewById(R.id.entDOBParent)
        entChildNameParent = findViewById(R.id.entChildNameParent)
        entRelationshipToStudent = findViewById(R.id.entRelationshipToStudent)
        btnParentRegistration = findViewById(R.id.btnParentRegistration)

        firebaseAuth = FirebaseAuth.getInstance()
        fireStore = FirebaseFirestore.getInstance()

        entGenderParent.setOnClickListener {
            showDialogGender(entGenderParent)
        }
        entRelationshipToStudent.setOnClickListener {
            showDialogRelationToStudent(entRelationshipToStudent)
        }
        entDOBParent.setOnClickListener {
            showDatePickerDialog(entDOBParent)
        }
        entChildNameParent.setOnClickListener {
            showStudentNameDialog(entChildNameParent)
        }

        btnParentRegistration.setOnClickListener {
            if(valideInput()){
                ParentRegistration()
            }else {
                Toast.makeText(this, "Failed to Register", Toast.LENGTH_LONG).show()
            }
        }

    }

    private fun ParentRegistration() {
        val progressDialog =ProgressDialog(this)
        progressDialog.setTitle("Please Wait")
        progressDialog.setMessage("Registering User...")
        progressDialog.show()

        val email = entEmailParent.text.toString()
        val password = entPasswordParent.text.toString()

        firebaseAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener {
            task ->
            if(task.isSuccessful){
                firebaseAuth.currentUser?.sendEmailVerification()
                    ?.addOnCompleteListener { emailTask ->
                        progressDialog.dismiss()
                        if (emailTask.isSuccessful) {
                            firebaseAuth.currentUser?.let {
                                saveParentToFirebase(it.uid)
                                Toast.makeText(this, "Successfully Registered", Toast.LENGTH_LONG)
                                    .show()
                            }
                        } else {
                            Toast.makeText(
                                this,
                                "Failed To Send Email Verification ${emailTask.exception?.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }else{
                progressDialog.dismiss()
                Toast.makeText(this,"Failed To Register ${task.exception?.message}",Toast.LENGTH_LONG).show()
            }
        }
    }
    private fun saveParentToFirebase(uid: String) {
        val parentName = entNameParent.text.toString().trim()
        val childId=entChildNameParent.tag as? String
        val parentHashMap=hashMapOf(
            "ParentUid" to uid,
            "ParentName" to parentName,
            "ParentEmail" to entEmailParent.text.toString().trim(),
            "ParentPhone" to entPhParent.text.toString().trim(),
            "ParentPassword" to entPasswordParent.text.toString().trim(),
            "ParentConfirmPassword" to entCPasswordParent.text.toString().trim(),
            "ParentAddress" to entAddressParent.text.toString().trim(),
            "ParentGender" to entGenderParent.text.toString().trim(),
            "ParentDOB" to entDOBParent.text.toString().trim(),
            "ChildName" to entChildNameParent.text.toString().trim(),
            "ChildId" to childId,
            "RelationshipToStudent" to entRelationshipToStudent.text.toString().trim(),
            "isApproved" to false,
            "Time" to FieldValue.serverTimestamp(),
            "Status" to "Pending"

        )
        fireStore.collection("ParentRequests").document(uid).set(parentHashMap).addOnSuccessListener {
            showCustomMessageDialog("Pending Approval", "Your registration request was submitted. Please wait for principal approval.")
        }.addOnFailureListener {
            Toast.makeText(this,"Failed To Register ${it.message}",Toast.LENGTH_LONG).show()
        }
    }
    private fun valideInput(): Boolean {
        val name=entNameParent.text.toString().trim()
        val phone=entPhParent.text.toString().trim()
        val email=entEmailParent.text.toString().trim()
        val password=entPasswordParent.text.toString().trim()
        val cpassword=entCPasswordParent.text.toString().trim()
        val address=entAddressParent.text.toString().trim()
        val gender=entGenderParent.text.toString().trim()
        val dob=entDOBParent.text.toString().trim()
        val childName=entChildNameParent.text.toString().trim()
        val relationToStudent=entRelationshipToStudent.text.toString().trim()

        if(email.isEmpty() || !EMAIL_ADDRESS.matcher(email).matches()){
            entEmailParent.error="Invalid Email"
            entEmailParent.requestFocus()
            return false
        }
        if(name.isEmpty()){
            entNameParent.error="Enter Name"
            entNameParent.requestFocus()
            return false
        }
        if(phone.isEmpty() || phone.length!=10) {
            entPhParent.error="Enter Phone"
            entPhParent.requestFocus()
            return false
        }
        if(password.isEmpty() || password.length<6) {
            entPasswordParent.error="Enter Password"
            entPasswordParent.requestFocus()
            return false
        }
        if(cpassword.isEmpty()|| cpassword!= password) {
            entCPasswordParent.error="Password is not Match"
            entCPasswordParent.requestFocus()
            return false
        }
        if(address.isEmpty()) {
            entAddressParent.error="Enter Address"
            entAddressParent.requestFocus()
            return false
        }
        if(gender.isEmpty()) {
            entGenderParent.error="Select Gender"
            entGenderParent.requestFocus()
            return false
        }
        if(dob.isEmpty()) {
            entDOBParent.error="Select DOB"
            entDOBParent.requestFocus()
            return false
        }
        if(childName.isEmpty()) {
            entChildNameParent.error="Enter Child Name"
            entChildNameParent.requestFocus()
            return false
        }
        if(relationToStudent.isEmpty()) {
            entRelationshipToStudent.error="Select Relationship"
            entRelationshipToStudent.requestFocus()
            return false
        }
        return true
    }
    private fun showDialogGender(entGenderParent: EditText) {
        var selectedGender= ""
        val builder=AlertDialog.Builder(this)
        builder.setTitle("Select Gender")

        builder.setSingleChoiceItems(gender, -1) {_, which ->
            selectedGender=gender[which]
        }
        builder.setPositiveButton("OK"){_,_ ->
            entGenderParent.setText(selectedGender)
        }
        builder.setNegativeButton("Cancel"){dialog,_->
            dialog.dismiss()
        }
        builder.create().show()
    }
    private fun showDatePickerDialog(entDOBTeacher: EditText){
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
                entDOBTeacher.setText(formattedDate)
            },
            year, month, day
        )
        datePickerDialog.show()
    }
    private fun showDialogRelationToStudent(entRelationshipToStudent: EditText) {
        var selectedRelationToStudent= ""
        val builder=AlertDialog.Builder(this)
        builder.setTitle("Select Relationship with Student")

        builder.setSingleChoiceItems(relationToStudent, -1){_, which->
            selectedRelationToStudent=relationToStudent[which]
        }
        builder.setPositiveButton("OK"){_,_ ->
            entRelationshipToStudent.setText(selectedRelationToStudent)
        }
        builder.setNegativeButton("Cancel"){dialog,_->
            dialog.dismiss()
        }
        builder.create().show()
    }
    private fun fetchStudentToParent(onSuccess: (Map<String, String>) -> Unit){
        fireStore.collection("Students").get().addOnSuccessListener { result->
            val studentMap=mutableMapOf<String, String>()
            for(document in result){
                val studentId=document.id
                val studentName=document.getString("StudentName")
                if (!studentName.isNullOrEmpty()){
                    studentMap[studentName]=studentId
                }

            }
            onSuccess(studentMap)
        }.addOnFailureListener {
            onSuccess(emptyMap())
            //Toast.makeText(this,"Failed To Fetch Students ${it.message}",Toast.LENGTH_LONG).show()
        }
    }
    private fun showStudentNameDialog(entChildName : EditText){
        fetchStudentToParent { studentMap ->
            if(studentMap.isEmpty()){
                Toast.makeText(this,"No Student Avalible,Please Contact To Teacher",Toast.LENGTH_LONG).show()
                return@fetchStudentToParent
            }
            val studentNamesArray=studentMap.keys.toTypedArray()
            val builder=AlertDialog.Builder(this)
            builder.setTitle("Select Your Child")

            builder.setItems(studentNamesArray){_, which->
                val selectedStudentName=studentNamesArray[which]
                val selectedStudentId=studentMap[selectedStudentName]
                entChildName.setText(selectedStudentName)
                entChildName.tag=selectedStudentId

            }
            builder.setNegativeButton("Cancel"){dialog,_->
                dialog.dismiss()
            }
            builder.create().show()
        }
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
}