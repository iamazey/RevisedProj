/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

public class Doctor extends Person{
    private String subject;


    public Doctor(String name, int age, String subject) {
        super(name, age);
        setSubject(subject);
        
    }
    public String getSubject() { 
        return subject; 
    }
    public void setSubject(String subject) {
        if (subject == null) subject = "";
        this.subject = subject.trim();
       
    } 
    @Override
       public String getRole() { return "Doctor"; }


    @Override
    public String toString() {
        return String.format("%s - Subject: %s", super.toString(), getSubject());
    }
}
