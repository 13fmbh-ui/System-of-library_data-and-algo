// Req 1: Core Entity - Representation of a Library Member / Student
// Time Complexity for object creation: O(1)

public class Member {

    String name;
    int id;
    int year;
    String status;
    int age;
    String nationality;

    public Member(int year) {
        this.year = year;
    }

    public Member(int id, String name, int year, String status, int age, String nationality) {
        this.id = id;
        this.name = name;
        this.year = year;
        this.status = status;
        this.age = age;
        this.nationality = nationality;
    }
}
