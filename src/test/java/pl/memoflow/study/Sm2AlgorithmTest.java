package pl.memoflow.study;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class Sm2AlgorithmTest {

//    private final SchedulingAlgorithm algorithm = new Sm2Algorithm();

    private static final ZoneId ZONE = ZoneId.of("Europe/Warsaw");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);

    /** Zawsze 14.12.2026, 12:00 czasu polskiego: wynik testu nie zależy od dnia uruchomienia. */
    private final Clock clock = Clock.fixed(TODAY.atTime(12, 0).atZone(ZONE).toInstant(), ZONE);

    private final SchedulingAlgorithm algorithm = new Sm2Algorithm(clock);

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
//        SchedulingState result = algorithm.schedule(new SchedulingState(n, ef, interval), grade);
        SchedulingResult result = algorithm.schedule(new SchedulingState(n, ef, interval), grade);

        assertThat(result.state().repetitions()).isEqualTo(expectedN);
        assertThat(result.state().easinessFactor()).isCloseTo(expectedEf, within(0.0001));
        assertThat(result.state().intervalDays()).isEqualTo(expectedInterval);
        assertThat(result.dueDate()).isEqualTo(TODAY.plusDays(expectedInterval));

//        assertThat(result.repetitions()).isEqualTo(expectedN);
//        assertThat(result.easinessFactor()).isCloseTo(expectedEf, within(0.0001));
//        assertThat(result.intervalDays()).isEqualTo(expectedInterval);
    }

    @Test
    void todayIsTokenFromClockZoneNoUtc() {
        // 15.12.2026, 0:30 w Warszawie, a w UTC wciąż 14.12, 23:30
        Clock justAfterMidnight = Clock.fixed(Instant.parse("2026-12-14T23:30:00Z"), ZONE);
        SchedulingAlgorithm sm2 = new Sm2Algorithm(justAfterMidnight);

        SchedulingResult result = sm2.schedule(new SchedulingState(0, 2.5, 0), 5);

        // „dzisiaj” w Warszawie to 15.12, więc odstęp 1 dzień → 16.12
        assertThat(result.dueDate()).isEqualTo(LocalDate.of(2026, 12, 16));
    }
}
