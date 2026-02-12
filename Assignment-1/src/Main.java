public class Main {
    public static void main(String[] args) {
        public static void main(String[] args) {
        // Input file path )
        String datasetPath = "DataSet/vm_1.txt";

        // Required vulnerability pattern 
        String vulnerabilityPattern = "V04K4B63CL5BK0B";

        // How many master iterations to run for demo/testing
        int iterations = 6;

        // Create and start the master thread
        MasterThread master = new MasterThread(datasetPath, vulnerabilityPattern, iterations);
        master.start();

        // Wait for the master thread to finish before exiting main
        try {
            master.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted while waiting for master thread to finish.");
    }

    System.out.println("Program finished.");
    }
}