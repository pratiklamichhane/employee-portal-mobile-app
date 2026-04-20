package com.example.q5emp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.q5emp.R
import com.example.q5emp.model.Employee

class EmployeeAdapter(
    private val onEmployeeSelected: (Employee) -> Unit,
    private val onDeleteClicked: (Employee) -> Unit
) : RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder>() {

    private val items = mutableListOf<Employee>()

    fun submitList(newItems: List<Employee>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmployeeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employee, parent, false)
        return EmployeeViewHolder(view)
    }

    override fun onBindViewHolder(holder: EmployeeViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class EmployeeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.tvEmployeeName)
        private val departmentText: TextView = itemView.findViewById(R.id.tvEmployeeDepartment)
        private val salaryText: TextView = itemView.findViewById(R.id.tvEmployeeSalary)
        private val locationText: TextView = itemView.findViewById(R.id.tvEmployeeLocation)
        private val deleteButton: Button = itemView.findViewById(R.id.btnDelete)

        fun bind(employee: Employee) {
            nameText.text = employee.name
            departmentText.text = itemView.context.getString(
                R.string.department_prefix,
                employee.department
            )
            salaryText.text = itemView.context.getString(
                R.string.salary_prefix,
                employee.salary
            )
            locationText.text = itemView.context.getString(
                R.string.location_prefix,
                employee.latitude,
                employee.longitude
            )

            itemView.setOnClickListener {
                onEmployeeSelected(employee)
            }

            deleteButton.setOnClickListener {
                onDeleteClicked(employee)
            }
        }
    }
}