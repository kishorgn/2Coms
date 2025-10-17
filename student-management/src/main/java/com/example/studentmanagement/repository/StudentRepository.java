package com.example.studentmanagement.repository;

import com.example.studentmanagement.model.Student;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class StudentRepository {
    private final Map<Long, Student> idToStudent = new ConcurrentHashMap<>();
    private final Map<String, Long> emailToId = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1000);

    public StudentRepository() {
        // Hardcoded seed data
        save(new Student(null, "Alice Johnson", "alice@example.com", "Mathematics"));
        save(new Student(null, "Bob Smith", "bob@example.com", "Computer Science"));
        save(new Student(null, "Carol Lee", "carol@example.com", "Computer Science"));
    }

    public List<Student> findAll() {
        return new ArrayList<>(idToStudent.values());
    }

    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(idToStudent.get(id));
    }

    public Optional<Student> findByEmail(String email) {
        Long id = emailToId.get(normalize(email));
        if (id == null) return Optional.empty();
        return Optional.ofNullable(idToStudent.get(id));
    }

    public Student save(Student student) {
        if (student.getId() == null) {
            long newId = idSequence.incrementAndGet();
            student.setId(newId);
        }
        idToStudent.put(student.getId(), student);
        emailToId.put(normalize(student.getEmail()), student.getId());
        return student;
    }

    public void deleteById(Long id) {
        Student removed = idToStudent.remove(id);
        if (removed != null) {
            emailToId.remove(normalize(removed.getEmail()));
        }
    }

    public boolean existsById(Long id) {
        return idToStudent.containsKey(id);
    }

    public boolean emailInUseByAnother(String email, Long currentId) {
        Long id = emailToId.get(normalize(email));
        return id != null && !Objects.equals(id, currentId);
    }

    private String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
