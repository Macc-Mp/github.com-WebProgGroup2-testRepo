import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import java.io.FileWriter;
public class DisplayCSV {
    public static void main(String[] args) {
        String csvFile = "CoursesPerProgramPerYear.csv";
        String line;
        List<String[]> rows = new ArrayList<>();
        int maxCols = 0;

        // Read all rows and determine max column count
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; // skip empty lines
                String[] values = line.split(",", -1); // keep trailing empty columns
                rows.add(values);
                if (values.length > maxCols) {
                    maxCols = values.length;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        // Calculate column widths
        int[] colWidths = new int[maxCols];
        for (String[] row : rows) {
            for (int i = 0; i < maxCols; i++) {
                String value = (i < row.length) ? row[i] : "";
                if (value.length() > colWidths[i]) {
                    colWidths[i] = value.length();
                }
            }
        }

        // Print table
        for (String[] row : rows) {
            for (int i = 0; i < maxCols; i++) {
                String value = (i < row.length) ? row[i] : "";
                System.out.print(padRight(value, colWidths[i] + 2));
            }
            System.out.println();
        }

        // Write to new CSV file
        String outputFile = "result//ScheduleSorted.csv";
        try (FileWriter writer = new FileWriter(outputFile)) {
            for (String[] row : rows) {
                for (int i = 0; i < maxCols; i++) {
                    String value = (i < row.length) ? row[i] : "";
                    writer.append(value);
                    if (i < maxCols - 1) writer.append(",");
                }
                writer.append("\n");
            }
            System.out.println("\nData has been written to " + outputFile);
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }

    private static String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }
}
