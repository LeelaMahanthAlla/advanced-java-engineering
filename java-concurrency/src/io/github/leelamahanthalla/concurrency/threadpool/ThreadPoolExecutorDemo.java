package io.github.leelamahanthalla.concurrency.threadpool;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadPoolExecutorDemo {

    public static void main(String[] args) {
        runExperiment(
                "AbortPolicy",
                new ThreadPoolExecutor.AbortPolicy()
        );

        runExperiment(
                "CallerRunsPolicy",
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    private static void runExperiment(String policyName, RejectedExecutionHandler rejectedExecutionHandler) {
        AtomicInteger counter = new AtomicInteger(1);
        AtomicInteger completedTasks = new AtomicInteger();
        AtomicInteger callerCompletedTasks = new AtomicInteger();
        AtomicInteger rejectedTasks = new AtomicInteger();
        Thread callerThread = Thread.currentThread();
        long startTime = System.nanoTime();
        System.out.println("\n===== " + policyName + " =====");
        ThreadFactory threadFactory = r -> {
            Thread thread = new Thread(r, policyName + "-worker-" + counter.getAndIncrement());
            thread.setDaemon(false);
            thread.setPriority(Thread.NORM_PRIORITY);
            return thread;
        };
        ThreadPoolExecutor ex = new ThreadPoolExecutor(
                3,
                6,
                30,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(5),
                threadFactory,
                rejectedExecutionHandler);
        try {
            for (int i = 0; i < 20; i++) {
                final int taskId = i;
                try {
                    ex.execute(() -> {
                        try {
                            System.out.printf("Pool: %d | Active: %d | Queued: %d | Completed: %d%n", ex.getPoolSize(), ex.getActiveCount(), ex.getQueue().size(), ex.getCompletedTaskCount());
                            System.out.println("Running Task " + taskId + " on " + Thread.currentThread().getName());
                            TimeUnit.SECONDS.sleep(2);
                            completedTasks.incrementAndGet();
                            if (Thread.currentThread() == callerThread) {
                                callerCompletedTasks.incrementAndGet();
                                System.out.println("Caller completed task: " + taskId);
                            }
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }

                    });
                } catch (RejectedExecutionException e) {
                    System.out.println("Task rejected: " + taskId);
                    rejectedTasks.incrementAndGet();
                }
            }
        } finally {
            ex.shutdown();
            try {
                if (!ex.awaitTermination(10, TimeUnit.SECONDS)) {
                    ex.shutdownNow();
                }
            } catch (InterruptedException e) {
                ex.shutdownNow();
                Thread.currentThread().interrupt();
            }
            long duration = TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - startTime
            );

            System.out.println(policyName + " Duration: " + duration + " ms");
            System.out.println(policyName + " Executor terminated: " + ex.isTerminated());
            System.out.println(policyName + " Worker completed: " + ex.getCompletedTaskCount());
            System.out.println(policyName + " Caller completed: " + callerCompletedTasks.get());
            System.out.println(policyName + " Overall completed: " + completedTasks.get());
            System.out.println(policyName + " Largest pool size: " + ex.getLargestPoolSize());
            System.out.println(policyName + " Rejected Tasks: " + rejectedTasks.get());
        }
    }
}