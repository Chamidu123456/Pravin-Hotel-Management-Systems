package lk.ijse.hms77.controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.hms77.model.Admin;

public class AdminController {
    public static void addAdmin(Admin ad) {
       try {

            final String DB_URL = "jdbc:mysql://localhost:3306/pos";
            final String DB_USERNAME = "root";
            final String DB_PASSWORD = "ijse";

            Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            String query = "INSERT INTO admin VALUES(?,?,?,?,?)";
            PreparedStatement pstmt = conn.prepareStatement(query);

            pstmt.setString(1 , ad.getAdminId());
            pstmt.setString(2 , ad.getName());
            pstmt.setString(3 , ad.getEmail());
            pstmt.setInt(4 , ad.getPhone());
            pstmt.setString(5 , ad.getRole());

            int result = pstmt.executeUpdate();

            if(result>0) {
                System.out.println("Admin saved successfully!");
            } else {
                System.out.println("Something went wrong!");
            }

            pstmt.close();
            //conn.close();

       } catch(SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
       }

   }

   public static void updateAdmin(Admin ad) {
       try {

            final String DB_URL = "jdbc:mysql://localhost:3306/pos";
            final String DB_USERNAME = "root";
            final String DB_PASSWORD = "ijse";

            Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            String query = "UPDATE customer SET name=?, email=?, phone=?, role=? WHERE Admin Id=?";

            PreparedStatement pstmt = conn.prepareStatement(query);

            pstmt.setString(1 , ad.getName());
            pstmt.setString(2 , ad.getEmail());
            pstmt.setInt(3 , ad.getPhone());
            pstmt.setString(4 , ad.getRole());
            pstmt.setString(5 , ad.getAdminId());

            int result = pstmt.executeUpdate();

            if(result>0) {
                System.out.println("Admin updated successfully!");
            } else {
                System.out.println("Something went wrong!");
            }

            pstmt.close();
            //conn.close();

       } catch(SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
       }

   }

   public static List<Admin> getAllAdmins() {

       List<Admin> adList = new ArrayList<Admin>();

       try {

            final String DB_URL = "jdbc:mysql://localhost:3306/pos";
            final String DB_USERNAME = "root";
            final String DB_PASSWORD = "ijse";

            Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            String query = "SELECT * FROM customer";

            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while(result.next()) {
                String adminId = result.getString("Admin id");
                String name = result.getString("name");
                String email = result.getString("email");
                int phone = result.getInt("phone");
                String role = result.getString("role");

                Admin ad = new Admin(adminId, name, email, phone, role);
                adList.add(ad);
            }

            stmt.close();
            //conn.close();

       } catch(SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
       }

       return adList;

   }

   public static void deleteAdmin(String id) {
       try {

            final String DB_URL = "jdbc:mysql://localhost:3306/pos";
            final String DB_USERNAME = "root";
            final String DB_PASSWORD = "ijse";

            Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            String query = "DELETE FROM admin WHERE Admin id=?";

            PreparedStatement pstmt = conn.prepareStatement(query);

            pstmt.setString(1, id);

            int result = pstmt.executeUpdate();

            if(result>0) {
                System.out.println("Admin deleted successfully!");
            } else {
                System.out.println("Something went wrong!");
            }

            pstmt.close();
            //conn.close();

       } catch(SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
       }

   }

   public static void searchAdmin(String id) {
       try {

            final String DB_URL = "jdbc:mysql://localhost:3306/pos";
            final String DB_USERNAME = "root";
            final String DB_PASSWORD = "ijse";

            Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            String query = "SELECT * FROM admin WHERE id=?";

            PreparedStatement pstmt = conn.prepareStatement(query);

            pstmt.setString(1, id);

            ResultSet result = pstmt.executeQuery();

            if(result.next()) {

                String adminId = result.getString("Admin id");
                String name = result.getString("name");
                String email = result.getString("email");
                int phone = result.getInt("phone");
                String role = result.getString("role");

                System.out.println(adminId + " - " + name + " - " + email + " - " + phone + " - " + role);

            } else {
                System.out.println("Admin not found!");
            }

            pstmt.close();
            //conn.close();

       } catch(SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
       }

   }
    
}
    

    

