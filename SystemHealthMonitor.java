import com.sun.management.OperatingSystemMXBean;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.text.SimpleDateFormat;
import java.io.File;
import java.util.Date;

public class SystemHealthMonitor {

    // how often to check (in milliseconds)
    private static final int INTERVAL = 30000;
    private static final String LOG_FILE = "health_log.txt";

    // thresholds for warnings
    private static final double CPU_WARN    = 80.0;
    private static final double MEMORY_WARN = 85.0;
    private static final double DISK_WARN   = 90.0;

    public static void main(String[] args) {
        System.out.println("Starting System Health Monitor...");
        System.out.println("Checks every 30 seconds. Logs saved to: " + LOG_FILE);
        System.out.println("Press Ctrl+C to exit.\n");

        // grab the OS bean — cast to com.sun so we can get CPU + physical memory
        OperatingSystemMXBean os =
            (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        while (true) {
            try {
                runCheck(os);
                Thread.sleep(INTERVAL);
            } catch (InterruptedException e) {
                System.out.println("Shutting down monitor.");
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private static void runCheck(OperatingSystemMXBean os) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // --- CPU ---
        // getCpuLoad returns 0.0 to 1.0; returns -1 if not yet available (e.g. first call)
        double cpuRaw = os.getCpuLoad();
        String cpuLine;
        if (cpuRaw < 0) {
            cpuLine = String.format("CPU Usage:    unavailable (first reading)");
        } else {
            double cpu = cpuRaw * 100;
            cpuLine = String.format("CPU Usage:    %.1f%%   [%s]", cpu, cpu > CPU_WARN ? "WARNING" : "OK");
        }

        // --- Memory ---
        // using physical memory so it reflects the actual machine, not just the JVM heap
        long totalMem = os.getTotalMemorySize();
        long freeMem  = os.getFreeMemorySize();
        long usedMem  = totalMem - freeMem;
        double memPct = (double) usedMem / totalMem * 100;
        double usedGB  = usedMem  / (1024.0 * 1024.0 * 1024.0);
        double totalGB = totalMem / (1024.0 * 1024.0 * 1024.0);
        String memLine = String.format(
            "Memory:       %.2f GB / %.2f GB  (%.1f%%)  [%s]",
            usedGB, totalGB, memPct, memPct > MEMORY_WARN ? "WARNING" : "OK"
        );

        // --- Disk ---
        // pick root depending on OS — Windows uses C:\, everything else uses /
        String rootPath = System.getProperty("os.name").toLowerCase().contains("win") ? "C:\\" : "/";
        File root = new File(rootPath);
        long totalDisk = root.getTotalSpace();
        long freeDisk  = root.getUsableSpace();
        long usedDisk  = totalDisk - freeDisk;
        double diskPct   = (double) usedDisk / totalDisk * 100;
        double usedDiskGB  = usedDisk  / (1024.0 * 1024.0 * 1024.0);
        double totalDiskGB = totalDisk / (1024.0 * 1024.0 * 1024.0);
        String diskLine = String.format(
            "Disk (%s):    %.2f GB / %.2f GB  (%.1f%%)  [%s]",
            rootPath, usedDiskGB, totalDiskGB, diskPct, diskPct > DISK_WARN ? "WARNING" : "OK"
        );

        // --- Build report ---
        String divider = "=".repeat(50);
        String report = divider + "\n"
            + "Health Report  |  " + timestamp + "\n"
            + divider + "\n"
            + cpuLine  + "\n"
            + memLine  + "\n"
            + diskLine + "\n"
            + divider  + "\n";

        System.out.println(report);
        appendToLog(report);
    }

    private static void appendToLog(String entry) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            writer.println(entry);
        } catch (IOException e) {
            System.err.println("Couldn't write to log: " + e.getMessage());
        }
    }
}
