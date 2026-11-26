import java.sql.SQLException;
import java.util.List;

// Generic interface: T becomes Person, Item or Bid
public interface DAO<T> {
    void save(T obj) throws SQLException;
    List<T> findAll() throws SQLException;
}
