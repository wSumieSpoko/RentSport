package pl.wroblewski.rentsport.domain.common;

import java.util.List;
import java.util.Optional;

/**
 * Wspólny kontrakt repozytoriów encji.
 *
 * @param <T>  typ encji
 * @param <ID> typ identyfikatora encji
 */
public interface Repository<T extends Entity<ID>, ID> {

    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();
}
