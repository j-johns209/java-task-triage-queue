package com.triage;

import java.time.Instant;
import java.util.Objects;

public class WorkItem implements Comparable<WorkItem> {
    private final String taskId;
    private final String title;
    private final Priority priority;
    private final Instant createdAt;
    private TaskStatus status;
    private String assignedAgent;

    public WorkItem(String taskId, String title, Priority priority, Instant createdAt) {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("Task ID cannot be null or blank.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or blank.");
        }
        this.taskId = taskId.trim();
        this.title = title.trim();
        this.priority = Objects.requireNonNull(priority, "Priority is required.");
        this.createdAt = Objects.requireNonNull(createdAt, "Creation timestamp is required.");
        this.status = TaskStatus.QUEUED;
    }

    public String getTaskId() { return taskId; }
    public String getTitle() { return title; }
    public Priority getPriority() { return priority; }
    public Instant getCreatedAt() { return createdAt; }
    public TaskStatus getStatus() { return status; }
    public String getAssignedAgent() { return assignedAgent; }

    public void assignTo(String agentId) {
        if (agentId == null || agentId.isBlank()) {
            throw new IllegalArgumentException("Agent ID cannot be blank.");
        }
        this.assignedAgent = agentId.trim();
        this.status = TaskStatus.IN_PROGRESS;
    }

    public void markCompleted() {
        if (this.status != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only IN_PROGRESS tasks can be marked COMPLETED.");
        }
        this.status = TaskStatus.COMPLETED;
    }

    public void escalate() {
        this.status = TaskStatus.ESCALATED;
    }

    @Override
    public int compareTo(WorkItem other) {
        int priorityCompare = Integer.compare(this.priority.getRank(), other.priority.getRank());
        if (priorityCompare != 0) {
            return priorityCompare;
        }
        return this.createdAt.compareTo(other.createdAt); // FIFO tie-breaker
    }
}