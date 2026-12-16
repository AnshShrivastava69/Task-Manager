package com.Ansh.taskmanager.dto;

public class TaskStatsDTO {
    private long totalTasks;
    private long pendingTasks;
    private long inProgressTasks;
    private long completedTasks;
    private double completionPercentage;

    public TaskStatsDTO(long completedTasks, long inProgressTasks
            , long pendingTasks, long totalTasks, double completionPercentage) {
        this.completedTasks = completedTasks;
        this.inProgressTasks = inProgressTasks;
        this.pendingTasks = pendingTasks;
        this.totalTasks = totalTasks;
        this.completionPercentage = completionPercentage;
    }

    public long getCompletedTasks() {
        return completedTasks;
    }

    public long getInProgressTasks() {
        return inProgressTasks;
    }

    public long getPendingTasks() {
        return pendingTasks;
    }

    public long getTotalTasks() {
        return totalTasks;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }
}
