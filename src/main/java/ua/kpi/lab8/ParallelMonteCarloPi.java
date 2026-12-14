package ua.kpi.lab8;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelMonteCarloPi {
    private static final long ITERATIONS = 1_000_000_000L;

    private static long countPointsInside(long iterations) {
        SplittableRandom random = new SplittableRandom();
        long inside = 0;
        for (long i = 0; i < iterations; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();
            if (x * x + y * y <= 1.0) {
                inside++;
            }
        }
        return inside;
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        if (args.length != 1) {
            System.out.println("Usage: java ua.kpi.lab8.ParallelMonteCarloPi <number-of-threads>");
            return;
        }

        int threads;
        try {
            threads = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("The number of threads must be an integer.");
            return;
        }

        if (threads <= 0) {
            System.out.println("The number of threads must be positive.");
            return;
        }

        long startTime = System.nanoTime();
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<Long>> results = new ArrayList<>();

        long iterationsPerThread = ITERATIONS / threads;
        long remainder = ITERATIONS % threads;

        for (int i = 0; i < threads; i++) {
            long threadIterations = iterationsPerThread + (i < remainder ? 1 : 0);
            Callable<Long> task = () -> countPointsInside(threadIterations);
            results.add(executor.submit(task));
        }

        long pointsInside = 0;
        for (Future<Long> result : results) {
            pointsInside += result.get();
        }
        executor.shutdown();

        double pi = 4.0 * pointsInside / ITERATIONS;
        double elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0;

        System.out.printf(Locale.US, "PI is %.5f%n", pi);
        System.out.printf(Locale.US, "THREADS %d%n", threads);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
        System.out.printf(Locale.US, "TIME %.2fms%n", elapsedMs);
    }
}
