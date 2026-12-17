package pl.memoflow.study;

import java.time.Clock;
import java.time.LocalDate;


public class Sm2Algorithm implements SchedulingAlgorithm {

    private static final double MIN_EASINESS_FACTOR = 1.3;
    private final Clock clock;

    public Sm2Algorithm(Clock clock) {
        this.clock = clock;
    }

    @Override
    public SchedulingResult schedule(SchedulingState state, int grade) {
        int interval;
        int repetitions;

        if (grade >= 3) {
            interval = switch (state.repetitions()) {
                case 0 -> 1;
                case 1 -> 6;
                default -> Math.toIntExact(Math.round(state.intervalDays() * state.easinessFactor()));
            };
            repetitions = state.repetitions() + 1;
        } else {
            repetitions = 0;
            interval = 1;
        }

        // Krok 3: nowy EF (wzór ze SPEC, sekcja 6)
        double easinessFactor = state.easinessFactor()
                + (0.1 - (5 - grade) * (0.08 + (5 - grade) * 0.02));

        // Krok 4: nie mniej niż 1,3
        easinessFactor = Math.max(easinessFactor, MIN_EASINESS_FACTOR);

        SchedulingState newState = new SchedulingState(repetitions, easinessFactor, interval);
        LocalDate now = LocalDate.now(clock).plusDays(interval);
        return new SchedulingResult(newState, now);
    }
}
