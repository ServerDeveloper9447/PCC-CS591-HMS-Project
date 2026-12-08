package hospital.repository;

import hospital.exceptions.DuplicateRecordException;
import hospital.exceptions.RecordNotFoundException;
import hospital.interfaces.IRepository;
import java.util.*;
import java.util.function.Function;

// InMemoryRepository works like an in-memory database for storing objects in LinkedHashMap
// storing objects in key-value pair
// T, ID both are generic types, to be inferred later by implementing classes
public class InMemoryRepository<T, ID> implements IRepository<T, ID> {
    private final Map<ID, T> records = new LinkedHashMap<>();
    private final Function<T, ID> idExtractor;

    public InMemoryRepository(Function<T, ID> idExtractor) {
        this.idExtractor = idExtractor;
    }

    @Override
    public void save(T entity) {
        ID id = idExtractor.apply(entity);
        if (records.containsKey(id))
            throw new DuplicateRecordException("ID " + id + " already exists.");
        records.put(id, entity);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(records.values());
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(records.get(id));
    }

    @Override
    public void update(ID id, T entity) {
        if (!records.containsKey(id))
            throw new RecordNotFoundException("No record found with ID " + id + ".");
        if (!id.equals(idExtractor.apply(entity)))
            throw new IllegalArgumentException("Entity ID must match searched ID.");
        records.put(id, entity);
    }

    @Override
    public void delete(ID id) {
        if (records.remove(id) == null)
            throw new RecordNotFoundException("No record found with ID " + id + ".");
    }
}