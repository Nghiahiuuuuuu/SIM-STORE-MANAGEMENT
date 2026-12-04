package simstore.database;

import java.util.List;

public interface CrudDao<T> {
    boolean insert(T item);
    boolean update(T item);
    boolean delete(int id);
    T findById(int id);
    List<T> findAll();
}
