package com.triage;



import com.triage.Priority;
import com.triage.TaskStatus;
import com.triage.TriageQueueManager;
import com.triage.WorkItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TriageQueueManagerTest {

    private TriageQueueManager manager;
    private Instant baseTime;

    @BeforeEach
    void setUp() {
        manager = new TriageQueueManager();
        baseTime = Instant.parse("2026-12-06T12:00:00Z");
    }

    @Test
    void testPriorityRoutingOverArrivalOrder() {
        WorkItem lowTask = new WorkItem("T-101", "Routine log review", Priority.LOW, baseTime);
        WorkItem criticalTask = new WorkItem("T-102", "Production API timeout", Priority.CRITICAL, baseTime.plusSeconds(10));
        WorkItem highTask = new WorkItem("T-103", "SQL validation alert", Priority.HIGH, baseTime.plusSeconds(5));

        manager.enqueue(lowTask);
        manager.enqueue(criticalTask);
        manager.enqueue(highTask);

        assertEquals("T-102", manager.claimNextTask("agent_01").orElseThrow().getTaskId());
        assertEquals("T-103", manager.claimNextTask("agent_02").orElseThrow().getTaskId());
        assertEquals("T-101", manager.claimNextTask("agent_03").orElseThrow().getTaskId());
    }

    @Test
    void testFifoTieBreakerForEqualPriorities() {
        WorkItem firstHigh = new WorkItem("T-201", "First ticket", Priority.HIGH, baseTime);
        WorkItem secondHigh = new WorkItem("T-202", "Second ticket", Priority.HIGH, baseTime.plusSeconds(30));

        manager.enqueue(secondHigh);
        manager.enqueue(firstHigh);

        assertEquals("T-201", manager.claimNextTask("agent_01").orElseThrow().getTaskId());
        assertEquals("T-202", manager.claimNextTask("agent_01").orElseThrow().getTaskId());
    }

    @Test
    void testDuplicateTaskIdRejected() {
        WorkItem item1 = new WorkItem("T-301", "Initial ticket", Priority.MEDIUM, baseTime);
        WorkItem duplicate = new WorkItem("T-301", "Duplicate ticket", Priority.HIGH, baseTime.plusSeconds(5));

        manager.enqueue(item1);
        assertThrows(IllegalStateException.class, () -> manager.enqueue(duplicate));
    }

    @Test
    void testWorkflowStateTransitionsAndCompletionMetrics() {
        WorkItem item = new WorkItem("T-401", "Verify defect batch", Priority.MEDIUM, baseTime);
        manager.enqueue(item);

        // Cannot complete a task before an agent claims it
        assertThrows(IllegalStateException.class, () -> manager.completeTask("T-401"));

        WorkItem claimed = manager.claimNextTask("agent_01").orElseThrow();
        assertEquals(TaskStatus.IN_PROGRESS, claimed.getStatus());
        assertEquals("agent_01", claimed.getAssignedAgent());

        manager.completeTask("T-401");
        assertEquals(TaskStatus.COMPLETED, claimed.getStatus());
        assertEquals(1, manager.getCompletedCount());
    }

    @Test
    void testEscalationRemovesTaskFromPendingQueue() {
        WorkItem item = new WorkItem("T-501", "Tier-3 hardware fault", Priority.HIGH, baseTime);
        manager.enqueue(item);
        assertEquals(1, manager.getPendingCount());

        manager.escalateTask("T-501");
        assertEquals(0, manager.getPendingCount());
        assertEquals(TaskStatus.ESCALATED, item.getStatus());
    }

    @Test
    void testEmptyQueueReturnsEmptyOptional() {
        Optional<WorkItem> result = manager.claimNextTask("agent_01");
        assertTrue(result.isEmpty());
    }
}
