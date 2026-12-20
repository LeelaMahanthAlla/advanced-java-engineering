## Java Concurrency

### 1. ThreadPoolExecutor

A practical demonstration of Java's `ThreadPoolExecutor`, focusing on thread pool management, task scheduling, rejection policies, backpressure, and graceful shutdown.

#### Executor Configuration

| Parameter | Value |
|---|---|
| Core pool size | 3 |
| Maximum pool size | 6 |
| Queue implementation | ArrayBlockingQueue |
| Queue capacity | 5 |
| Keep-alive time | 30 seconds |
| Total tasks | 20 |
| Task duration | 2 seconds |

#### Concepts Covered

- Core and maximum thread pool sizes
- Bounded blocking queues
- Custom ThreadFactory with meaningful thread names
- Thread-safe counters using AtomicInteger
- AbortPolicy and CallerRunsPolicy
- Backpressure and executor saturation
- Thread interruption handling
- Graceful executor shutdown
- Runtime monitoring and execution time measurement
- Strategy pattern and polymorphism

#### Task Scheduling Behaviour

1. Tasks are assigned to worker threads until the core pool size is reached.
2. Additional tasks are placed in the blocking queue.
3. Once the queue is full, additional worker threads are created up to the maximum pool size.
4. When both the thread pool and queue are saturated, the configured rejection policy is invoked.

#### Rejection Policy Comparison

| Feature | AbortPolicy | CallerRunsPolicy |
|---|---|---|
| Saturation behaviour | Throws RejectedExecutionException | Executes the task in the submitting thread |
| Backpressure | Not automatic | Slows down the submitting thread |
| Task rejection | Explicit rejection | Avoided during normal saturation |
| Caller thread execution | No | Yes |
| Suitable use case | Fail-fast systems | Workloads requiring producer throttling |

#### Experiment Results

| Metric | AbortPolicy | CallerRunsPolicy |
|---|-------------|------------------|
| Submitted tasks | 20          | 20               |
| Worker completed | 11          | 17               |
| Caller completed | 0           | 3                |
| Overall completed | 11          | 20               |
| Rejected tasks | 9           | 0                |
| Largest pool size | 6           | 6                |
| Execution duration | 4043 ms         | 8010 ms          |

#### Key Learnings

- ThreadPoolExecutor prioritizes queueing over creating additional threads after reaching the core pool size.
- Bounded queues help control resource consumption.
- CallerRunsPolicy provides natural backpressure by executing tasks on the submitting thread.
- The executor's getCompletedTaskCount() does not include tasks executed by the caller thread.
- AtomicInteger enables thread-safe counter increments.
- Executor completion counts and successful task completion counts are not necessarily identical.
- Proper shutdown and interruption handling are essential for reliable concurrent applications.
- Rejection policies can be injected through the RejectedExecutionHandler interface, eliminating duplicate implementation.

#### Source Code

[ThreadPoolExecutorDemo.java](https://github.com/LeelaMahanthAlla/advanced-java-engineering/blob/main/java-concurrency/src/io/github/leelamahanthalla/concurrency/threadpool/ThreadPoolExecutorDemo.java)

---
