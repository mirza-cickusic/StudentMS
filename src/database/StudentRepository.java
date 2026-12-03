
package repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import database.DatabaseConnection;
import models.Student;
import org.bson.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mongodb.client.model.Filters.eq;

public class StudentRepository {

    private final MongoCollection<Document> collection;

    public StudentRepository() {
        MongoDatabase database = DatabaseConnection.getDatabase();
        collection = database.getCollection("students");
    }

    // Dodavanje studenta
    public void addStudent(Student student) {

        Document document = new Document("_id", student.getId())
                .append("name", student.getName())
                .append("surname", student.getSurname())
                .append("email", student.getEmail())
                .append("year", student.getYear())
                .append("grades", student.getGrades());

        collection.insertOne(document);
    }

    // Učitavanje svih studenata
    public List<Student> getAllStudents() {

        List<Student> students = new ArrayList<>();

        for (Document document : collection.find()) {
            students.add(convertToStudent(document));
        }

        return students;
    }

    // Pretraga po email adresi
    public Student findByEmail(String email) {

        Document document = collection.find(eq("email", email)).first();

        if (document == null) {
            return null;
        }

        return convertToStudent(document);
    }

    // Izmjena studenta
    public void updateStudent(Student student) {

        Document updatedData = new Document("name", student.getName())
                .append("surname", student.getSurname())
                .append("email", student.getEmail())
                .append("year", student.getYear())
                .append("grades", student.getGrades());

        collection.updateOne(
                eq("_id", student.getId()),
                new Document("$set", updatedData)
        );
    }

    // Brisanje studenta
    public void deleteStudent(String id) {
        collection.deleteOne(eq("_id", id));
    }

    // Pretvaranje MongoDB dokumenta u Java objekat
    private Student convertToStudent(Document document) {

        Document gradeDocument = document.get("grades", Document.class);

        Map<String, Integer> grades = new HashMap<>();

        if (gradeDocument != null) {
            for (String subject : gradeDocument.keySet()) {
                grades.put(subject, gradeDocument.getInteger(subject));
            }
        }

        return new Student(
                document.getString("_id"),
                document.getString("name"),
                document.getString("surname"),
                document.getString("email"),
                document.getInteger("year"),
                grades
        );
    }
}
