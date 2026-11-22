
/*
 * WHAT IS A THREAD ?
 * A Thread is the smallest unit of a process that can run independently within a program.
 * We can create Threads in 2 ways : Implementing the Runnable interface and Extending the Thread class
 */

/*
 * Lifecycle states of a Thread
 * NEW : Thread instance has been constructed but start() has not yet been executed
 * RUNNABLE : The thread is actively running or ready for resource allocation by the operating system scheduler
 * BLOCKED : The thread is waiting to acquire a monitor lock to enter a synchronized block or method
 * WAITING : The thread is suspended indefinitely until another thread signals a notification via notify() or notifyAll()
 * TIMED_WAITING : The thread is suspended for a specific period (e.g., via Thread.sleep(milliseconds))
 * TERMINATED : The execution flow within the run() block has completed or aborted via an exception
 */