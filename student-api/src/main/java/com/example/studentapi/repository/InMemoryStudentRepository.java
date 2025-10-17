package com.example.studentapi.repository;

import com.example.studentapi.model.Student;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryStudentRepository implements StudentRepository {

    private final Map<Long, Student> studentsById = new ConcurrentHashMap<>();
    private final Map<String, Long> idByEmail = new ConcurrentHashMap<>();

    public InMemoryStudentRepository() {
        // preload hardcoded students
        internalPut(new Student(1L, "Alice Johnson", "alice@example.com", "Mathematics"));
        internalPut(new Student(2L, "Bob Smith", "bob@example.com", "Computer Science"));
        internalPut(new Student(3L, "Carol Davis", "carol@example.com", "Computer Science"));
    }

    private void internalPut(Student student) {
        studentsById.put(student.getId(), student);
        idByEmail.put(student.getEmail(), student.getId());
    }

    @Override
    public List<Student> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(studentsById.values()));
    }

    @Override
    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(studentsById.get(id));
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        Long id = idByEmail.get(email);
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(studentsById.get(id));
    }

    @Override
    public Student save(Student student) {
        Student existing = studentsById.get(student.getId());
        if (existing != null && !existing.getEmail().equals(student.getEmail())) {
            idByEmail.remove(existing.getEmail());
        }
        studentsById.put(student.getId(), student);
        idByEmail.put(student.getEmail(), student.getId());
        return student;
    }

    @Override
    public void deleteById(Long id) {
        Student removed = studentsById.remove(id);
        if (removed != null) {
            idByEmail.remove(removed.getEmail());
        }
    }

    @Override
    public boolean existsById(Long id) {
        return studentsById.containsKey(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return idByEmail.containsKey(email);
    }
}
