package StudentManagement;

import java.sql.*;
import java.util.*;

public class StudentDAO {

    public void addStudent(student s) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO students(name,email,marks) VALUES(?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setDouble(3, s.getMarks());

            ps.executeUpdate();
            System.out.println("Student Added Successfully ✅");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewAllStudents() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM students";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                System.out.println(
                    rs.getInt("id") + " | " +
                    rs.getString("name") + " | " +
                    rs.getString("email") + " | " +
                    rs.getDouble("marks")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteStudent(int id) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "DELETE FROM students WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Student Deleted ❌");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
