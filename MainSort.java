import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class MainSort {
    /**
     * Reads all subject loads from the CSV file.
     * @param csvFile Path to the CSV file
     * @return List of SubjectLoad objects
     */


    /**
     * Reads all subject loads from the CSV file.
     * @param csvFile Path to the CSV file
     * @return List of SubjectLoad objects
     */
    public static List<SubjectLoad> readAllSubjectLoads(String csvFile) {
        List<SubjectLoad> subjects = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            int rowNum = 0;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] values = line.split(",", -1);
                // Skip header rows
                if (rowNum == 0 || (rowNum == 1 && values[0].equalsIgnoreCase("Code"))) {
                    rowNum++;
                    continue;
                }
                String subjectName = (values.length > 1) ? values[1] : "";
                double requiredHours = 0;
                try {
                    requiredHours = (values.length > 2 && !values[2].isEmpty()) ? Double.parseDouble(values[2]) * 0.67 : 0;
                } catch (NumberFormatException e) {}
                int term = 0;
                try {
                    term = (values.length > 5 && !values[5].isEmpty()) ? Integer.parseInt(values[5]) : 0;
                } catch (NumberFormatException e) {}
                int year = 0;
                try {
                    year = (values.length > 6 && !values[6].isEmpty()) ? Integer.parseInt(values[6]) : 0;
                } catch (NumberFormatException e) {}
                String program = (values.length > 7) ? values[7] : "";
                if (subjectName.isEmpty() || year == 0 || term == 0 || program.isEmpty()) continue;
                subjects.add(new SubjectLoad(subjectName, requiredHours, term, year, program));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
       
        return subjects;
    }

    /**
     * Calculates total required hours for a given year and term from the subject list.
     */
    public static int calculateTotalHoursForYearTerm(List<SubjectLoad> subjects, int year, int term) {
        int total = 0;
        for (SubjectLoad subj : subjects) {
            if (subj.term == term) {
                total += subj.requiredHours;
            }
        }
        return total;
    }


    /**
     * Reads the CoursesPerProgramPerYear.csv file and groups subjects by year and term.
     * @param csvFile Path to the CSV file
     * @return Map<Year, Map<Term, List<SubjectLoad>>>
     */
    public static Map<Integer, Map<Integer, List<SubjectLoad>>> readSubjectsByYearAndTerm(String csvFile) {
        Map<Integer, Map<Integer, List<SubjectLoad>>> result = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            int rowNum = 0;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] values = line.split(",", -1);
                // Skip header rows
                if (rowNum == 0 || (rowNum == 1 && values[0].equalsIgnoreCase("Code"))) {
                    rowNum++;
                    continue;
                }
                // Get subject name, required hours, term, year
                String subjectName = (values.length > 1) ? values[1] : "";
                double requiredHours = 0;
                try {
                    requiredHours = (values.length > 2 && !values[2].isEmpty()) ? Double.parseDouble(values[2]) * 0.67 : 0;
                } catch (NumberFormatException e) {}
                int term = 0;
                try {
                    term = (values.length > 5 && !values[5].isEmpty()) ? Integer.parseInt(values[5]) : 0;
                } catch (NumberFormatException e) {}
                int year = 0;
                try {
                    year = (values.length > 6 && !values[6].isEmpty()) ? Integer.parseInt(values[6]) : 0;
                } catch (NumberFormatException e) {}
                if (subjectName.isEmpty() || year == 0 || term == 0) continue;
            String program = (values.length > 7) ? values[7] : "";
            SubjectLoad subj = new SubjectLoad(subjectName, requiredHours, term, year, program);
            result.computeIfAbsent(year, k -> new HashMap<>())
                .computeIfAbsent(term, k -> new ArrayList<>())
                .add(subj);
                rowNum++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    // Represents a day's schedule
    static class DaySchedule {
        String day;
    ArrayList<String> availableBlocks;
    // Map block string to the group/section that booked it
    Map<String, String> bookedBy = new HashMap<>();

        DaySchedule(String day, String[] blocks) {
            this.day = day;
            this.availableBlocks = new ArrayList<>();
            for (String block : blocks) {
                availableBlocks.add(block);
            }
        }

        // Book a block (e.g., "7-8:20", "8:20-10", etc.)
        // Book a block and record who booked it
        String bookBlock(String groupSection) {
            if (!availableBlocks.isEmpty()) {
                String block = availableBlocks.remove(0);
                bookedBy.put(block, groupSection);
                return block;
            }
            return null;
        }

        void showAvailableBlocks() {
            System.out.print(day + " available blocks: ");
            for (String block : availableBlocks) {
                System.out.print(block + " ");
            }
            System.out.println();
        }
    }

    // Represents a section booking request
    static class BookingRequest implements Comparable<BookingRequest> {
        String group;
        int numStudents;
        double remainingHours;

        BookingRequest(String group, int numStudents, double initialHours) {
            this.group = group;
            this.numStudents = numStudents;
            this.remainingHours = initialHours;
        }

        @Override
        public int compareTo(BookingRequest other) {
            return Double.compare(this.remainingHours, other.remainingHours);
        }
    }


// ... (rest of the code remains the same)

    // Process booking requests for sections
    static void processRequests(PriorityQueue<BookingRequest> queue, List<DaySchedule> weekSchedule) {
        while (!queue.isEmpty()) {
            BookingRequest request = queue.poll();
            String groupSection = request.group;
            while (request.remainingHours > 0) {
                boolean booked = false;
                for (DaySchedule ds : weekSchedule) {
                    String block = ds.bookBlock(groupSection);
                    if (block != null) {
                        double duration = parseBlockDuration(block);
                        if (request.remainingHours - duration < -0.01) {
                            // Not enough hours left for this block, skip
                            continue;
                        }
                        request.remainingHours -= duration;
                        System.out.printf("%s booked block on %s at %s (%.2f hours left)\n", request.group, ds.day, block, Math.max(0, request.remainingHours));
                        booked = true;
                        break;
                    }
                }
                if (!booked) {
                    System.out.println("Not enough blocks available for " + request.group + ", remaining hours: " + request.remainingHours);
                    break;
                }
                if (request.remainingHours <= 0.01) {
                    System.out.println(request.group + " is fully scheduled for the term!");
                    break;
                }
            }
        }
    }
    // Parse a block string like "7:00-8:20" to its duration in hours (e.g., 1.33)
    static double parseBlockDuration(String block) {
        String[] parts = block.split("-");
        if (parts.length != 2) return 0;
        double start = parseTimeToHours(parts[0]);
        double end = parseTimeToHours(parts[1]);
        return Math.max(0, end - start);
    }

    // Parse a time string like "7:00" or "8:20" to hours as double
    static double parseTimeToHours(String time) {
        String[] parts = time.split(":");
        int hour = Integer.parseInt(parts[0].trim());
        int min = (parts.length > 1) ? Integer.parseInt(parts[1].trim()) : 0;
        return hour + min / 60.0;
    }


    public static void main(String[] args) {
        // Read all subject loads from CSV
        List<SubjectLoad> allSubjects = readAllSubjectLoads("CoursesPerProgramPerYear.csv");

        int totalStudents = 1200;
        String[] courses = {"BSCS", "BSIT", "BSIS"};
        int numYearLevels = 4;
    String[] defaultBlocks = {"7:00-8:20", "8:20-10:00", "10:00-11:40", "11:40-13:00", "13:00-14:20", "14:20-16:00", "16:00-18:20", "18:20-20:00"};
        int maxStudentsPerSection = 40; // New variable to define section size

        // Create weekly schedule
        List<DaySchedule> weekSchedule = new ArrayList<>();
    weekSchedule.add(new DaySchedule("Mon", defaultBlocks));
    weekSchedule.add(new DaySchedule("Tue", defaultBlocks));
    weekSchedule.add(new DaySchedule("Wed", defaultBlocks));
    weekSchedule.add(new DaySchedule("Thu", defaultBlocks));
    weekSchedule.add(new DaySchedule("Fri", defaultBlocks));

        // Group students by year, course, and now by section
        Map<String, Map<String, List<Student_Count.Student>>> studentGroupsWithSections = Student_Count.groupStudentsByCourseAndYear(totalStudents, courses, numYearLevels, maxStudentsPerSection);

        // Define required hours per course
        // Instead of hardcoding, calculate per year/term from CSV
        Map<String, Integer> yearTermHours = new HashMap<>();
        for (int year = 1; year <= numYearLevels; year++) {
            for (int term = 1; term <= 2; term++) {
                int totalHours = calculateTotalHoursForYearTerm(allSubjects, year, term);
                yearTermHours.put(year + "-" + term, totalHours);
            }
        }

        // Print accurate student counts per year and section after grouping/redistribution
        System.out.println("Student Groups and Sections (Final):");
        List<String> sortedGroupNames = new ArrayList<>(studentGroupsWithSections.keySet());
        // Improved sorting for group names: sorts by year (numeric), then by course (alphabetically)
        Collections.sort(sortedGroupNames, (name1, name2) -> {
            int year1 = extractYear(name1);
            int year2 = extractYear(name2);
            String course1 = extractCourse(name1);
            String course2 = extractCourse(name2);
            int yearComparison = Integer.compare(year1, year2);
            if (yearComparison != 0) {
                return yearComparison;
            }
            return course1.compareTo(course2);
        });
        for (String groupName : sortedGroupNames) {
            System.out.print(groupName + ": ");
            Map<String, List<Student_Count.Student>> sections = studentGroupsWithSections.get(groupName);
            for (Map.Entry<String, List<Student_Count.Student>> sectionEntry : sections.entrySet()) {
                String sectionName = sectionEntry.getKey();
                int numStudents = sectionEntry.getValue().size();
                // Get year and term from groupName or elsewhere as needed
                int year = Integer.parseInt(groupName.split(" ")[0].replaceAll("\\D+", ""));
                // For demo, assume term 1 (or parse if available)
                int term = 1;
                int initialHours = yearTermHours.getOrDefault(year + "-" + term, 0);
                System.out.print("(" + sectionName + " - " + numStudents + " students, needs " + initialHours + "h) ");
            }
            System.out.println();
        }

        // Now populate the booking queue
        PriorityQueue<BookingRequest> bookingQueue = new PriorityQueue<>();
        for (String groupName : sortedGroupNames) {
            Map<String, List<Student_Count.Student>> sections = studentGroupsWithSections.get(groupName);
            for (Map.Entry<String, List<Student_Count.Student>> sectionEntry : sections.entrySet()) {
                String sectionName = sectionEntry.getKey();
                int numStudents = sectionEntry.getValue().size();
                int year = Integer.parseInt(groupName.split(" ")[0].replaceAll("\\D+", ""));
                int term = 1;
                int initialHours = yearTermHours.getOrDefault(year + "-" + term, 0);
                bookingQueue.add(new BookingRequest(sectionName, numStudents, initialHours));
            }
        }


        // Print students per year and section in sorted order
        // System.out.println("\n--- Students per Year and Section (Sorted) ---");
        // for (String groupName : sortedGroupNames) {
        //     Map<String, List<Student_Count.Student>> sections = studentGroupsWithSections.get(groupName);
        //     List<String> sortedSectionNames = new ArrayList<>(sections.keySet());
        //     Collections.sort(sortedSectionNames);
        //     for (String sectionName : sortedSectionNames) {
        //         List<Student_Count.Student> students = sections.get(sectionName);
        //         System.out.println(groupName + " - " + sectionName + ":");
        //         for (Student_Count.Student student : students) {
        //             System.out.println("  - " + student.name + " (" + student.yearLevel + "th Year, " + student.course + ")");
        //         }
        //     }
        // }
        // System.out.println("--- End of Sorted Student Details ---");

        System.out.println("\nProcessing Bookings...");
        processRequests(bookingQueue, weekSchedule);

        System.out.println("\nUpdated Weekly Schedule:");
        for (DaySchedule ds : weekSchedule) {
            ds.showAvailableBlocks();
        }

        // Visualize as a table
        printScheduleTable(weekSchedule);
    }

    // Print the weekly schedule as a table
    static void printScheduleTable(List<DaySchedule> weekSchedule) {
        String[] blocks = {"7:00-8:20", "8:20-10:00", "10:00-11:40", "11:40-1:00", "1:00-2:20", "2:20-4:00", "4:00-6:20", "6:20-8:00", "8:00-9:00"};
        System.out.print("Block   ");
        for (DaySchedule ds : weekSchedule) {
            System.out.print("| " + ds.day + " ");
        }
        System.out.println();
        System.out.println("--------" + "------".repeat(weekSchedule.size()));
        for (String block : blocks) {
            System.out.printf("%7s ", block);
            for (DaySchedule ds : weekSchedule) {
                if (ds.availableBlocks.contains(block)) {
                    System.out.print("|  A  ");
                } else if (ds.bookedBy.containsKey(block)) {
                    String who = ds.bookedBy.get(block);
                    System.out.printf("| %-5s", who.length() > 5 ? who.substring(0,5) : who); // Show up to 5 chars
                } else {
                    System.out.print("|  X  ");
                }
            }
            System.out.println();
        }
        System.out.println("A = Available, X = Booked, <name> = who booked");
    }

    // Helper methods for robust extraction
    private static int extractYear(String groupName) {
        // Matches "1st Year", "2nd Year", etc.
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\D*Year").matcher(groupName);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return 0; // fallback
    }

    private static String extractCourse(String groupName) {
        // Assumes format "Xth Year - COURSE"
        int idx = groupName.indexOf(" - ");
        if (idx != -1 && idx + 3 < groupName.length()) {
            return groupName.substring(idx + 3).trim();
        }
        return groupName;
    }
}
