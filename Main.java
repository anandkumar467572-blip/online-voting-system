

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

    // ================= DATABASE DETAILS =================

    static final String URL =
            "jdbc:mysql://localhost:3306/online_voting_system";

    static final String USER = "root";

    // Apna existing MySQL root password yahan likho
    static final String PASSWORD = "MyNewPassword@2026";

    static Scanner sc = new Scanner(System.in);

    // ================= MAIN =================

    public static void main(String[] args) {

        try (Connection con =
                     DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println();
            System.out.println("======================================");
            System.out.println("          ONLINE VOTING SYSTEM");
            System.out.println("======================================");
            System.out.println("MySQL Connected Successfully!");

            createTables(con);

            addDefaultCandidates(con);

            mainMenu(con);

        } catch (SQLException e) {

            System.out.println();
            System.out.println("Database Connection Failed!");
            System.out.println(e.getMessage());
        }
    }

    // ================= MAIN MENU =================

    static void mainMenu(Connection con) {

        while (true) {

            System.out.println();
            System.out.println("========== MAIN MENU ==========");
            System.out.println("1. Register Voter");
            System.out.println("2. View Voters");
            System.out.println("3. View Candidates");
            System.out.println("4. Cast Vote");
            System.out.println("5. View Result");
            System.out.println("6. Exit");
            System.out.println("7. Admin Login");
            System.out.println("===============================");

            System.out.print("Enter your choice: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    registerVoter(con);
                    break;

                case "2":
                    viewVoters(con);
                    break;

                case "3":
                    viewCandidates(con);
                    break;

                case "4":
                    castVote(con);
                    break;

                case "5":
                    viewResult(con);
                    break;

                case "6":
                    System.out.println();
                    System.out.println("Thank you for using Online Voting System!");
                    return;

                case "7":
                    adminLogin(con);
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    // ================= CREATE TABLES =================

    static void createTables(Connection con) throws SQLException {

        String votersTable = """
                CREATE TABLE IF NOT EXISTS voters (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    name VARCHAR(100) NOT NULL,
                    username VARCHAR(50) NULL,
                    password VARCHAR(100) NULL,
                    has_voted BOOLEAN DEFAULT FALSE,
                    email VARCHAR(100) UNIQUE
                )
                """;

        String candidatesTable = """
                CREATE TABLE IF NOT EXISTS candidates (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    name VARCHAR(100) NOT NULL,
                    party VARCHAR(100) NOT NULL,
                    votes INT DEFAULT 0
                )
                """;

        String votesTable = """
                CREATE TABLE IF NOT EXISTS votes (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    voter_id INT UNIQUE,
                    candidate_id INT,
                    vote_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (voter_id) REFERENCES voters(id),
                    FOREIGN KEY (candidate_id) REFERENCES candidates(id)
                )
                """;

        String adminsTable = """
                CREATE TABLE IF NOT EXISTS admins (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL
                )
                """;

        try (Statement st = con.createStatement()) {

            st.executeUpdate(votersTable);
            st.executeUpdate(candidatesTable);
            st.executeUpdate(votesTable);
            st.executeUpdate(adminsTable);
        }

        System.out.println("Database Tables Ready!");
    }

    // ================= DEFAULT CANDIDATES =================

    static void addDefaultCandidates(Connection con)
            throws SQLException {

        String checkSql = "SELECT COUNT(*) FROM candidates";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(checkSql)) {

            if (rs.next() && rs.getInt(1) == 0) {

                String sql =
                        "INSERT INTO candidates (name, party) VALUES (?, ?)";

                try (PreparedStatement ps =
                             con.prepareStatement(sql)) {

                    ps.setString(1, "Rahul Sharma");
                    ps.setString(2, "Party A");
                    ps.executeUpdate();

                    ps.setString(1, "Priya Singh");
                    ps.setString(2, "Party B");
                    ps.executeUpdate();

                    ps.setString(1, "Amit Kumar");
                    ps.setString(2, "Party C");
                    ps.executeUpdate();
                }

                System.out.println("Default Candidates Added!");
            }
        }
    }

    // ================= VOTER REGISTRATION =================

    static void registerVoter(Connection con) {

        System.out.println();
        System.out.println("========== VOTER REGISTRATION ==========");

        System.out.print("Enter voter name: ");
        String name = sc.nextLine();

        System.out.print("Enter voter email: ");
        String email = sc.nextLine();

        if (name.isBlank() || email.isBlank()) {

            System.out.println("Name and email cannot be empty!");
            return;
        }

        String sql =
                "INSERT INTO voters (name, email) VALUES (?, ?)";

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);

            ps.executeUpdate();

            System.out.println();
            System.out.println("Voter registered successfully!");

        } catch (SQLException e) {

            if (e.getMessage().contains("Duplicate")) {

                System.out.println(
                        "This email is already registered!");

            } else {

                System.out.println("Registration failed!");
                System.out.println(e.getMessage());
            }
        }
    }

    // ================= VIEW VOTERS =================

    static void viewVoters(Connection con) {

        System.out.println();
        System.out.println("========== VOTERS ==========");

        String sql = "SELECT * FROM voters";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println(
                        "ID: " + rs.getInt("id")
                        + " | Name: " + rs.getString("name")
                        + " | Email: " + rs.getString("email")
                        + " | Voted: "
                        + rs.getBoolean("has_voted")
                );
            }

            if (!found) {
                System.out.println("No voters registered yet.");
            }

        } catch (SQLException e) {

            System.out.println("Unable to fetch voters!");
            System.out.println(e.getMessage());
        }
    }

    // ================= VIEW CANDIDATES =================

    static void viewCandidates(Connection con) {

        System.out.println();
        System.out.println("========== CANDIDATES ==========");

        String sql =
                "SELECT id, name, party FROM candidates ORDER BY id";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println(
                        "ID: " + rs.getInt("id")
                        + " | Name: " + rs.getString("name")
                        + " | Party: " + rs.getString("party")
                );
            }

            if (!found) {
                System.out.println("No candidates available.");
            }

        } catch (SQLException e) {

            System.out.println("Unable to fetch candidates!");
            System.out.println(e.getMessage());
        }
    }

    // ================= CAST VOTE =================

    static void castVote(Connection con) {

        System.out.println();
        System.out.println("========== CAST VOTE ==========");

        System.out.print("Enter your voter ID: ");

        int voterId;

        try {

            voterId = Integer.parseInt(sc.nextLine());

        } catch (NumberFormatException e) {

            System.out.println("Invalid voter ID!");
            return;
        }

        String voterSql =
                "SELECT * FROM voters WHERE id = ?";

        try (PreparedStatement ps =
                     con.prepareStatement(voterSql)) {

            ps.setInt(1, voterId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    System.out.println("Voter not found!");
                    return;
                }

                if (rs.getBoolean("has_voted")) {

                    System.out.println();
                    System.out.println(
                            "You have already voted!"
                    );

                    return;
                }
            }

        } catch (SQLException e) {

            System.out.println("Unable to verify voter!");
            System.out.println(e.getMessage());
            return;
        }

        System.out.println();
        viewCandidates(con);

        System.out.print("Enter candidate ID: ");

        int candidateId;

        try {

            candidateId =
                    Integer.parseInt(sc.nextLine());

        } catch (NumberFormatException e) {

            System.out.println("Invalid candidate ID!");
            return;
        }

        String candidateSql =
                "SELECT * FROM candidates WHERE id = ?";

        try (PreparedStatement ps =
                     con.prepareStatement(candidateSql)) {

            ps.setInt(1, candidateId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    System.out.println(
                            "Candidate not found!"
                    );

                    return;
                }
            }

        } catch (SQLException e) {

            System.out.println("Unable to verify candidate!");
            System.out.println(e.getMessage());
            return;
        }

        try {

            con.setAutoCommit(false);

            // Insert vote
            String voteSql =
                    "INSERT INTO votes "
                    + "(voter_id, candidate_id) "
                    + "VALUES (?, ?)";

            try (PreparedStatement ps =
                         con.prepareStatement(voteSql)) {

                ps.setInt(1, voterId);
                ps.setInt(2, candidateId);

                ps.executeUpdate();
            }

            // Update voter
            String voterUpdate =
                    "UPDATE voters "
                    + "SET has_voted = TRUE "
                    + "WHERE id = ?";

            try (PreparedStatement ps =
                         con.prepareStatement(voterUpdate)) {

                ps.setInt(1, voterId);

                ps.executeUpdate();
            }

            // Update candidate votes
            String candidateUpdate =
                    "UPDATE candidates "
                    + "SET votes = votes + 1 "
                    + "WHERE id = ?";

            try (PreparedStatement ps =
                         con.prepareStatement(candidateUpdate)) {

                ps.setInt(1, candidateId);

                ps.executeUpdate();
            }

            con.commit();

            System.out.println();
            System.out.println("Vote cast successfully!");
            System.out.println("Thank you for voting.");

        } catch (SQLException e) {

            try {
                con.rollback();
            } catch (SQLException rollbackError) {
                System.out.println(
                        "Rollback failed!"
                );
            }

            System.out.println("Vote failed!");
            System.out.println(e.getMessage());

        } finally {

            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println(
                        "Unable to reset database connection."
                );
            }
        }
    }

    // ================= VIEW RESULT =================

    static void viewResult(Connection con) {

        System.out.println();
        System.out.println("========== VOTING RESULT ==========");

        String sql =
                "SELECT name, party, votes "
                + "FROM candidates "
                + "ORDER BY votes DESC";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println(
                        rs.getString("name")
                        + " | "
                        + rs.getString("party")
                        + " | Votes: "
                        + rs.getInt("votes")
                );
            }

            if (!found) {
                System.out.println("No result available.");
            }

        } catch (SQLException e) {

            System.out.println("Unable to show result!");
            System.out.println(e.getMessage());
        }
    }

    // ================= ADMIN LOGIN =================

    static void adminLogin(Connection con) {

        System.out.println();
        System.out.println("========== ADMIN LOGIN ==========");

        System.out.print("Enter admin username: ");
        String username = sc.nextLine();

        System.out.print("Enter admin password: ");
        String password = sc.nextLine();

        String sql =
                "SELECT * FROM admins "
                + "WHERE username = ? AND password = ?";

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println();
                    System.out.println(
                            "Admin Login Successful!"
                    );

                    adminPanel(con);

                } else {

                    System.out.println();
                    System.out.println(
                            "Invalid username or password!"
                    );
                }
            }

        } catch (SQLException e) {

            System.out.println("Admin login failed!");
            System.out.println(e.getMessage());
        }
    }

    // ================= ADMIN PANEL =================

    static void adminPanel(Connection con) {

        while (true) {

            System.out.println();
            System.out.println("========== ADMIN PANEL ==========");
            System.out.println("1. View Voters");
            System.out.println("2. View Candidates");
            System.out.println("3. Add Candidate");
            System.out.println("4. Delete Candidate");
            System.out.println("5. View Result");
            System.out.println("6. Logout");
            System.out.println("=================================");

            System.out.print("Enter your choice: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    viewVoters(con);
                    break;

                case "2":
                    viewCandidates(con);
                    break;

                case "3":
                    addCandidate(con);
                    break;

                case "4":
                    deleteCandidate(con);
                    break;

                case "5":
                    viewResult(con);
                    break;

                case "6":
                    System.out.println("Admin logged out.");
                    return;

                default:
                    System.out.println(
                            "Invalid choice!"
                    );
            }
        }
    }

    // ================= ADD CANDIDATE =================

    static void addCandidate(Connection con) {

        System.out.println();
        System.out.println("========== ADD CANDIDATE ==========");

        System.out.print("Enter candidate name: ");
        String name = sc.nextLine();

        System.out.print("Enter party name: ");
        String party = sc.nextLine();

        if (name.isBlank() || party.isBlank()) {

            System.out.println(
                    "Candidate name and party cannot be empty!"
            );

            return;
        }

        String sql =
                "INSERT INTO candidates (name, party) "
                + "VALUES (?, ?)";

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, party);

            ps.executeUpdate();

            System.out.println();
            System.out.println(
                    "Candidate added successfully!"
            );

        } catch (SQLException e) {

            System.out.println(
                    "Unable to add candidate!"
            );

            System.out.println(e.getMessage());
        }
    }

    // ================= DELETE CANDIDATE =================

    static void deleteCandidate(Connection con) {

        System.out.println();
        System.out.println("========== DELETE CANDIDATE ==========");

        viewCandidates(con);

        System.out.print("Enter candidate ID to delete: ");

        int candidateId;

        try {

            candidateId =
                    Integer.parseInt(sc.nextLine());

        } catch (NumberFormatException e) {

            System.out.println("Invalid candidate ID!");
            return;
        }

        // Check whether candidate has received votes
        String checkSql =
                "SELECT votes FROM candidates WHERE id = ?";

        try (PreparedStatement ps =
                     con.prepareStatement(checkSql)) {

            ps.setInt(1, candidateId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    System.out.println(
                            "Candidate not found!"
                    );

                    return;
                }

                int votes = rs.getInt("votes");

                if (votes > 0) {

                    System.out.println();
                    System.out.println(
                            "Cannot delete this candidate!"
                    );

                    System.out.println(
                            "Candidate has already received votes."
                    );

                    return;
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Unable to check candidate!"
            );

            System.out.println(e.getMessage());
            return;
        }

        String deleteSql =
                "DELETE FROM candidates WHERE id = ?";

        try (PreparedStatement ps =
                     con.prepareStatement(deleteSql)) {

            ps.setInt(1, candidateId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println();
                System.out.println(
                        "Candidate deleted successfully!"
                );

            } else {

                System.out.println(
                        "Candidate not found!"
                );
            }

        } catch (SQLException e) {

            System.out.println(
                    "Unable to delete candidate!"
            );

            System.out.println(e.getMessage());
        }
    }
}