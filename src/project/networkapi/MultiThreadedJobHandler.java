package project.networkapi;

import project.conceptualapi.ComputationAPI;
import project.processapi.DataStorageAPI;
import project.processapi.IntegerData;
import project.processapi.IntegerDataset;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class MultiThreadedJobHandler extends AbstractJobHandler implements ComputeEngineAPI {
    // Upper bound on worker threads
    public static final int MAX_THREADS = 4;

    private final ExecutorService threadPool;

    public MultiThreadedJobHandler(DataStorageAPI storage, ComputationAPI computation) {
        this(storage, computation, MAX_THREADS);
    }

    public MultiThreadedJobHandler(DataStorageAPI storage, ComputationAPI computation, int numThreads) {
        super(storage, computation);
        if (numThreads < 1 || numThreads > MAX_THREADS) {
            throw new IllegalArgumentException("numThreads must be between 1 and " + MAX_THREADS);
        }

        this.threadPool = Executors.newFixedThreadPool(numThreads, runnable -> {
            Thread thread = new Thread(runnable);
            thread.setDaemon(true);
            return thread;
        });
    }

    @Override
    protected IntegerData computeAll(IntegerData input) {
        // Submit one task per number, keeping the futures in INPUT order
        List<Future<IntegerData>> futures = new ArrayList<>();
        for (Integer n : input.getIntegers()) {
            IntegerData single = new IntegerDataset(List.of(n));
            futures.add(threadPool.submit(() -> getComputation().compute(single)));
        }

        // Collect the results in that same order so output matches single-threaded
        List<Integer> results = new ArrayList<>();
        try {
            for (Future<IntegerData> future : futures) {
                results.addAll(future.get().getIntegers());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Computation was interrupted", e);
        } catch (ExecutionException e) {
            futures.forEach(future -> future.cancel(true));
            if (e.getCause() instanceof RuntimeException) {
                // IllegalArgumentException -> FAILURE response
                throw (RuntimeException) e.getCause();
            }
            throw new IllegalStateException("Computation failed", e.getCause());
        }
        return new IntegerDataset(results);
    }

    public void shutdown() {
        threadPool.shutdown();
    }
}