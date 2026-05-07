# System Health Monitor

A lightweight Java utility that continuously monitors your system's CPU, memory, and disk usage and logs the results to a file.

## What it does

Every 30 seconds it prints a health report to the console and appends it to `health_log.txt`. Each report includes:

- **CPU usage** — system-wide percentage (warns above 80%)
- **Memory** — used vs total physical RAM in GB (warns above 85%)
- **Disk** — used vs total space in GB (warns above 90%)

## How to run

Compile:
```bash
javac SystemHealthMonitor.java
```

Run:
```bash
java SystemHealthMonitor
```

Press `Ctrl+C` to stop.

## Sample output

```
==================================================
Health Report  |  2025-05-07 14:32:10
==================================================
CPU Usage:    23.4%   [OK]
Memory:       5.12 GB / 15.87 GB  (32.3%)  [OK]
Disk (C:\):   118.50 GB / 476.84 GB  (24.9%)  [OK]
==================================================
```

If a value crosses the threshold it shows `[WARNING]` instead of `[OK]`.

## Log file

Every report is appended to `health_log.txt` in the same directory. The file grows over time so you can review historical readings.

## Technologies

- Java (no external dependencies)
- `com.sun.management.OperatingSystemMXBean` — CPU and physical memory
- `java.io.File` — disk space
- `java.lang.management.ManagementFactory` — MXBean access
- `java.io.FileWriter` / `PrintWriter` — log file writing

## Requirements

Java 8 or higher. Works on Windows, macOS, and Linux.
