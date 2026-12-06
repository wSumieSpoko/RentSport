# RentSport – wypożyczalnia sprzętu sportowego

Projekt zaliczeniowy z przedmiotu *Zaawansowane techniki obiektowe*.
Autor: Mateusz Wróblewski, nr albumu 94308.

Konsolowa aplikacja obsługująca wypożyczalnię sprzętu sportowego (narty, snowboardy,
rowery, kajaki): wypożyczenia z limitami, zwroty z rozliczeniem (rabaty i kara za zwłokę),
przedłużanie wypożyczeń oraz serwis sprzętu.

## Wymagania

- Java 21 (JDK)
- Maven 3.9+ (lub Maven wbudowany w IntelliJ IDEA)

## Budowanie

```bash
mvn clean package
```

Polecenie kompiluje kod, uruchamia wszystkie testy i tworzy plik `target/rentsport-1.0.jar`.

## Uruchomienie aplikacji

```bash
java -jar target/rentsport-1.0.jar
```

lub bez budowania pliku JAR:

```bash
mvn -q compile exec:java
```

W IntelliJ IDEA: otwórz katalog projektu jako projekt Maven i uruchom klasę
`pl.wroblewski.rentsport.Main`.

## Uruchomienie testów

```bash
mvn test
```

Testy jednostkowe (JUnit 5) znajdują się w `src/test/java`. Scenariusze BDD
(Zakładając / Gdy / Wtedy) są w klasie `RentalScenariosTest`.

## Struktura

| Pakiet | Warstwa |
|---|---|
| `pl.wroblewski.rentsport.domain` | model domeny (encje, obiekty wartości, agregat, reguły, interfejsy repozytoriów) |
| `pl.wroblewski.rentsport.application` | serwisy aplikacyjne – przypadki użycia |
| `pl.wroblewski.rentsport.infrastructure` | repozytoria w pamięci, dziennik zdarzeń, data systemowa |
| `pl.wroblewski.rentsport.ui` | interfejs konsolowy |
