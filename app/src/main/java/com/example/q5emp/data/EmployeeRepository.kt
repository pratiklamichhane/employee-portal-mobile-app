package com.example.q5emp.data

import android.content.Context
import com.example.q5emp.model.Employee
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class EmployeeRepository(context: Context) {
    private val dbHelper = EmployeeDbHelper(context)

    fun getAllEmployees(): List<Employee> = dbHelper.getAllEmployees()

    fun addEmployee(employee: Employee): Long = dbHelper.insertEmployee(employee)

    fun updateEmployeeSalary(employeeId: Long, newSalary: Double): Boolean =
        dbHelper.updateSalary(employeeId, newSalary)

    fun deleteEmployee(employeeId: Long): Boolean = dbHelper.deleteEmployee(employeeId)

    @Throws(IOException::class)
    fun syncRemoteEmployees(): Int {
        val remoteEmployees = fetchRemoteEmployees()
        dbHelper.upsertRemoteEmployees(remoteEmployees)
        return remoteEmployees.size
    }

    @Throws(IOException::class)
    fun postEmployeeToRemote(employee: Employee): Int? {
        var connection: HttpURLConnection? = null

        try {
            connection = (URL(REMOTE_POST_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
                connectTimeout = 10_000
                readTimeout = 10_000
                doOutput = true
            }

            val payload = JSONObject().apply {
                put("name", employee.name)
                put("department", employee.department)
                put("salary", employee.salary)
                put("latitude", employee.latitude)
                put("longitude", employee.longitude)
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
            }

            val responseCode = connection.responseCode
            val responseBody = (if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            })?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (responseCode !in 200..299) {
                throw IOException("POST failed with status $responseCode: $responseBody")
            }

            return if (responseBody.isNotBlank()) {
                JSONObject(responseBody).optInt("id").takeIf { it > 0 }
            } else {
                null
            }
        } finally {
            connection?.disconnect()
        }
    }

    @Throws(IOException::class)
    private fun fetchRemoteEmployees(): List<Employee> {
        var connection: HttpURLConnection? = null

        try {
            connection = (URL(REMOTE_GET_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
            }

            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                throw IOException("GET failed with status $responseCode")
            }

            val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonText)

            val employees = mutableListOf<Employee>()
            for (index in 0 until jsonArray.length()) {
                val userObject = jsonArray.getJSONObject(index)
                employees.add(parseRemoteUser(userObject))
            }
            return employees
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseRemoteUser(userObject: JSONObject): Employee {
        val remoteId = userObject.optLong("id")
        val name = userObject.optString("name", "Unknown")
        val department = userObject
            .optJSONObject("company")
            ?.optString("name", "General")
            ?: "General"
        val geo = userObject
            .optJSONObject("address")
            ?.optJSONObject("geo")

        val latitude = geo?.optString("lat")?.toDoubleOrNull() ?: 0.0
        val longitude = geo?.optString("lng")?.toDoubleOrNull() ?: 0.0

        return Employee(
            remoteId = remoteId,
            name = name,
            department = department,
            salary = 30000.0 + (remoteId * 1200.0),
            latitude = latitude,
            longitude = longitude
        )
    }

    companion object {
        private const val REMOTE_GET_URL = "https://jsonplaceholder.typicode.com/users"
        private const val REMOTE_POST_URL = "https://jsonplaceholder.typicode.com/posts"
    }
}