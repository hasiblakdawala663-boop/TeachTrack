package com.example.teachtrack
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class UserRegistrationAdapter(
    private val userRegistrationList: List<UserItem>,
    private val onApprove: (UserItem) -> Unit,
    private val onDisapprove: (UserItem) -> Unit
) : RecyclerView.Adapter<UserRegistrationAdapter.UserViewHolder>() {

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.tvName)
        val roleTextView: TextView = itemView.findViewById(R.id.tvRole)
        val dateTextView: TextView = itemView.findViewById(R.id.tvDate)
        val approveButton: Button = itemView.findViewById(R.id.btnApprove)
        val disapproveButton: Button = itemView.findViewById(R.id.btnDisapprove)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.pending_approval_principle, parent, false)
        return UserViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userRegistrationList[position]
        holder.nameTextView.text = user.name
        holder.roleTextView.text = user.role
        holder.dateTextView.text = user.date

        holder.approveButton.setOnClickListener {
            onApprove(user)
        }
        holder.disapproveButton.setOnClickListener {
            onDisapprove(user)
        }
    }

    override fun getItemCount() = userRegistrationList.size
}
