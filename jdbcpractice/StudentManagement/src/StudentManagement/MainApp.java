package StudentManagement;
import java.util.Scanner;


import StudentManagement.StudentDAO;
import StudentManagement.student;

public class MainApp {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        StudentDAO dao = new StudentDAO();

        while (true) {
            System.out.println("\n--- Student Management System ---");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Delete Student");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int ch = sc.nextInt();

            switch (ch) {

                case 1:
                    student s = new student();
                    sc.nextLine();
                    System.out.print("Name: ");
                    s.setName(sc.nextLine());
                    System.out.print("Email: ");
                    s.setEmail(sc.nextLine());
                    System.out.print("marks: ");
                    s.setMarks(sc.nextDouble());
                    dao.addStudent(s);
                    break;

                case 2:
                    dao.viewAllStudents();
                    break;

                case 3:
                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();
                    dao.deleteStudent(id);
                    break;

                case 4:
                    System.out.println("Thank you 😊");
                    System.exit(0);
            }
        }
    }
}
