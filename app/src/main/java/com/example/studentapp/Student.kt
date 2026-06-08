package com.example.studentapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey
    val id: Int,
    val name: String,
    val surname: String,
    val marks: String,
    val subject: String,
    val grade: String,
    val penilai: String
)
