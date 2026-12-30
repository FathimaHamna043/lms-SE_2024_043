package lms.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Repository<T> - a GENERIC class (Week 10).
 * T is "some type, decided by whoever uses the class".
 * A LinkedHashMap gives fast lookup by id and keeps insertion order.
 * The Function tells the repository how to get the id out of a T.
 */
public class Repository<T> {
    private final Map<String, T> store = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    public Repository(Function<T, String> idOf) {
        this.idOf = idOf;
    }

    public void add(T entity) {
        String id = idOf.apply(entity);
        if (store.containsKey(id)) {
            throw new IllegalArgumentException("An entry with id '" + id + "' already exists");
        }
        store.put(id, entity);
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean exists(String id) { return store.containsKey(id); }

    /** Returns a COPY, so callers cannot change the repository by accident. */
    public List<T> findAll() { return new ArrayList<>(store.values()); }

    public List<T> search(Predicate<T> condition) {
        return store.values().stream().filter(condition).toList();
    }

    public int size() { return store.size(); }
}