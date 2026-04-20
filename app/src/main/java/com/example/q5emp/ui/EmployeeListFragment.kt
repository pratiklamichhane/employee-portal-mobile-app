package com.example.q5emp.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.q5emp.R
import com.example.q5emp.model.Employee
import com.example.q5emp.viewmodel.EmployeeViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class EmployeeListFragment : Fragment(R.layout.fragment_employee_list) {
    private val viewModel: EmployeeViewModel by activityViewModels()

    private var selectedEmployeeId: Long? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nameInput = view.findViewById<TextInputEditText>(R.id.inputName)
        val departmentInput = view.findViewById<TextInputEditText>(R.id.inputDepartment)
        val salaryInput = view.findViewById<TextInputEditText>(R.id.inputSalary)
        val latitudeInput = view.findViewById<TextInputEditText>(R.id.inputLatitude)
        val longitudeInput = view.findViewById<TextInputEditText>(R.id.inputLongitude)
        val updateSalaryInput = view.findViewById<TextInputEditText>(R.id.inputUpdateSalary)

        val selectedText = view.findViewById<TextView>(R.id.tvSelectedEmployee)
        val addButton = view.findViewById<MaterialButton>(R.id.btnAddEmployee)
        val refreshButton = view.findViewById<MaterialButton>(R.id.btnRefreshRemote)
        val updateButton = view.findViewById<MaterialButton>(R.id.btnUpdateSalary)
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvEmployees)

        val adapter = EmployeeAdapter(
            onEmployeeSelected = { employee ->
                selectedEmployeeId = employee.id
                selectedText.text = getString(R.string.selected_employee, employee.name)
            },
            onDeleteClicked = { employee ->
                viewModel.deleteEmployee(employee.id)
                if (selectedEmployeeId == employee.id) {
                    selectedEmployeeId = null
                    selectedText.text = getString(R.string.select_employee)
                }
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        addButton.setOnClickListener {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            val department = departmentInput.text?.toString()?.trim().orEmpty()
            val salary = salaryInput.text?.toString()?.toDoubleOrNull()
            val latitude = latitudeInput.text?.toString()?.toDoubleOrNull()
            val longitude = longitudeInput.text?.toString()?.toDoubleOrNull()

            if (name.isBlank() || department.isBlank() || salary == null || latitude == null || longitude == null) {
                showToast("Enter valid name, department, salary, latitude and longitude.")
                return@setOnClickListener
            }

            viewModel.addEmployee(name, department, salary, latitude, longitude)

            nameInput.setText("")
            departmentInput.setText("")
            salaryInput.setText("")
            latitudeInput.setText("")
            longitudeInput.setText("")
        }

        updateButton.setOnClickListener {
            val selectedId = selectedEmployeeId
            if (selectedId == null) {
                showToast("Select an employee first.")
                return@setOnClickListener
            }

            val newSalary = updateSalaryInput.text?.toString()?.toDoubleOrNull()
            if (newSalary == null) {
                showToast("Enter a valid salary value.")
                return@setOnClickListener
            }

            viewModel.updateSalary(selectedId, newSalary)
            updateSalaryInput.setText("")
        }

        refreshButton.setOnClickListener {
            viewModel.refreshEmployeesFromRemote()
        }

        viewModel.employees.observe(viewLifecycleOwner) { employees ->
            adapter.submitList(employees)
            keepSelectionIfStillExists(employees, selectedText)
        }

        viewModel.events.observe(viewLifecycleOwner) { message ->
            if (message.isNotBlank()) {
                showToast(message)
            }
        }
    }

    private fun keepSelectionIfStillExists(employees: List<Employee>, selectedText: TextView) {
        val selectedId = selectedEmployeeId ?: return
        val selectedEmployee = employees.firstOrNull { it.id == selectedId }
        if (selectedEmployee == null) {
            selectedEmployeeId = null
            selectedText.text = getString(R.string.select_employee)
        } else {
            selectedText.text = getString(R.string.selected_employee, selectedEmployee.name)
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}