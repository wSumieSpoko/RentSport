package pl.wroblewski.rentsport.application;

import java.time.LocalDate;

/**
 * Źródło bieżącej daty - pozwala sterować czasem w testach i symulacji.
 */
@FunctionalInterface
public interface DateProvider {

    LocalDate today();
}
