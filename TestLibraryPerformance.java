import java.util.HashMap;
import java.util.Map;

public class TestLibraryPerformance {
    public static void main(String[] args) {
        System.out.println("===========================================================");
        System.out.println("       LIBRARY PERFORMANCE AND MEMORY BENCHMARK TEST       ");
        System.out.println("===========================================================");

        Map<String, Book> testMap = new HashMap<>();
        Runtime runtime = Runtime.getRuntime();

        // TAKE LAST 5 TRIALS TO ACCOUNT FOR JVM WARMUP
        final int totalTrials = 20;
        final int measurementTrials = 5;

        // SIMULATE PUT METHOD
        System.out.println("\nsampleMap_put (Averaged over 5 trials)");
        System.out.println("size\ttime_elapsed (ms)\tmemory_used (MB)");

        for (int size = 10; size <= 250000; size = (int)(size * 1.2)) {       
            // initial size 10, increases exponentially by factor of 1.2 (avg of 5 trials)
            double totalTime = 0.0;
            double totalMemoryMb = 0.0;
            
            for (int t = 0; t < totalTrials; t++) {
                testMap.clear();  // clears testmap memory on each trial
                runtime.gc();  // garbage collection
                long baselineMemory = runtime.totalMemory() - runtime.freeMemory();
                
                // timer
                long startTime = System.nanoTime();
                for (int i = 0; i < size; i++) {
                    String mockIsbn = "ISBN-" + i;
                    testMap.put(mockIsbn, new Book("Title " + i, "Author " + i, mockIsbn, "2026"));
                }
                long endTime = System.nanoTime();
                
                long memoryAfterOperation = runtime.totalMemory() - runtime.freeMemory();
                long memoryChange = memoryAfterOperation - baselineMemory;
                if (memoryChange < 0) {
                    memoryChange = 0;
                }
                
                // discard first 15 trials
                if (t >= (totalTrials - measurementTrials)) {
                    totalTime += (double) (endTime - startTime) / 1_000_000.0;
                    totalMemoryMb += (double) memoryChange / (1024 * 1024);
                }
            }
            
            double averageTimeMs = totalTime / measurementTrials;
            double averageMemoryMb = totalMemoryMb / measurementTrials;
            System.out.printf("%d\t%.6f\t\t%.4f\n", size, averageTimeMs, averageMemoryMb);
        }

        // SIMULATE GET METHOD
        System.out.println("\nsampleMap_get (Averaged over 5 trials)");
        System.out.println("size\ttime_elapsed (ms)\tmemory_used (MB)");

        for (int size = 10; size <= 250000; size = (int)(size * 1.2)) {
            double totalTime = 0.0;
            double totalMemoryMb = 0.0;

            testMap.clear();  // clears testmap memory on each trial
            for (int i = 0; i < size; i++) {
                String mockIsbn = "ISBN-" + i;
                testMap.put(mockIsbn, new Book("Title " + i, "Author " + i, mockIsbn, "2026"));
            }

            for (int t = 0; t < totalTrials; t++) {
                runtime.gc();  // garbage collection
                long baselineMemory = runtime.totalMemory() - runtime.freeMemory();
                
                long startTime = System.nanoTime();
                for (int i = 0; i < size; i++) {
                    testMap.get("ISBN-" + i);
                }
                long endTime = System.nanoTime();
                
                long memoryAfterOperation = runtime.totalMemory() - runtime.freeMemory();
                long memoryChange = memoryAfterOperation - baselineMemory;
                if (memoryChange < 0) memoryChange = 0;
                
                if (t >= (totalTrials - measurementTrials)) {
                    totalTime += (double) (endTime - startTime) / 1_000_000.0;
                    totalMemoryMb += (double) memoryChange / (1024 * 1024);
                }
            }
            
            double averageTimeMs = totalTime / measurementTrials;
            double averageMemoryMb = totalMemoryMb / measurementTrials;
            System.out.printf("%d\t%.6f\t\t%.4f\n", size, averageTimeMs, averageMemoryMb);
        }
        
        System.out.println("\n===========================================================");
        System.out.println("  LIBRARY PERFORMANCE AND MEMORY BENCHMARK TEST COMPLETE!  ");
        System.out.println("===========================================================");
    }
}