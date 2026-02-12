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
        // Step 6 will implement:
        // spawn workers, join them, compute averages, adjust worker_number.
    }

    // Step 8: we will make this synchronized to protect shared Count.
    public void incrementCount() {
        Count++;
    }
}