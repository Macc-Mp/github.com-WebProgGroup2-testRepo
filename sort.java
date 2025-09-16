import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class sort {
    public static void main(String[] args) {
        String csvFile = "CoursesPerProgramPerYear.csv";
        String line;
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            while ((line = br.readLine()) != null) {
                // Print each line (row) from the CSV
                System.out.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
