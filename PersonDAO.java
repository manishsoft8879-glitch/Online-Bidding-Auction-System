import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonDAO implements DAO<Person> {

    // returns a Bidder or a Seller (both are Persons)
    public static Person create(String id, String name, String role) {
        if ("SELLER".equalsIgnoreCase(role)) {
            return new Seller(id, name);
        }
        return new Bidder(id, name);
    }

    @Override
    public void save(Person p) throws SQLException {
        String sql = "INSERT INTO users (user_id, name, role) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getRole());
            ps.executeUpdate();
        }
    }

    public Person findById(String id) throws SQLException {
        String sql = "SELECT user_id, name, role FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return create(rs.getString(1), rs.getString(2), rs.getString(3));
                }
                return null;
            }
        }
    }

    @Override
    public List<Person> findAll() throws SQLException {
        List<Person> list = new ArrayList<>();
        String sql = "SELECT user_id, name, role FROM users";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(create(rs.getString(1), rs.getString(2), rs.getString(3)));
            }
        }
        return list;
    }
}
