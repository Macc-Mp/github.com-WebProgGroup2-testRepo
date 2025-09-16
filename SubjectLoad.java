public class SubjectLoad {
    String subjectName;
    double requiredHours;
    int term;
    int year;
    String program;

    public SubjectLoad(String subjectName, double requiredHours, int term, int year, String program) {
        this.subjectName = subjectName;
        this.requiredHours = requiredHours;
        this.term = term;
        this.year = year;
        this.program = program;
    }

    @Override
    public String toString() {
    return "SubjectLoad{" +
        "subjectName='" + subjectName + '\'' +
        ", requiredHours=" + requiredHours +
        ", term=" + term +
        ", year=" + year +
        ", program='" + program + '\'' +
        '}';
    }
}
