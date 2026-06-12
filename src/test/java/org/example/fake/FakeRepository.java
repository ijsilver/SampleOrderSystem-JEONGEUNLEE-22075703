package org.example.fake;

import org.example.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class FakeRepository<T> implements Repository<T, Long> {

    private final List<T> store = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public T save(T entity) {
        store.add(entity);
        return entity;
    }

    @Override
    public Optional<T> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store);
    }

    @Override
    public T update(Long id, T entity) {
        return entity;
    }

    @Override
    public boolean deleteById(Long id) {
        return false;
    }
}
