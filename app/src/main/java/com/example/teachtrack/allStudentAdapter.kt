package com.example.teachtrack

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class allStudentAdapter(private val studentList : List<students>):
    RecyclerView.Adapter<allStudentAdapter.StudentViewHolder>() {

    class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val studentNameTextView: TextView = itemView.findViewById(R.id.studentName)
        val studentClassTextView: TextView = itemView.findViewById(R.id.studentClass)
        val studentDivisionTextView: TextView = itemView.findViewById(R.id.studentDivision)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): StudentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.view_all_student, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: StudentViewHolder,
        position: Int
    ) {
        val students=studentList[position]
        holder.studentNameTextView.text=students.studentName
        holder.studentClassTextView.text=students.studentClass
        holder.studentDivisionTextView.text=students.studentDivision
    }

    override fun getItemCount(): Int=studentList.size



}