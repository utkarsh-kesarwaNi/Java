/*
 * Why Virtual Threads were engineered ?
 *
 * Traditionally, concurrency uses the thread-per-request style:
   1. A network request arrives.
   2. The server assigns one java.lang.Thread to handle it from start to finish.
   3. That thread executes your business logic sequentially, calling a database, invoking another microservice over HTTP, reading a cache and returning a response.

 * Historically, every java.lang.Thread has been a thin wrapper around an Operating System (OS) kernel thread,
 * now explicitly called a Platform Thread to distinguish it from a Virtual Thread.
 *
 * 1:1 Threading Model (Platform Threads)

  Java Layer:   [Thread 1]     [Thread 2]     [Thread 3]
                    │              │              │
  OS Kernel:   [OS Thread 1]  [OS Thread 2]  [OS Thread 3]
                    └──────────────┴──────────────┘
                                   │
  Hardware:               [CPU Cores (e.g., 16)]
 *
 * Why can't we simply spawn 100,000 platform threads?
 * 1. Memory required by a Thread is an expensive reservation
 * 2. We can't have millions of Threads by provisioning more hardware memory (Vertical scaling)
 *
 * Virtual threads shine well for I/O bound operations.
 * For CPU bound operation, platform threads work fine.
 *
 * Little's Law - L = λ times W,
 * where L is Average number of concurrent requests or number of threads required
 * λ is Arrival rate / throughput (requests per second)
 * W is Average time a request spends in the system (latency, in seconds)
 */