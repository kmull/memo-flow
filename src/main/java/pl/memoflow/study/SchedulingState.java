package pl.memoflow.study;

/**
 * Stan powtórek fiszki: liczba udanych powtórek z rzędu (n), współczynnik łatwości (EF), odstęp w dniach (I).
 */
public record SchedulingState(int repetitions, double easinessFactor, int intervalDays) {
}