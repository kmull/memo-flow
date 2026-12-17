package pl.memoflow.study;

public interface SchedulingAlgorithm {
    SchedulingResult schedule(SchedulingState state, int grade);
}
