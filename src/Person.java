/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

public abstract class Person {
    private String name;
    private int age;


    public Person(String name, int age) {
        setName(name);
        setAge(age);
}

    public String getName() { return name; }
    public void setName(String name) {
    if (name == null) name = "";
        this.name = name.trim();
}


    public int getAge() { return age; }
    public void setAge(int age) {
    if (age < 0) age = 0;
        this.age = age;
}

    public abstract String getRole();


    @Override
    public String toString() {
    return String.format("%s (age %d) - %s", getName(), getAge(), getRole());
    }
}

