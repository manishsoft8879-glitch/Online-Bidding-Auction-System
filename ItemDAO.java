import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO implements DAO<Item> {

    // LEFT JOIN gives us the name of the highest bidder too
    private static final String SELECT =
            "SELECT i.*, u.name AS bname, u.role AS brole FROM items i "
          + "LEFT JOIN users u ON i.highest_bidder = u.user_id";

    private Item toItem(ResultSet rs) throws SQLException {
        Person bidder = null;
        String bidderId = rs.getString("highest_bidder");
        if (bidderId != null) {
            bidder = PersonDAO.create(bidderId, rs.getString("bname"), rs.getString("brole"));
        }
        return new Item(rs.getString("item_id"), rs.getString("title"), rs.getDouble("starting_price"),
                rs.getDouble("highest_bid"), bidder, rs.getBoolean("active"),
                rs.getTimestamp("end_time"), rs.getString("seller_id"));
    }

    @Override
    public void save(Item item) throws SQLException {
        String sql = "INSERT INTO items (item_id, title, starting_price, highest_bid, seller_id, active, end_time) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getId());
            ps.setString(2, item.getTitle());
            ps.setDouble(3, item.getStartingPrice());
            ps.setDouble(4, item.getHighestBid());
            ps.setString(5, item.getSellerId());
            ps.setBoolean(6, item.isActive());
            ps.setTimestamp(7, item.getEndTime());   // null is fine for a nullable column
            ps.executeUpdate();
        }
    }

    // saves price, highest bidder and open/closed status
    public void update(Item item) throws SQLException {
        String sql = "UPDATE items SET highest_bid = ?, highest_bidder = ?, active = ? WHERE item_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, item.getHighestBid());
            ps.setString(2, item.getHighestBidder() == null ? null : item.getHighestBidder().getId());
            ps.setBoolean(3, item.isActive());
            ps.setString(4, item.getId());
            ps.executeUpdate();
        }
    }

    public Item findById(String id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE i.item_id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toItem(rs) : null;
            }
        }
    }

    @Override
    public List<Item> findAll() throws SQLException {
        List<Item> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY i.item_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toItem(rs));
            }
        }
        return list;
    }
}
