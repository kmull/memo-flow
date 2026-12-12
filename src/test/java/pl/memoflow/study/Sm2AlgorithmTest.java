package pl.memoflow.study;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

public class Sm2AlgorithmTest {

    private final SchedulingAlgorithm algorithm = new Sm2Algorithm();

    @Test
    void newCardWithPerfectGradeGetsOneDayInterval() {
        // given: nowa fiszka (n=0, EF=2.5, I=0)
        SchedulingState state = new SchedulingState(0, 2.5, 0);

        // when: ocena 5
        SchedulingState result = algorithm.schedule(state, 5);

        // then: (1, 2.6, 1) SPEC, Sekcja 6, przypadek 1
        assertThat(result.repetitions()).isEqualTo(1);
        assertThat(result.easinessFactor()).isCloseTo(2.6, within(0.0001));
        assertThat(result.intervalDays()).isEqualTo(1);
    }

    @Test
    void cardWithPerfectGradeGetsSixDayInterval() {
        // given: powtórka fiszki (n=1, EF=2.6, I=1)
        SchedulingState state = new SchedulingState(1, 2.6, 1);

        // when: ocena 5
        SchedulingState result = algorithm.schedule(state, 5);

        // then: (2, 2.7, 6) SPEC, sekcja 6, przypadek 2
        assertThat(result.repetitions()).isEqualTo(2);
        assertThat(result.easinessFactor()).isCloseTo(2.7, within(0.0001));
        assertThat(result.intervalDays()).isEqualTo(6);
    }
}
