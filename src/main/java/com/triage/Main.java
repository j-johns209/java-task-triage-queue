package com.triage;

import java.time.Instant;

public class Main {
    public static void main(String[] args) {
        TriageQueueManager manager = new TriageQueueManager();
        Instant now = Instant.now();

        // 1. Enqueue incoming work items across different priority tiers
        manager.enqueue(new WorkItem("T-101", "Routine batch log audit", Priority.LOW, now));
        manager.enqueue(new WorkItem("T-102", "Production API timeout", Priority.CRITICAL, now.plusSeconds(5)));
        manager.enqueue(new WorkItem("T-103", "SQL data validation alert", Priority.HIGH, now.plusSeconds(10)));
        manager.enqueue(new WorkItem("T-104", "Customer ticket escalation", Priority.HIGH, now.plusSeconds(15)));

        System.out.println("Initial pending queue size: " + manager.getPendingCount());

        // 2. Claim and process tasks in priority + FIFO order
        while (manager.getPendingCount() > 0) {
            WorkItem current = manager.claimNextTask("agent_01").orElseThrow();
            System.out.printf("Claimed [%s] (%s): %s -> Status: %s%n",
                    current.getTaskId(),
                    current.getPriority(),
                    current.getTitle(),
                    current.getStatus());

            manager.completeTask(current.getTaskId());
        }

        System.out.println("All tasks processed. Total completed: " + manager.getCompletedCount());
    }
}
