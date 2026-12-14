package pl.memoflow.study;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class Sm2AlgorithmTest {

    private final SchedulingAlgorithm algorithm = new Sm2Algorithm();

//    @Test
//    void newCardWithPerfectGradeGetsOneDayInterval() {
//        // given: nowa fiszka (n=0, EF=2.5, I=0)
//        SchedulingState state = new SchedulingState(0, 2.5, 0);
//
//        // when: ocena 5
//        SchedulingState result = algorithm.schedule(state, 5);
//
//        // then: (1, 2.6, 1) SPEC, Sekcja 6, przypadek 1
//        assertThat(result.repetitions()).isEqualTo(1);
//        assertThat(result.easinessFactor()).isCloseTo(2.6, within(0.0001));
//        assertThat(result.intervalDays()).isEqualTo(1);
//    }
//
//    @Test
//    void cardWithPerfectGradeGetsSixDayInterval() {
//        // given: powtórka fiszki (n=1, EF=2.6, I=1)
//        SchedulingState state = new SchedulingState(1, 2.6, 1);
//
//        // when: ocena 5
//        SchedulingState result = algorithm.schedule(state, 5);
//
//        // then: (2, 2.7, 6) SPEC, sekcja 6, przypadek 2
//        assertThat(result.repetitions()).isEqualTo(2);
//        assertThat(result.easinessFactor()).isCloseTo(2.7, within(0.0001));
//        assertThat(result.intervalDays()).isEqualTo(6);
//    }

    @ParameterizedTest(name = "#{0}: ({1}, {2}, {3}) + ocena {4} -> ({5}, {6}, {7})")
    @CsvSource({
            // #, n,  EF,  I, q, n',  EF',  I'
            "1, 0, 2.5,  0, 5, 1, 2.6,   1",
            "2, 1, 2.6,  1, 5, 2, 2.7,   6",
            "3, 2, 2.7,  6, 5, 3, 2.8,  16",
            "4, 0, 2.5,  0, 3, 1, 2.36,  1",
            "5, 0, 2.5,  0, 4, 1, 2.5,   1",
            "6, 3, 2.8, 16, 0, 0, 2.0,   1",
            "7, 0, 1.3,  0, 0, 0, 1.3,   1",
            "8, 2, 2.5,  6, 2, 0, 2.18,  1",
            "9, 2, 2.6,  6, 5, 3, 2.7,  16",
    })
    void specCases(int caseNo, int n, double ef, int interval, int grade,
                   int expectedN, double expectedEf, int expectedInterval) {
        SchedulingState result = algorithm.schedule(new SchedulingState(n, ef, interval), grade);

        assertThat(result.repetitions()).isEqualTo(expectedN);
        assertThat(result.easinessFactor()).isCloseTo(expectedEf, within(0.0001));
        assertThat(result.intervalDays()).isEqualTo(expectedInterval);
    }
}
