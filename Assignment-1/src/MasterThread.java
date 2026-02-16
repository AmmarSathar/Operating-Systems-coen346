import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;


public class MasterThread extends Thread {

    private final String vulnerabilityPattern;
    private int worker_number = 2;// starts at 2
    private int Count =2;
    private double Avg =0.0;
    private double approximate_avg =0.0;

    //datat loaded from file one log line per array element
    private String[] logLines;

    private final int maxIterations;

    public MasterThread(String datasetPath, String vulnerabilityPattern, int maxIterations) {
        this.vulnerabilityPattern = vulnerabilityPattern;
        this.maxIterations = maxIterations;
        
        try{ 
            this.logLines = loadFileintoArray(datasetPath);
            System.out.println("Master loaded " + logLines.length + " log lines.");
        } catch (IOException e) {
            System.out.println("Error loading dataset file: " + e.getMessage());
            System.out.println("Reason: " + e.getMessage());
            this.logLines = new String[0]; // fallback to empty array
        }
   
    }

    private String[] loadFileintoArray(String datasetPath) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(datasetPath));
        return lines.toArray(new String[0]);
    }

    @Override
    public void run() {
        if (logLines.length == 0) {
            System.out.println("No log lines available. Master thread exiting.");
            return;
        }
        
        int nextLineIndex = 0; // to track where program continues across iterations
        
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            System.out.println("\nIteration " + iteration + " starting with worker_number=" + worker_number);

            WorkerThread[] workers = new WorkerThread[worker_number];
            

            // Create and start worker_number threads, one log line per worker.
            for (int i = 0; i < worker_number; i++) {
                String assignedLine = logLines[nextLineIndex];
                workers[i] = new WorkerThread(
                    new String[]{assignedLine}, // one element (one line) per worker
                    vulnerabilityPattern,
                    this
                );

                 workers[i].start();
                 // Wrap around when reaching end of dataset.
                nextLineIndex = (nextLineIndex + 1) % logLines.length;
            }

            // Barrier: master waits until all workers in this iteration finish.
            for (WorkerThread w : workers) {
                try {
                    w.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("[Master] Interrupted while waiting for workers.");
                    return;
                }
            }
            
            int currentCount = getCountSnapshot();
            approximate_avg = (double) currentCount / logLines.length;
            boolean shouldGrow =
                    (Avg == 0.0 && approximate_avg > 0.0) ||
                    (Avg > 0.0 && ((approximate_avg - Avg) / Avg) > 0.2);

            System.out.println("[Master] Count=" + currentCount + " | Avg=" + Avg + " | approximate_avg=" + approximate_avg);
            if (shouldGrow) {
                System.out.println("Growth condition met. Sleeping 2000ms before increasing workers.");
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Master interrupted during growth wait.");
                    return;
                }
                Avg = approximate_avg;
                worker_number += 2;
                System.out.println("worker_number increased to " + worker_number);
            } else {
                System.out.println("worker_number unchanged: " + worker_number);
            }
        }

        System.out.println("Master completed all iterations.");
    }

    // Critical section: many workers may call this concurrently.
    // synchronized => mutual exclusion on the MasterThread object.
    public synchronized void incrementCount() {
        Count++;
    }

    // Optional safe read helper for consistency in Master prints/calculations.
    public synchronized int getCountSnapshot() {
        return Count;
    }

}
