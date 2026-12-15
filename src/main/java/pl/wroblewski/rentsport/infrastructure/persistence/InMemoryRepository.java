package pl.wroblewski.rentsport.infrastructure.persistence;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import pl.wroblewski.rentsport.domain.common.Entity;
import pl.wroblewski.rentsport.domain.common.Repository;

/**
 * Generyczne repozytorium w pamięci. LinkedHashMap daje dostęp po identyfikatorze w O(1)
 * i zachowuje kolejność dodawania przy wyświetlaniu list.
 *
 * @param <T>  typ encji
 * @param <ID> typ identyfikatora encji
 */
public abstract class InMemoryRepository<T extends Entity<ID>, ID> implements Repository<T, ID> {

    private final Map<ID, T> store = new LinkedHashMap<>();
    private long sequence;

    @Override
    public void save(T entity) {
        Objects.requireNonNull(entity, "entity");
        store.put(entity.id(), entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(store.values());
    }

    protected List<T> findAllMatching(Predicate<? super T> condition) {
        return store.values().stream().filter(condition).toList();
    }

    protected long nextSequence() {
        return ++sequence;
    }
}
