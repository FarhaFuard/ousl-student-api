
package lk.ousl.api;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@SpringBootApplication
@RestController
@RequestMapping("/api/students")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    private final StudentRepository repository;

    public Application(StudentRepository repository) {
        this.repository = repository;
    }

    // READ ALL
    @GetMapping
    public List<Student> getStudents() {
        return repository.findAll();
    }

    // CREATE
    @PostMapping
    public Student addStudent(@RequestBody StudentRequest request) {
        Student student = new Student();
        student.setName(request.getName());
        student.setCourse(request.getCourse());
        return repository.save(student);
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentRequest updatedStudent) {

        return repository.findById(id).map(student -> {
            student.setName(updatedStudent.getName());
            student.setCourse(updatedStudent.getCourse());
            return ResponseEntity.ok(repository.save(student));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

@Entity
@Table(name = "students")
class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String course;

    public Student() {}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }
}

interface StudentRepository extends JpaRepository<Student, Long> {}

