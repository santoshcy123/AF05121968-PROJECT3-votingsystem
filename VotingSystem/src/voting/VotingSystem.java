package voting;

import java.sql.*;
import java.util.Scanner;

public class VotingSystem {

    static final String url =
            "jdbc:mysql://localhost:3306/voting_db";

    static final String user = "root";

    static final String password = "root123";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con =
                    DriverManager.getConnection(url, user, password);

            System.out.println("Database Connected");

            // ADMIN LOGIN

            System.out.print("Enter Username: ");
            String uname = sc.next();

            System.out.print("Enter Password: ");
            String pass = sc.next();

            String loginQuery =
                    "SELECT * FROM admin WHERE username=? AND password=?";

            PreparedStatement loginStmt =
                    con.prepareStatement(loginQuery);

            loginStmt.setString(1, uname);
            loginStmt.setString(2, pass);

            ResultSet loginRs =
                    loginStmt.executeQuery();

            if (!loginRs.next()) {

                System.out.println("Invalid Login");
                return;
            }

            System.out.println("Login Successful");

            while (true) {

                System.out.println("\n===== VOTING SYSTEM =====");
                System.out.println("1. View Candidates");
                System.out.println("2. Add Candidate");
                System.out.println("3. Vote");
                System.out.println("4. View Results");
                System.out.println("5. Exit");

                System.out.print("Enter Choice: ");

                int choice = sc.nextInt();

                switch (choice) {

                    // VIEW CANDIDATES
                    case 1:

                        String viewQuery =
                                "SELECT * FROM candidate";

                        Statement stmt =
                                con.createStatement();

                        ResultSet rs =
                                stmt.executeQuery(viewQuery);

                        System.out.println("\nCANDIDATE DETAILS");

                        while (rs.next()) {

                            System.out.println(
                                    rs.getInt("id") + " | " +
                                    rs.getString("name") + " | " +
                                    rs.getString("party") + " | Votes: " +
                                    rs.getInt("votes")
                            );
                        }

                        break;

                    // ADD CANDIDATE
                    case 2:

                        System.out.print("Enter Candidate ID: ");
                        int id = sc.nextInt();

                        sc.nextLine();

                        System.out.print("Enter Candidate Name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter Party Name: ");
                        String party = sc.nextLine();

                        String insertQuery =
                                "INSERT INTO candidate VALUES(?,?,?,0)";

                        PreparedStatement pst =
                                con.prepareStatement(insertQuery);

                        pst.setInt(1, id);
                        pst.setString(2, name);
                        pst.setString(3, party);

                        pst.executeUpdate();

                        System.out.println("Candidate Added");

                        break;

                    // VOTE
                    case 3:

                        System.out.print("Enter Candidate ID to Vote: ");
                        int voteId = sc.nextInt();

                        String voteQuery =
                                "UPDATE candidate SET votes=votes+1 WHERE id=?";

                        PreparedStatement voteStmt =
                                con.prepareStatement(voteQuery);

                        voteStmt.setInt(1, voteId);

                        int rows =
                                voteStmt.executeUpdate();

                        if (rows > 0) {

                            System.out.println("Vote Added Successfully");

                        } else {

                            System.out.println("Candidate Not Found");
                        }

                        break;

                    // VIEW RESULTS
                    case 4:

                        String resultQuery =
                                "SELECT * FROM candidate ORDER BY votes DESC";

                        Statement resultStmt =
                                con.createStatement();

                        ResultSet resultRs =
                                resultStmt.executeQuery(resultQuery);

                        System.out.println("\nVOTING RESULTS");

                        while (resultRs.next()) {

                            System.out.println(
                                    resultRs.getString("name") +
                                            " | Party: " +
                                            resultRs.getString("party") +
                                            " | Votes: " +
                                            resultRs.getInt("votes")
                            );
                        }

                        break;

                    case 5:

                        System.out.println("Thank You");

                        con.close();

                        System.exit(0);

                    default:

                        System.out.println("Invalid Choice");
                }
            }

        } catch (Exception e) {

            System.out.println(e);
        }
    }
}