package pl.memoflow.study;

import java.time.LocalDate;

/** Wynik jednej powtórki: nowy stan fiszki i termin następnej powtórki. */
public record SchedulingResult(SchedulingState state, LocalDate dueDate) {
}
