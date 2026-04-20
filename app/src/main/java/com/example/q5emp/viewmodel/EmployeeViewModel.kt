package com.example.q5emp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.q5emp.data.EmployeeRepository
import com.example.q5emp.model.Employee
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class EmployeeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = EmployeeRepository(application.applicationContext)
    private val ioExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    private val _employees = MutableLiveData<List<Employee>>(emptyList())
    val employees: LiveData<List<Employee>> = _employees

    private val _events = MutableLiveData<String>()
    val events: LiveData<String> = _events

    init {
        loadEmployeesFromLocal()
        refreshEmployeesFromRemote()
    }

    fun loadEmployeesFromLocal() {
        ioExecutor.execute {
            _employees.postValue(repository.getAllEmployees())
        }
    }

    fun refreshEmployeesFromRemote() {
        ioExecutor.execute {
            try {
                val syncedCount = repository.syncRemoteEmployees()
                _events.postValue("Fetched $syncedCount employees from remote API and synced to SQLite.")
            } catch (exception: Exception) {
                _events.postValue("Remote fetch failed: ${exception.localizedMessage ?: "Unknown error"}")
            }

            _employees.postValue(repository.getAllEmployees())
        }
    }

    fun addEmployee(name: String, department: String, salary: Double, latitude: Double, longitude: Double) {
        ioExecutor.execute {
            val employee = Employee(
                name = name,
                department = department,
                salary = salary,
                latitude = latitude,
                longitude = longitude
            )

            val insertedId = repository.addEmployee(employee)
            if (insertedId <= 0L) {
                _events.postValue("Failed to save employee in SQLite.")
                return@execute
            }

            _events.postValue("Employee saved locally in SQLite.")
            _employees.postValue(repository.getAllEmployees())

            try {
                val remoteId = repository.postEmployeeToRemote(employee)
                if (remoteId != null) {
                    _events.postValue("Employee posted to remote API (remote id $remoteId).")
                } else {
                    _events.postValue("Employee posted to remote API.")
                }
            } catch (exception: Exception) {
                _events.postValue("Saved locally, but POST failed: ${exception.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun updateSalary(employeeId: Long, salary: Double) {
        ioExecutor.execute {
            val updated = repository.updateEmployeeSalary(employeeId, salary)
            if (updated) {
                _events.postValue("Salary updated in SQLite.")
                _employees.postValue(repository.getAllEmployees())
            } else {
                _events.postValue("Could not update salary.")
            }
        }
    }

    fun deleteEmployee(employeeId: Long) {
        ioExecutor.execute {
            val deleted = repository.deleteEmployee(employeeId)
            if (deleted) {
                _events.postValue("Employee deleted from SQLite.")
                _employees.postValue(repository.getAllEmployees())
            } else {
                _events.postValue("Could not delete employee.")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ioExecutor.shutdown()
    }
}