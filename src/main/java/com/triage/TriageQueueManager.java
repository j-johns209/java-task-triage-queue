package com.triage;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;

public class TriageQueueManager {
    private final PriorityQueue<WorkItem> pendingQueue = new PriorityQueue<>();
    private final Map<String, WorkItem> taskRegistry = new HashMap<>();

    public void enqueue(WorkItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot enqueue a null WorkItem.");
        }
        if (taskRegistry.containsKey(item.getTaskId())) {
            throw new IllegalStateException("Duplicate task ID detected: " + item.getTaskId());
        }
        pendingQueue.offer(item);
        taskRegistry.put(item.getTaskId(), item);
    }

    public Optional<WorkItem> claimNextTask(String agentId) {
        WorkItem next = pendingQueue.poll();
        if (next == null) {
            return Optional.empty();
        }
        next.assignTo(agentId);
        return Optional.of(next);
    }

    public void completeTask(String taskId) {
        WorkItem item = getRegisteredTask(taskId);
        item.markCompleted();
    }

    public void escalateTask(String taskId) {
        WorkItem item = getRegisteredTask(taskId);
        pendingQueue.remove(item);
        item.escalate();
    }

    public int getPendingCount() {
        return pendingQueue.size();
    }

    public long getCompletedCount() {
        return taskRegistry.values().stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
                .count();
    }

    private WorkItem getRegisteredTask(String taskId) {
        WorkItem item = taskRegistry.get(taskId);
        if (item == null) {
            throw new IllegalArgumentException("Task ID not found: " + taskId);
        }
        return item;
    }
}
