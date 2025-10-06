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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class Teacher_Registration : AppCompatActivity() {

    private lateinit var entNameTeacher: EditText
    private lateinit var entPhTeacher: EditText
    private lateinit var entEmailTeacher: EditText
    private lateinit var entPasswordTeacher: EditText
    private lateinit var entCPasswordTeacher: EditText
    private lateinit var entAddressTeacher: EditText
    private lateinit var entGenderTeacher: EditText
    private lateinit var entDOBTeacher: EditText
    private lateinit var entClassTeacher: EditText
    private lateinit var entSubjectTeacher: EditText
    private lateinit var entQulificationTeacher: EditText
    private lateinit var entExperienceTeacher: EditText
    private lateinit var btnRegistrationTeacher: Button

    private lateinit var firebaseAuth: FirebaseAuth

    val gander=arrayOf("Male","Female")
    val selectedGender = mutableListOf<String>()
    private var subjects= arrayOf("C", "C++", "Python","PHP","JAVA","HTML","CSS","JavaScript","Kotlin","Swift","Android","IOS","Flutter","React","Bootstrap")
    private val classes = arrayOf("Div-A", "Div-B", "Div-C", "Div-D", "Div-E", "Div-F")
    private val qulifications= arrayOf("BCA","BSc","BTech","MCA","MTech","Python Programming Certification","Java Certification",
        "Android App Development Certification","IOS App Development Certification","Web Development Certification","Data Science Certification")
    private val experience= arrayOf("0-1 Year","1-2 Year","2-3 Year","3-4 Year","4-5 Year","5-6 Year",
        "6-7 Year","7-8 Year","8-9 Year","9-10 Year","More Then 10 Year")


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_teacher_registration)

        entNameTeacher=findViewById(R.id.entNameTeacher)
        entPhTeacher=findViewById(R.id.entPhTeacher)
        entEmailTeacher=findViewById(R.id.entEmailTeacher)
        entPasswordTeacher=findViewById(R.id.entPasswordTeacher)
        entCPasswordTeacher=findViewById(R.id.entCPasswordTeacher)
        entAddressTeacher=findViewById(R.id.entAddressTeacher)
        entGenderTeacher=findViewById(R.id.entGenderTeacher)
        entDOBTeacher=findViewById(R.id.entDOBTeacher)
        entClassTeacher=findViewById(R.id.TeacherSelectClass)
        entSubjectTeacher=findViewById(R.id.TeacherSelectSubject)
        entQulificationTeacher=findViewById(R.id.TeacherQulification)
        entExperienceTeacher=findViewById(R.id.TeacherExperirnce)
        btnRegistrationTeacher=findViewById(R.id.btnTeacherRegistration)

        firebaseAuth=FirebaseAuth.getInstance()

        entGenderTeacher.setOnClickListener {
            showGenderDialogBox(entGenderTeacher)

        }
        entDOBTeacher.setOnClickListener {
            showDatePickerDialog(entDOBTeacher)
        }
        entClassTeacher.setOnClickListener {
            showClassDialogBox(entClassTeacher)
        }
        entSubjectTeacher.setOnClickListener {
            showSubjectDialogBox(entSubjectTeacher)
        }
        entQulificationTeacher.setOnClickListener {
            showQulificationDialogBox(entQulificationTeacher)
        }
        entExperienceTeacher.setOnClickListener {
            showExperienceDialogBox(entExperienceTeacher)
        }

        btnRegistrationTeacher.setOnClickListener {
            if(valiedInput()){
                TeacherRegistration()
            }else{
                Toast.makeText(this,"Failed to Register",Toast.LENGTH_LONG).show()

            }
        }

    }
    private fun TeacherRegistration(){

        val progressDialog=ProgressDialog(this)
        progressDialog.setTitle("Please Wait")
        progressDialog.setMessage("Registering User...")
        progressDialog.show()

        val email=entEmailTeacher.text.toString().trim()
        val password=entPasswordTeacher.text.toString().trim()

        firebaseAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener {
            task->
                if(task.isSuccessful){
                    firebaseAuth.currentUser?.sendEmailVerification()
                        ?.addOnCompleteListener { emailTask ->
                            progressDialog.dismiss()
                            if (emailTask.isSuccessful) {
                                firebaseAuth.currentUser?.let {
                                    saveTeacherToFirebase(it.uid)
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
    private fun saveTeacherToFirebase(uid: String) {
        val teacherName = entNameTeacher.text.toString().trim()
        val teacherHashMap=hashMapOf(
            "TeacherUID" to uid,
            "TeacherName" to teacherName,
            "TeacherEmail" to entEmailTeacher.text.toString().trim(),
            "TeacherPhone" to entPhTeacher.text.toString().trim(),
            "TeacherPassword" to entPasswordTeacher.text.toString().trim(),
            "TeacherConfirmPassword" to entCPasswordTeacher.text.toString().trim() ,
            "TeacherAddress" to entAddressTeacher.text.toString().trim(),
            "TeacherGender" to entGenderTeacher.text.toString().trim(),
            "TeacherDOB" to entDOBTeacher.text.toString().trim(),
            "TeacherClass" to entClassTeacher.text.toString().trim(),
            "TeacherSubject" to entSubjectTeacher.text.toString().trim(),
            "TeacherQulification" to entQulificationTeacher.text.toString().trim(),
            "TeacherExperience" to entExperienceTeacher.text.toString().trim(),
            "isApproved" to false,
            "Time" to FieldValue.serverTimestamp(),
            "Status" to "Pending"
        )
        val db=FirebaseFirestore.getInstance()
        db.collection("TeacherRequests").document(uid).set(teacherHashMap).addOnSuccessListener {
            showCustomMessageDialog("Pending Approval", "Your registration request was submitted. Please wait for principal approval.")
        }.addOnFailureListener {
            Toast.makeText(this,"Failed To Submit Request ${it.message}",Toast.LENGTH_LONG).show()
        }
    }
    private fun valiedInput(): Boolean {
        val name=entNameTeacher.text.toString().trim()
        val phone=entPhTeacher.text.toString().trim()
        val email=entEmailTeacher.text.toString().trim()
        val password=entPasswordTeacher.text.toString().trim()
        val cpassword=entCPasswordTeacher.text.toString().trim()
        val address=entAddressTeacher.text.toString().trim()
        val gender=entGenderTeacher.text.toString().trim()
        val dob=entDOBTeacher.text.toString().trim()
        val classess=entClassTeacher.text.toString().trim()
        val subject=entSubjectTeacher.text.toString().trim()
        val qulification=entQulificationTeacher.text.toString().trim()
        val experience=entExperienceTeacher.text.toString().trim()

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
        if(subject.isEmpty()) {
            Toast.makeText(this, "Select Subject", Toast.LENGTH_LONG).show()
            return false
        }
        if(qulification.isEmpty()) {
            Toast.makeText(this, "Enter Qulification", Toast.LENGTH_LONG).show()
            return false
        }
        if(experience.isEmpty()) {
            Toast.makeText(this, "Enter Experience", Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }

    private fun showGenderDialogBox(entGenderTeacher: EditText) {
        val selecatedGender=BooleanArray(gander.size)
        val builder=AlertDialog.Builder(this)
        builder.setTitle("Select Gender")

        builder.setMultiChoiceItems(gander,selecatedGender){_, which, isChecked ->
            if(isChecked){
                if(!selectedGender.contains(gander[which])){
                    selectedGender.add(gander[which])
                }
            }else if(selectedGender.contains(gander[which])){
                selectedGender.remove(gander[which])
                }
            }
        builder.setPositiveButton("OK"){_,_ ->
            entGenderTeacher.setText(selectedGender.joinToString(", "))
        }
        builder.setNegativeButton("Cancel"){ dialog,_->
            dialog.dismiss()
        }
        builder.create().show()

    }

    private fun showClassDialogBox(entClassTeacher: EditText) {
        val selectedClasses = mutableListOf<String>()
        val selectedClassesArray = BooleanArray(classes.size)
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Select Class")

        builder.setMultiChoiceItems(classes, selectedClassesArray) { _, which, isChecked ->
            if (isChecked) {
                if (!selectedClasses.contains(classes[which])) {
                    selectedClasses.add(classes[which])
                }
            } else if (selectedClasses.contains(classes[which])) {
                selectedClasses.remove(classes[which])
            }
        }
        builder.setPositiveButton("OK") { _, _ ->
            entClassTeacher.setText(selectedClasses.joinToString(", "))
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }
    private fun showSubjectDialogBox(entSubjectTeacher: EditText) {
        val selectedSubjects=mutableListOf<String>()
        val selectedSubjectArray= BooleanArray(subjects.size)
        val builder= AlertDialog.Builder(this)
        builder.setTitle("Select Subject")

        builder.setMultiChoiceItems (subjects,selectedSubjectArray){ _,which, isChecked ->
            if(isChecked){
                if(!selectedSubjects.contains(subjects[which])){
                    selectedSubjects.add(subjects[which])
                }
                else if(selectedSubjects.contains(subjects[which])){
                    selectedSubjects.remove(subjects[which])
                }
            }
        }
            builder.setPositiveButton ("OK"){ _, _,->
                entSubjectTeacher.setText(selectedSubjects.joinToString(", "))
            }
            builder.setNegativeButton("Cancel"){dialog,_->
                dialog.dismiss()
            }

        builder.create().show()
    }
    private fun showQulificationDialogBox(entQulificationTeacher: EditText) {
        val selectedQulifications=mutableListOf<String>()
        val selectedQulificationArray= BooleanArray(qulifications.size)
        val builder= AlertDialog.Builder(this)
        builder.setTitle("Select Qulification")

        builder.setMultiChoiceItems (qulifications,selectedQulificationArray) { _, which, isChecked ->
            if (isChecked) {
                if (!selectedQulifications.contains(qulifications[which])) {
                    selectedQulifications.add(qulifications[which])
                } else if (selectedQulifications.contains(qulifications[which])) {
                    selectedQulifications.remove(qulifications[which])
                }
            }
        }
        builder.setPositiveButton("OK") { _, _, ->
            entQulificationTeacher.setText(selectedQulifications.joinToString(", "))
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
                }

        builder.create().show()
    }
    private fun showExperienceDialogBox(entExperienceTeacher: EditText) {
        var selectedExperience = ""  // Variable to store the selected item
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Select Experience")

        builder.setSingleChoiceItems(experience, -1) { _, which ->
            // Set the selected experience based on the chosen index
            selectedExperience = experience[which]
        }

        builder.setPositiveButton("OK") { _, _ ->
            // Display the selected experience in the EditText
            entExperienceTeacher.setText(selectedExperience)
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.cancel()
        }

        builder.create().show()
    }

    private fun showDatePickerDialog(entDOBTeacher: EditText) {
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
