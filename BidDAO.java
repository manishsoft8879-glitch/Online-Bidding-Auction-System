import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BidDAO implements DAO<Bid> {

    private static final String SELECT =
            "SELECT b.item_id, b.user_id, u.name, b.amount, b.bid_time "
          + "FROM bids b JOIN users u ON b.user_id = u.user_id";

    private Bid toBid(ResultSet rs) throws SQLException {
        return new Bid(rs.getString(1), rs.getString(2), rs.getString(3), rs.getDouble(4), rs.getTimestamp(5));
    }

    @Override
    public void save(Bid bid) throws SQLException {
        String sql = "INSERT INTO bids (item_id, user_id, amount) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bid.getItemId());
            ps.setString(2, bid.getUserId());
            ps.setDouble(3, bid.getAmount());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Bid> findAll() throws SQLException {
        List<Bid> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toBid(rs));
            }
        }
        return list;
    }

    public List<Bid> findByItem(String itemId) throws SQLException {
        List<Bid> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE b.item_id = ?")) {
            ps.setString(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toBid(rs));
                }
            }
        }
        return list;
    }
}
