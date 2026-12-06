package pl.wroblewski.rentsport.domain.common;

/**
 * Obiekt domenowy rozpoznawany po tożsamości, a nie po wartościach pól.
 *
 * @param <ID> typ identyfikatora encji
 */
public interface Entity<ID> {

    ID id();
}
