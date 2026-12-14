package pl.wroblewski.rentsport.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;
import pl.wroblewski.rentsport.domain.common.Money;

/**
 * Bezpieczny odczyt danych od użytkownika - błędne wartości powodują ponowne pytanie,
 * a nie awarię aplikacji.
 */
class ConsoleInput {

    private final BufferedReader in;
    private final PrintStream out;

    ConsoleInput(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    String readText(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isBlank()) {
                return line.strip();
            }
            out.println("  Wartość nie może być pusta.");
        }
    }

    int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            try {
                int value = Integer.parseInt(line.strip());
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                out.println("  '" + line.strip() + "' nie jest liczbą całkowitą.");
                continue;
            }
            out.println("  Podaj liczbę z zakresu " + min + "-" + max + ".");
        }
    }

    <E extends Enum<E>> E readChoice(String prompt, E[] options, Function<E, String> label) {
        for (E option : options) {
            out.println("  " + (option.ordinal() + 1) + ". " + label.apply(option));
        }
        return options[readInt(prompt, 1, options.length) - 1];
    }

    Optional<Money> readOptionalMoney(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (line.isBlank()) {
                return Optional.empty();
            }
            try {
                return Optional.of(Money.of(line));
            } catch (InvalidValueException e) {
                out.println("  " + e.getMessage());
            }
        }
    }

    List<String> readList(String prompt) {
        return Arrays.stream(readText(prompt).split("[,;\\s]+")).filter(s -> !s.isBlank()).toList();
    }

    private String readLine(String prompt) {
        out.print(prompt);
        try {
            String line = in.readLine();
            if (line == null) {
                throw new InputClosedException();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException("Błąd odczytu z konsoli", e);
        }
    }

    /** Koniec strumienia wejściowego - sygnał do zamknięcia aplikacji. */
    static final class InputClosedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
