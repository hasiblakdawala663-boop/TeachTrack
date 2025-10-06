package com.example.teachtrack

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.auth.User
import java.text.SimpleDateFormat
import java.util.Locale


class Principle_Dashbord : AppCompatActivity() {

    private lateinit var recyclerViewUserList: RecyclerView
    private var studentAndTeacherList = mutableListOf<UserItem>()
    private lateinit var userAdapter: UserRegistrationAdapter

    private lateinit var cardTotalStudent: CardView
    private lateinit var cntTotalStudent: TextView
    private lateinit var viewTotalStudent: TextView
    private lateinit var cardTotalTeacher: CardView
    private lateinit var cntTotalTeacher: TextView
    private lateinit var viewTotalTeacher: TextView
    private lateinit var cardPendingStudent: CardView
    private lateinit var cntTotalParent: TextView
    private lateinit var viewTotalParent: TextView
    private lateinit var cardPendingTeacher: CardView
    private lateinit var cntTotalPendingRequest: TextView
    private lateinit var viewTotalPendingRequest: TextView

    private lateinit var activitys: ImageView

    lateinit var toolbar: Toolbar


    lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_principle_dashbord)

        firestore= FirebaseFirestore.getInstance()

        cardTotalStudent = findViewById(R.id.cardTotalStudent)
        cntTotalStudent = findViewById(R.id.cntTotalStudent)

        cardTotalTeacher = findViewById(R.id.cardTotalTeacher)
        cntTotalTeacher = findViewById(R.id.cntTotalTeacher)
        cardPendingStudent = findViewById(R.id.cardPendingStudent)
        cntTotalParent = findViewById(R.id.cntTotalParent)
        cardPendingTeacher = findViewById(R.id.cardPendingTeacher)
        cntTotalPendingRequest = findViewById(R.id.cntTotalPendingRequst)


        activitys=findViewById(R.id.activitys)

        recyclerViewUserList=findViewById(R.id.recyclerViewUserList)
        recyclerViewUserList.layoutManager=LinearLayoutManager(this)

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        userAdapter= UserRegistrationAdapter(studentAndTeacherList,
            onApprove = { user -> approvalStudentAndTeacher(user) },
            onDisapprove = { user -> disapproveStudentAndTeacher(user) }
            )
        recyclerViewUserList.adapter=userAdapter

        activitys.setOnClickListener {
            startActivity(Intent(this, Principle_Activitys::class.java))
            finish()
        }





        fatchPendingStudentAndTeacher()
        totalParent()
        totalStudent()
        totalTeacher()
        countAllPendingRequests()

    }

    private fun fatchPendingStudentAndTeacher() {

        Log.d("DEBUG","Fatching Student and Teacher and Parents....")

        studentAndTeacherList.clear()
        userAdapter.notifyDataSetChanged()

        val studentTask = firestore.collection("StudentRequests")
            .whereEqualTo("isApproved", false)
            .get()

        val teacherTask = firestore.collection("TeacherRequests")
            .whereEqualTo("isApproved", false)
            .get()

        val parentTask = firestore.collection("ParentRequests")
            .whereEqualTo("isApproved", false)
            .get()

        Tasks.whenAllComplete(studentTask, teacherTask, parentTask)
            .addOnSuccessListener {
                val studentResult = studentTask.result
                val teacherResult = teacherTask.result
                val parentResult = parentTask.result

                Log.d("DEBUG","Student Request is Fatch:: $studentResult")
                Log.d("DEBUG","Teacher Request is Fatch:: $teacherResult")
                Log.d("DEBUG","Parent Request is Fatch:: $parentResult")

                // Add students
                studentResult?.forEach { doc ->
                    Log.d("DEBUG", "Student doc: ${doc.data}")
                    val name = doc.getString("StudentName") ?: ""
                    val id = doc.id
                    val role = "Student"
                    val Date=getDateFromDoc(doc.get("Time"))
                    val student = UserItem.Student(id, name, role, Date)
                    studentAndTeacherList.add(student)
                    Log.d("DEBUG", "Added student: $name with date: $Date")
                }

                // Add teachers
                teacherResult?.forEach { doc ->
                    Log.d("DEBUG", "Teacher doc: ${doc.data}")
                    val name = doc.getString("TeacherName") ?: ""
                    val id = doc.id
                    val role = "Teacher"
                    val Date=getDateFromDoc(doc.get("Time"))
                    val teacher = UserItem.Teacher(id, name, role, Date)
                    studentAndTeacherList.add(teacher)
                    Log.d("DEBUG", "Added teacher: $name with date: $Date")
                }
                // Add parents

                parentResult?.forEach { doc ->
                    Log.d("DEBUG", "Parent doc: ${doc.data}")
                    val name = doc.getString("ParentName") ?: ""
                    val id = doc
                    val role = "Parent"
                    val Date=getDateFromDoc(doc.get("Time"))
                    val parent = UserItem.Parent(id.toString(), name, role, Date)
                    studentAndTeacherList.add(parent)
                    Log.d("DEBUG", "Added parent: $name with date: $Date")
                }

              userAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Log.e("DEBUG", "Failed to fetching student and teacher requests", it)
                Toast.makeText(this, "Error fetching student and teacher requests", Toast.LENGTH_LONG).show()
            }
    }
    private fun getDateFromDoc(timeField: Any?): String {
        return when (timeField) {
            is com.google.firebase.Timestamp -> {
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                sdf.format(timeField.toDate())
            }
            is String -> timeField
            else -> ""
        }
    }


    private fun approvalStudentAndTeacher(user: UserItem){
        val (sourceCollection, targetCollection) = when(user){
            is UserItem.Student -> "StudentRequests" to "Students"
            is UserItem.Teacher -> "TeacherRequests" to "Teachers"
            is UserItem.Parent -> "ParentRequests" to "Parents"
        }
        val docRef=firestore.collection(sourceCollection).document(user.id)
        val targetRef=firestore.collection(targetCollection).document(user.id)

        docRef.get().addOnSuccessListener { document->
            if(document.exists()){
                val data=document.data
                if(data!=null){
                    data["isApproved"]=true
                    targetRef.set(data)
                        .addOnSuccessListener {
                            docRef.delete()
                            Toast.makeText(this,"${user.role} Approved",Toast.LENGTH_LONG).show()
                            fatchPendingStudentAndTeacher()

                        }
                }

            }
        }
    }
    private fun disapproveStudentAndTeacher(user: UserItem){
        val (sourceCollection, rejectedCollection) = when(user){
            is UserItem.Student -> "StudentRequests" to "RejectedStudents"
            is UserItem.Teacher -> "TeacherRequests" to "RejectedTeachers"
            is UserItem.Parent -> "ParentRequests" to "RejectedParents"
        }
        val docRef=firestore.collection(sourceCollection).document(user.id)
        docRef.get().addOnSuccessListener { document->
            if(document.exists()){
                val data=document.data
                if(data !=null){
                    firestore.collection(rejectedCollection).document(user.id).set(data)
                        .addOnSuccessListener {
                            docRef.delete()
                            Toast.makeText(this,"${user.role} Disapproved",Toast.LENGTH_LONG).show()
                            fatchPendingStudentAndTeacher()
                        }
                }
            }
        }
    }



    private fun countTotalPendingStudent() {
        val db = FirebaseFirestore.getInstance()

        db.collection("StudentRequests")
            .whereEqualTo("isApproved", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("DEBUG", "Snapshot listener error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val approvedCount = snapshot.size()
                    //findViewById<TextView>(R.id.cntTotalStudent).text = approvedCount.toString()
                    Log.d("DEBUG", "Total approved students: $approvedCount")
                } else {
                    findViewById<TextView>(R.id.cntTotalStudent).text = "0"
                    Log.d("DEBUG", "No approved students")
                }
            }
    }

    private fun totalStudent() {
        firestore.collection("Students")
            .whereEqualTo("isApproved", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("DEBUG", "Snapshot listener error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val totalStudent = snapshot.size()
                    cntTotalStudent.text = totalStudent.toString()
                    Log.d("DEBUG", "Total students: $totalStudent")
                } else {
                   cntTotalStudent.text = "0"
                    Log.d("DEBUG", "No students")
                }
            }
    }
    private fun countTotalPendingRequestTeacher(){
        firestore.collection("TeacherRequests")
            .whereEqualTo("isApproved", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("DEBUG", "Snapshot listener error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val pendingCount = snapshot.size()
                    //findViewById<TextView>(R.id.cntTotalTeacher).text = pendingCount.toString()
                    Log.d("DEBUG", "Total approved teachers: $pendingCount")
                } else {
                    findViewById<TextView>(R.id.cntTotalTeacher).text = "0"
                    Log.d("DEBUG", "No approved teachers")
                }
            }
    }
    private fun totalTeacher() {
        firestore.collection("Teachers")
            .whereEqualTo("isApproved", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("DEBUG", "Snapshot listener error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val totalTeacher = snapshot.size()
                    cntTotalTeacher.text = totalTeacher.toString()
                    Log.d("DEBUG", "Total teachers: $totalTeacher")
                } else {
                    cntTotalTeacher.text = "0"
                    Log.d("DEBUG", "No teachers")
                }
            }
    }
    private fun totalParent() {
        firestore.collection("Parents")
            .whereEqualTo("isApproved", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("DEBUG", "Snapshot listener error: ${error.message}", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val totalParent = snapshot.size()
                    cntTotalParent.text = totalParent.toString()
                    Log.d("DEBUG", "Total parents: $totalParent")
                } else {
                    cntTotalParent.text = "0"
                    Log.d("DEBUG", "No parents")
                }
            }
    }
    private fun countAllPendingRequests() {
        val db = FirebaseFirestore.getInstance()

        var studentCount = 0
        var teacherCount = 0
        var parentCount = 0

        val studentTask = db.collection("StudentRequests")
            .whereEqualTo("isApproved", false)
            .get()

        val teacherTask = db.collection("TeacherRequests")
            .whereEqualTo("isApproved", false)
            .get()

        val parentTask = db.collection("ParentRequests")
            .whereEqualTo("isApproved", false)
            .get()

        Tasks.whenAllSuccess<QuerySnapshot>(studentTask, teacherTask, parentTask)
            .addOnSuccessListener { results ->
                if (results.size == 3) {
                    studentCount = results[0].size()
                    teacherCount = results[1].size()
                    parentCount = results[2].size()

                    val total = studentCount + teacherCount + parentCount
                    cntTotalPendingRequest.text = total.toString()

                    Log.d("DEBUG", "Total pending requests: $total (Students=$studentCount, Teachers=$teacherCount, Parents=$parentCount)")
                }
            }
            .addOnFailureListener { e ->
                Log.e("DEBUG", "Error counting pending requests", e)
                Toast.makeText(this, "Failed to count pending requests", Toast.LENGTH_SHORT).show()
            }
    }
}
