import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** All the SQL lives here, so the GUI never deals with the database directly. */
public class MemberDAO {
    // Change these to match your SQL Server setup
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=GymDB;encrypt=true;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASSWORD = "YourPassword123";

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void insert(Member m) throws SQLException {
        String sql = "INSERT INTO Members (FullName, Age, MembershipType, MonthlyFee) VALUES (?, ?, ?, ?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            fill(ps, m);
            ps.executeUpdate();
        }
    }

    public List<Member> selectAll() throws SQLException {
        String sql = "SELECT Id, FullName, Age, MembershipType, MonthlyFee FROM Members ORDER BY Id";
        List<Member> list = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Member(rs.getInt("Id"), rs.getString("FullName"), rs.getInt("Age"),
                        rs.getString("MembershipType"), rs.getBigDecimal("MonthlyFee")));
            }
        }
        return list;
    }

    public void update(Member m) throws SQLException {
        String sql = "UPDATE Members SET FullName = ?, Age = ?, MembershipType = ?, MonthlyFee = ? WHERE Id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            fill(ps, m);
            ps.setInt(5, m.id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Members WHERE Id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, Member m) throws SQLException {
        ps.setString(1, m.fullName);
        ps.setInt(2, m.age);
        ps.setString(3, m.type);
        ps.setBigDecimal(4, m.fee);
    }
}

/**CREATE DATABASE GymDB;
 GO

 USE GymDB;
 GO

 CREATE TABLE Members (
 Id             INT IDENTITY(1,1) PRIMARY KEY,
 FullName       NVARCHAR(100) NOT NULL,
 Age            INT           NOT NULL CHECK (Age BETWEEN 14 AND 100),
 MembershipType NVARCHAR(20)  NOT NULL,
 MonthlyFee     DECIMAL(8,2)  NOT NULL CHECK (MonthlyFee >= 0)
 );
 GO*/
