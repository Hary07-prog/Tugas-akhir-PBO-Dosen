package academic.dao;

import java.sql.SQLException;
import java.util.List;

public interface CrudDao<T> {
    List<T> findAll() throws SQLException;
    int insert(T item) throws SQLException;
    int update(T item) throws SQLException;
    int delete(int id) throws SQLException;
}
