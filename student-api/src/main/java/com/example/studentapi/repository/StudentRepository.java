package com.example.studentapi.repository;

import com.example.studentapi.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentRepository {

    List<Student> findAll();

    Optional<Student> findById(Long id);

    Optional<Student> findByEmail(String email);

    Student save(Student student);

    void deleteById(Long id);

    boolean existsById(Long id);

    boolean existsByEmail(String email);
}
