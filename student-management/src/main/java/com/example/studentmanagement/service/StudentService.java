package com.example.studentmanagement.service;

import com.example.studentmanagement.exception.ConflictException;
import com.example.studentmanagement.exception.NotFoundException;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.StudentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(@NotNull Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found with id: " + id));
    }

    public Student create(@Valid Student student) {
        if (repository.findByEmail(student.getEmail()).isPresent()) {
            throw new ConflictException("Email already in use: " + student.getEmail());
        }
        student.setId(null); // ensure new id
        return repository.save(student);
    }

    public Student update(@NotNull Long id, @Valid Student student) {
        Student existing = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found with id: " + id));

        if (repository.emailInUseByAnother(student.getEmail(), id)) {
            throw new ConflictException("Email already in use: " + student.getEmail());
        }

        existing.setName(student.getName());
        existing.setEmail(student.getEmail());
        existing.setCourse(student.getCourse());
        return repository.save(existing);
    }

    public void delete(@NotNull Long id) {
        Student existing = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found with id: " + id));
        repository.deleteById(existing.getId());
    }
}
