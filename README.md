# Java Priority Task & Defect Triage Engine

## Overview
An object-oriented priority queue and workflow triage engine built with **Java 17**, **Maven**, and **JUnit 5**. Designed to model high-volume ticket routing, QA defect triage, and asynchronous task processing with strict state lifecycle enforcement.

## Key Engineering & QA Concepts Demonstrated
- **Priority + FIFO Routing:** Implements `Comparable<WorkItem>` with a `PriorityQueue` to route `CRITICAL`, `HIGH`, `MEDIUM`, and `LOW` tasks by severity first and arrival timestamp (`Instant`) second.
- **Idempotency & Duplicate Prevention:** Uses an O(1) `HashMap` task registry to reject duplicate task IDs before queue insertion.
- **Stateful Workflow Enforcement:** Enforces valid lifecycle transitions (`QUEUED` -> `IN_PROGRESS` -> `COMPLETED` / `ESCALATED`), throwing `IllegalStateException` on invalid operations.
- **Automated Unit & Boundary Testing:** Backed by a 6-test **JUnit 5** suite covering priority ordering, FIFO tie-breaking, duplicate rejection, escalation removal, and empty-queue edge cases.

## How to Run
1. Clone the repository:
   ```bash
   git clone https://github.com/j-johns209/java-task-triage-queue
   cd java-task-triage-queue
   ```
2. Run the automated JUnit 5 test suite:
   ```bash
   mvn test
   ```
3. Run the priority queue simulation:
   ```bash
   mvn compile exec:java -Dexec.mainClass="com.triage.Main"
   ```
   **Sample Output:**
   ```text
   Initial pending queue size: 4
   Claimed [T-102] (CRITICAL): Production API timeout -> Status: IN_PROGRESS
   Claimed [T-103] (HIGH): SQL data validation alert -> Status: IN_PROGRESS
   Claimed [T-104] (HIGH): Customer ticket escalation -> Status: IN_PROGRESS
   Claimed [T-101] (LOW): Routine batch log audit -> Status: IN_PROGRESS
   All tasks processed. Total completed: 4
   ```
