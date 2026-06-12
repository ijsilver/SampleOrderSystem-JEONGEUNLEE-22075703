package org.example.fake;

import org.example.repository.Repository;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class FakeRepository<T> implements Repository<T, Long> {

    private final List<T> store = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public T save(T entity) {
        if (getId(entity) == null) {
            setId(entity, sequence.getAndIncrement());
        }
        store.add(entity);
        return entity;
    }

    @Override
    public Optional<T> findById(Long id) {
        return store.stream()
                .filter(e -> id.equals(getId(e)))
                .findFirst();
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store);
    }

    @Override
    public T update(Long id, T entity) {
        for (int i = 0; i < store.size(); i++) {
            if (id.equals(getId(store.get(i)))) {
                setId(entity, id);
                store.set(i, entity);
                return entity;
            }
        }
        throw new IllegalArgumentException("Entity with id " + id + " not found");
    }

    @Override
    public boolean deleteById(Long id) {
        return store.removeIf(e -> id.equals(getId(e)));
    }

    private Long getId(T entity) {
        try {
            Method getter = entity.getClass().getMethod("getId");
            Object val = getter.invoke(entity);
            return val == null ? null : ((Number) val).longValue();
        } catch (Exception e) {
            throw new RuntimeException("Entity must have a public getId() method", e);
        }
    }

    private void setId(T entity, Long id) {
        try {
            Method setter = entity.getClass().getMethod("setId", Long.class);
            setter.invoke(entity, id);
        } catch (Exception e) {
            throw new RuntimeException("Entity must have a public setId(Long) method", e);
        }
    }
}
