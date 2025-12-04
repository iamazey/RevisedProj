/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

public class Patient extends Person {
    private String studentId;


    public Patient(String name, int age, String studentId) {
        super(name, age);
        setPatientId(studentId);
}


    public String getPatientId() { return studentId; }
        public void setPatientId(String studentId) {
            if (studentId == null) studentId = "";
            this.studentId = studentId.trim();
}


    @Override
    public String getRole() { return "Patient"; }


    @Override
    public String toString() {
        // Polymorphism: still a Person, but we include studentId too
        return String.format("%s - ID: %s", super.toString(), getPatientId());
    }
}

