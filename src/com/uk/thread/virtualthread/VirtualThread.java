package com.uk.thread.virtualthread;

import jdk.management.VirtualThreadSchedulerMXBean;

import java.lang.management.ManagementFactory;

public class VirtualThread {
    private static void handleRequests() {
        System.out.println("starting the thread: " + Thread.currentThread());
    }

    private static void handleIOBoundRequests() {
        System.out.println("starting IO bound task" + Thread.currentThread());
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println("terminating IO bound task" + Thread.currentThread());
    }

    /*
    * How we can monitor virtual threads, fork join pool state ?
    */

    private static void observeVirtualThreads() {
        VirtualThreadSchedulerMXBean mxBean = ManagementFactory.getPlatformMXBean(VirtualThreadSchedulerMXBean.class);
        System.out.println(mxBean); // [parallelism=12, size=0, mounted=0, queued=0]
//        parallelism - number of threads which can run in parallel
//        size - fork join pool size
//        mounted - an estimate of the number of virtual threads that are currently mounted by the scheduler, -1 if not known
//        queued - an estimate of the number of virtual threads that are queued to the scheduler to start or continue execution, -1 if not known
    }

    static void main() throws InterruptedException {
//        Thread platformThread = Thread.ofPlatform().unstarted(VirtualThread::handleRequests);

        VirtualThread.observeVirtualThreads();
        Thread virtualThread = Thread.ofVirtual().unstarted(VirtualThread::handleIOBoundRequests);
        virtualThread.start();

//        Waits for this thread to terminate or finish its execution
        virtualThread.join();
    }
}

/*
 * WHAT DO YOU MEAN BY VIRTUAL THREAD ?

 * A virtual thread is a lightweight, user-mode instance of java.lang.Thread that is created, managed and scheduled by JVM rather than the operating system.
 * Instead of holding an OS thread 1:1 for its entire lifetime, the JVM multiplexes a large number of virtual threads (M) onto a small pool of platform threads (N) called carrier threads, a model known as M:N scheduling.
 *
 * Whenever a virtual thread hits a blocking operation (like reading from a socket or waiting on a lock),
 * the JVM transparently unmounts it from its underlying OS thread and parks its state in heap memory, immediately reusing that OS thread to run another runnable virtual thread.
 *
 * Mount: The JVM assigns a runnable virtual thread to an available carrier thread and loads its execution state so the CPU executes its instructions.
 * Unmount (Park): When the virtual thread invokes a blocking JDK operation, the JVM suspends it, frees the carrier thread for other work and later reschedules (unparks) it once the blocking condition completes.
 *
 * So here there is no context switching, instead we have mounting, unmounting and parking which is why Virtual threads perform excellent in case of I/O bound operation.
 * Virtual threads are demon threads
 */

/*
 * INTERNAL WORKING OF VIRTUAL THREAD

Java App:        [VT 1]          [VT 2]          [VT 3]  ...  [VT 1,000,000]
                   │               │               │
                   │ (Mounted)     │ (Parked)      │ (Mounted)
                   ▼               ▼               ▼
JVM Heap:    [Continuation]   [StackChunk]    [Continuation]
                   │           (Frozen)            │
                   ▼                               ▼
Scheduler:   ┌────────── Dedicated FIFO ForkJoinPool ──────────┐
             │  [Carrier 1]    [Carrier 2]  ...  [Carrier N]   │
             └──────┬───────────────┬──────────────────┬───────┘
                    │ (1:1)         │ (1:1)            │ (1:1)
OS Kernel:   [OS Thread 1]   [OS Thread 2]  ...  [OS Thread N]  <── [Poller: epoll /
                    └───────────────┴──────────────────┘             kqueue / WEPoll]
                                    │
Hardware:                  [CPU Cores (e.g., N)]

 * When a normal platform thread blocks on a socket read, the OS kernel freezes the entire kernel thread and its fixed native stack.
 * When a virtual thread hits the same socket read, the JVM intercepts the call before it blocks the OS thread, "snapshots" the virtual thread's stack frames into regular Java objects on the heap and puts the carrier thread straight back to work on another virtual thread.
 * When the network packet arrives, the JVM restores those frames onto any available carrier thread and resumes at the exact bytecode instruction where it paused.
 */