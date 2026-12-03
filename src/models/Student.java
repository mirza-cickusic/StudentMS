
package models;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Student {

    private final String id;
    private String name;
    private String surname;
    private String email;
    private int year;
    private Map<String, Integer> grades;

    // Konstruktor za novog studenta
    public Student(String name, String surname, String email,
                   int year, Map<String, Integer> grades) {

        this(UUID.randomUUID().toString(),
                name, surname, email, year, grades);
    }

    // Konstruktor za studenta učitanog iz MongoDB-a
    public Student(String id, String name, String surname,
                   String email, int year,
                   Map<String, Integer> grades) {

        this.id = id;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.year = year;
        this.grades = new HashMap<>(grades);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getEmail() {
        return email;
    }

    public int getYear() {
        return year;
    }

    public Map<String, Integer> getGrades() {
        return grades;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setGrades(Map<String, Integer> grades) {
        this.grades = new HashMap<>(grades);
    }

    public double calculateAverageGrade() {
        if (grades == null || grades.isEmpty()) {
            return 0;
        }

        return grades.values().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
    }

    @Override
    public String toString() {
        return name + " " + surname;
    }
}
