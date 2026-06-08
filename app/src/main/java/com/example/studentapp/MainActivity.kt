package com.example.studentapp

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.studentapp.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: StudentDatabase
    private lateinit var dao: StudentDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        db = StudentDatabase.getDatabase(this)
        dao = db.studentDao()

        binding.btnAdd.setOnClickListener { addStudent() }
        binding.btnDelete.setOnClickListener { deleteStudent() }
        binding.btnUpdate.setOnClickListener { updateStudent() }
        binding.btnViewAll.setOnClickListener { viewAllStudents() }
    }

    private fun getFieldValues(): Student? {
        val idStr = binding.etId.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val surname = binding.etSurname.text.toString().trim()
        val marks = binding.etMarks.text.toString().trim()
        val subject = binding.etSubject.text.toString().trim()
        val grade = binding.etGrade.text.toString().trim()
        val penilai = binding.etPenilai.text.toString().trim()

        if (idStr.isEmpty()) {
            showError("Please enter an ID")
            return null
        }
        val id = idStr.toIntOrNull()
        if (id == null) {
            showError("ID must be a number")
            return null
        }
        return Student(id, name, surname, marks, subject, grade, penilai)
    }

    private fun addStudent() {
        val student = getFieldValues() ?: return

        if (student.name.isEmpty() || student.surname.isEmpty()) {
            showError("Name and Surname are required")
            return
        }

        lifecycleScope.launch {
            val existing = dao.getStudentById(student.id)
            if (existing != null) {
                runOnUiThread { showError("Student with ID ${student.id} already exists") }
                return@launch
            }
            dao.insert(student)
            runOnUiThread {
                Toast.makeText(this@MainActivity, "Student added successfully!", Toast.LENGTH_SHORT).show()
                clearFields()
            }
        }
    }

    private fun deleteStudent() {
        val idStr = binding.etId.text.toString().trim()
        if (idStr.isEmpty()) {
            showError("Please enter an ID to delete")
            return
        }
        val id = idStr.toIntOrNull() ?: run {
            showError("ID must be a number")
            return
        }

        lifecycleScope.launch {
            val student = dao.getStudentById(id)
            if (student == null) {
                runOnUiThread { showNoDataFound() }
                return@launch
            }
            dao.deleteById(id)
            runOnUiThread {
                Toast.makeText(this@MainActivity, "Student deleted!", Toast.LENGTH_SHORT).show()
                clearFields()
            }
        }
    }

    private fun updateStudent() {
        val student = getFieldValues() ?: return

        lifecycleScope.launch {
            val existing = dao.getStudentById(student.id)
            if (existing == null) {
                runOnUiThread { showNoDataFound() }
                return@launch
            }
            dao.update(student)
            runOnUiThread {
                Toast.makeText(this@MainActivity, "Student updated!", Toast.LENGTH_SHORT).show()
                clearFields()
            }
        }
    }

    private fun viewAllStudents() {
        val idStr = binding.etId.text.toString().trim()

        lifecycleScope.launch {
            // If ID is entered, show single student; otherwise show all
            if (idStr.isNotEmpty()) {
                val id = idStr.toIntOrNull()
                if (id != null) {
                    val student = dao.getStudentById(id)
                    runOnUiThread {
                        if (student == null) {
                            showNoDataFound()
                        } else {
                            showStudentDialog(listOf(student))
                        }
                    }
                    return@launch
                }
            }

            val students = dao.getAllStudents()
            runOnUiThread {
                if (students.isEmpty()) {
                    showNoDataFound()
                } else {
                    showStudentDialog(students)
                }
            }
        }
    }

    private fun showStudentDialog(students: List<Student>) {
        val sb = StringBuilder()
        students.forEach { s ->
            sb.append("id : ${s.id}\n")
            sb.append("Name : ${s.name}\n")
            sb.append("Surname : ${s.surname}\n")
            sb.append("Marks : ${s.marks}\n")
            sb.append("Subject : ${s.subject}\n")
            sb.append("Grade : ${s.grade}\n")
            sb.append("Penilai : ${s.penilai}\n")
            if (students.size > 1) sb.append("\n─────────────────\n\n")
        }

        // Populate fields with last viewed student
        val first = students.first()
        binding.etId.setText(first.id.toString())
        binding.etName.setText(first.name)
        binding.etSurname.setText(first.surname)
        binding.etMarks.setText(first.marks)
        binding.etSubject.setText(first.subject)
        binding.etGrade.setText(first.grade)
        binding.etPenilai.setText(first.penilai)

        AlertDialog.Builder(this)
            .setTitle("All Data")
            .setMessage(sb.toString().trimEnd())
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showNoDataFound() {
        AlertDialog.Builder(this)
            .setTitle("ERROR")
            .setMessage("NO DATA FOUND")
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun clearFields() {
        binding.etId.text?.clear()
        binding.etName.text?.clear()
        binding.etSurname.text?.clear()
        binding.etMarks.text?.clear()
        binding.etSubject.text?.clear()
        binding.etGrade.text?.clear()
        binding.etPenilai.text?.clear()
    }
}
