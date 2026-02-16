public class WorkerThread extends Thread {

    private final String[] logLines;
    private final String vulnerabilityPattern;
    private final MasterThread master;

    public WorkerThread(String[] logLines, String vulnerabilityPattern, MasterThread master) {
        this.logLines = logLines;
        this.vulnerabilityPattern = vulnerabilityPattern;
        this.master = master;
    }

    @Override
    public void run() {
        if (logLines == null || logLines.length == 0) {
        return;
    }

    String fullLine = logLines[0]; // one line assigned by Master
    String logText = extractLogText(fullLine);

    // Recursively scan windows of size vulnerabilityPattern.length().
    boolean found = scanRecursively(logText, 0);

    if (found) {
        // Step 8 will protect this critical section with synchronization.
        master.incrementCount();
    }
    }

    /**
        * Returns the substring after "Log:"; if missing, returns empty string.
        */
    private String extractLogText(String line) {
        int marker = line.indexOf("Log:");
        if (marker < 0) return "";
        return line.substring(marker + 4).trim();
    }

    private boolean scanRecursively(String text, int startIndex) {
        int windowSize = vulnerabilityPattern.length();

        // Base case: no full window left to compare.
        if (text == null || startIndex + windowSize > text.length()) {
            return false;
        }

        String window = text.substring(startIndex, startIndex + windowSize);
        LevenshteinDistance ld = new LevenshteinDistance();
        ld.Calculate(vulnerabilityPattern, window);

        // Early stop when acceptable similarity is found.
        if (ld.isAcceptable_change()) {
            return true;
        }

        return scanRecursively(text, startIndex + 1);
    }
}
