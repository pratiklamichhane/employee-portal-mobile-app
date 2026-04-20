package com.example.q5emp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.q5emp.model.Employee

class EmployeeDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_EMPLOYEES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_REMOTE_ID INTEGER UNIQUE,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_DEPARTMENT TEXT NOT NULL,
                $COLUMN_SALARY REAL NOT NULL,
                $COLUMN_LATITUDE REAL NOT NULL,
                $COLUMN_LONGITUDE REAL NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EMPLOYEES")
        onCreate(db)
    }

    fun getAllEmployees(): List<Employee> {
        val employees = mutableListOf<Employee>()
        val db = readableDatabase

        db.query(
            TABLE_EMPLOYEES,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_NAME ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                employees.add(
                    Employee(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        remoteId = if (cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_REMOTE_ID))) {
                            null
                        } else {
                            cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_REMOTE_ID))
                        },
                        name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                        department = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPARTMENT)),
                        salary = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SALARY)),
                        latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE)),
                        longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE))
                    )
                )
            }
        }

        return employees
    }

    fun insertEmployee(employee: Employee): Long {
        val values = toContentValues(employee)
        return writableDatabase.insert(TABLE_EMPLOYEES, null, values)
    }

    fun updateSalary(employeeId: Long, newSalary: Double): Boolean {
        val values = ContentValues().apply {
            put(COLUMN_SALARY, newSalary)
        }

        val rowsUpdated = writableDatabase.update(
            TABLE_EMPLOYEES,
            values,
            "$COLUMN_ID = ?",
            arrayOf(employeeId.toString())
        )

        return rowsUpdated > 0
    }

    fun deleteEmployee(employeeId: Long): Boolean {
        val rowsDeleted = writableDatabase.delete(
            TABLE_EMPLOYEES,
            "$COLUMN_ID = ?",
            arrayOf(employeeId.toString())
        )
        return rowsDeleted > 0
    }

    fun upsertRemoteEmployees(remoteEmployees: List<Employee>) {
        val db = writableDatabase
        db.beginTransaction()

        try {
            for (employee in remoteEmployees) {
                val remoteId = employee.remoteId ?: continue
                val values = toContentValues(employee)

                val rowsUpdated = db.update(
                    TABLE_EMPLOYEES,
                    values,
                    "$COLUMN_REMOTE_ID = ?",
                    arrayOf(remoteId.toString())
                )

                if (rowsUpdated == 0) {
                    db.insert(TABLE_EMPLOYEES, null, values)
                }
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun toContentValues(employee: Employee): ContentValues {
        return ContentValues().apply {
            if (employee.remoteId != null) {
                put(COLUMN_REMOTE_ID, employee.remoteId)
            } else {
                putNull(COLUMN_REMOTE_ID)
            }
            put(COLUMN_NAME, employee.name)
            put(COLUMN_DEPARTMENT, employee.department)
            put(COLUMN_SALARY, employee.salary)
            put(COLUMN_LATITUDE, employee.latitude)
            put(COLUMN_LONGITUDE, employee.longitude)
        }
    }

    companion object {
        private const val DATABASE_NAME = "employees.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_EMPLOYEES = "employees"
        private const val COLUMN_ID = "id"
        private const val COLUMN_REMOTE_ID = "remote_id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_DEPARTMENT = "department"
        private const val COLUMN_SALARY = "salary"
        private const val COLUMN_LATITUDE = "latitude"
        private const val COLUMN_LONGITUDE = "longitude"
    }
}