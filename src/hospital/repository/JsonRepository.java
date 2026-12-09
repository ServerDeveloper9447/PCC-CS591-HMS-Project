package hospital.repository;

import hospital.util.JsonDataLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class JsonRepository<T, ID> extends InMemoryRepository<T, ID> {
    private final Path storagePath;
    private final Function<Map<String, Object>, T> fromMap;
    private final Function<T, Map<String, Object>> toMap;

    public JsonRepository(
            Function<T, ID> idExtractor,
            Path storagePath,
            Function<Map<String, Object>, T> fromMap,
            Function<T, Map<String, Object>> toMap) {
        super(idExtractor);
        this.storagePath = storagePath;
        this.fromMap = fromMap;
        this.toMap = toMap;
        loadFromFile();
    }

    @Override
    public void save(T entity) {
        super.save(entity);
        persist();
    }

    @Override
    public void update(ID id, T entity) {
        super.update(id, entity);
        persist();
    }

    @Override
    public void delete(ID id) {
        super.delete(id);
        persist();
    }

    private void loadFromFile() {
        if (!Files.isRegularFile(storagePath)) {
            return;
        }
        try {
            String content = Files.readString(storagePath);
            for (Map<String, Object> obj : JsonDataLoader.parseObjectArray(content)) {
                super.save(fromMap.apply(obj));
            }
        } catch (IOException | RuntimeException ex) {
            System.err.println("Warning: Failed to load " + storagePath + ": " + ex.getMessage());
        }
    }

    private void persist() {
        List<Map<String, Object>> items = new ArrayList<>();
        for (T entity : findAll()) {
            items.add(toMap.apply(entity));
        }
        try {
            JsonDataLoader.writeObjectArray(storagePath, items);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to save JSON file " + storagePath + ": " + ex.getMessage(), ex);
        }
    }
}
