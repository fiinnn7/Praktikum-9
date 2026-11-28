//package com.example.pertemuan4.data.source
//
//import com.example.pertemuan4.data.model.Student
//
//class StudentLocalDataSource{
//    val student = listOf(
//        Student(2027, "Bima Pratama", "Teknik Informatika", 2026),
//        Student(2026, "Alya Putri", "Teknik Informatika", 2026),
//        Student(2028, "Citra Lestari", "Teknik Informatika", 2026),
//        Student(2029, "Dimas Saputra", "Teknik Informatika", 2026),
//        Student(2030, "Nadia Permata", "Teknik Informatika", 2026)
//    )
//
//    fun getStudents(): List<Student> = student
//    fun getStudentById(id: Int): Student? =
//        student.find { it.id == id }
//}