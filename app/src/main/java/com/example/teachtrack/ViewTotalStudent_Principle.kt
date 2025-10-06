package com.example.teachtrack

import android.content.Context
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ViewTotalStudent_Principle : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var fireStore: FirebaseFirestore

    private lateinit var recyclerView: RecyclerView
    private lateinit var classSpinner: Spinner
    private lateinit var divisionSpinner: Spinner

    private var selectedClasses: String=""
    //private var selectedDivisionn: String =""

    private var studentList = mutableListOf<students>()
    private lateinit var studentAdapter: allStudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_view_total_student_principle)

        firebaseAuth=FirebaseAuth.getInstance()
        fireStore= FirebaseFirestore.getInstance()

        recyclerView=findViewById(R.id.RecyclerViewAllUserList)
        classSpinner=findViewById(R.id.studentClassSpinner)
        divisionSpinner=findViewById(R.id.divisionSpinner)


        studentAdapter= allStudentAdapter(studentList)
        recyclerView.layoutManager= LinearLayoutManager(this)
        recyclerView.adapter=studentAdapter

        setupClassSpinner(classSpinner, this) { selectedClass ->
            selectedClasses = selectedClass
            fatchStudentByClass(selectedClasses)
        }
        /*setupDivisionSpinner(divisionSpinner, this) { selectedDivision ->
            selectedDivisionn = selectedDivision
            if (selectedClasses.isNotEmpty()) {
                fetchStudentsByClassAndDivision(selectedClasses, selectedDivision)
            }
        }*/

    }
    fun setupClassSpinner(spinner: Spinner, context: Context, onRoleSelected: (String) -> Unit) {
        val classes = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12")
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, classes)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedClass = classes[position]
                onRoleSelected(selectedClass)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {

            }
        }
    }
    fun setupDivisionSpinner(spinner: Spinner, context: Context, onRoleSelected: (String) -> Unit) {
        val divisions = listOf("Div-A", "Div-B", "Div-C","Div-D","Div-E")
        val adapter= ArrayAdapter(context,android.R.layout.simple_spinner_dropdown_item,divisions)
        spinner.adapter=adapter

        spinner.onItemSelectedListener= object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedDivision = divisions[position]
                onRoleSelected(selectedDivision)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {

            }
        }


    }
    private fun fatchStudentByClass(selectedClass: String){
        fireStore.collection("Students")
            .whereEqualTo("studentClass",selectedClass)
            .get()
            .addOnSuccessListener { result ->
                studentList.clear()
                for (document in result){
                    val student=document.toObject(students::class.java)
                    studentList.add(student)
                }
                studentAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this,"Failed to fetch data",Toast.LENGTH_LONG).show()

            }
    }
    private fun fetchStudentsByClassAndDivision(studentClass: String, studentDivision: String) {
        fireStore.collection("Students")
            .whereEqualTo("isApproved", true)
            .whereEqualTo("StudentClass", studentClass)
            .whereEqualTo("StudentDivision", studentDivision)
            .get()
            .addOnSuccessListener { result ->
                studentList.clear()
                for (document in result) {
                    val student = document.toObject(students::class.java)
                    studentList.add(student)
                }
                studentAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to fetch data by class and division", Toast.LENGTH_LONG).show()
            }
    }
}