package pl.memoflow.study;

public interface SchedulingAlgorithm {
    SchedulingState schedule(SchedulingState state, int grade);
}
