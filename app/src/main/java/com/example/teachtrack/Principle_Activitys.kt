package com.example.teachtrack

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Principle_Activitys : AppCompatActivity() {

    private lateinit var cardTotalStudents: CardView
    private lateinit var backButton: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_principle_activitys)

        cardTotalStudents = findViewById(R.id.cardTotalStudents)
        backButton = findViewById(R.id.backButton)

        backButton.setOnClickListener {
            startActivity(Intent(this, Principle_Dashbord::class.java))
            finish()
        }

        cardTotalStudents.setOnClickListener {
            startActivity(Intent(this, ViewTotalStudent_Principle::class.java))
            finish()
        }

    }
}