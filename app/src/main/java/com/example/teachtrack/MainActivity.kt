package com.example.teachtrack

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var StudentCard: CardView
    private lateinit var TeacherCard: CardView
    private lateinit var ParentCard: CardView
    private lateinit var PrincipleCard: CardView
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences("RolePrefs", MODE_PRIVATE)
        val saverole=sharedPreferences.getString("role",null)
        if(saverole!=null){
            navigateToRoleBasedActivity(saverole)
        }

        StudentCard = findViewById(R.id.card1)
        TeacherCard = findViewById(R.id.card2)
        ParentCard = findViewById(R.id.card3)
        PrincipleCard = findViewById(R.id.card4)

        StudentCard.setOnClickListener {
            saveUserRole("Student")
            navigateToRoleBasedActivity("Student")
        }
        TeacherCard.setOnClickListener {
            saveUserRole("Teacher")
            navigateToRoleBasedActivity("Teacher")
        }
        ParentCard.setOnClickListener {
            saveUserRole("Parent")
            navigateToRoleBasedActivity("Parent")
        }
        PrincipleCard.setOnClickListener {
            saveUserRole("Principle")
            navigateToRoleBasedActivity("Principle")
        }

    }
    private fun saveUserRole(role: String) {
        val editor = sharedPreferences.edit()
        editor.putString("role", role)
        editor.apply()
    }
    private fun navigateToRoleBasedActivity(role: String) {
        val intent = when (role) {
            "Student" -> Intent(this, Student_Login::class.java)
            "Teacher" -> Intent(this, Teacher_Login::class.java)
            "Parent" -> Intent(this, Parent_Login::class.java)
            "Principle" -> Intent(this, Principle_Login::class.java)
            else -> null
        }
        if (intent != null) {
            startActivity(intent)
            finish()
        }

    }
}