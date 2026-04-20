package com.bluevault.report;

import com.bluevault.balance.ViewBalance;
import com.bluevault.transaction.ViewTransaction;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SaveReport {

    private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final DateTimeFormatter REPORT_STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ViewBalance viewBalance;
    private final ViewTransaction viewTransaction;

    public SaveReport() {
        this.viewBalance = new ViewBalance();
        this.viewTransaction = new ViewTransaction();
    }

    public Path save(String accountName, double balance, String[] history, int count, boolean hasAccount)
        throws IOException {
        if (!hasAccount) {
            throw new IllegalStateException("Create an account before saving a report.");
        }

        LocalDateTime now = LocalDateTime.now();
        Path outputPath = Path.of("bluevault-report-" + FILE_STAMP.format(now) + ".txt");

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(outputPath))) {
            writer.println("BLUEVAULT REPORT");
            writer.println("Generated On: " + REPORT_STAMP.format(now));
            writer.println();
            writer.println(viewBalance.render(accountName, balance, true));
            writer.println();
            writer.println(viewTransaction.render(history, count, true));
        }

        return outputPath.toAbsolutePath();
    }
}
