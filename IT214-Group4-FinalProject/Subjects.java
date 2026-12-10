public class Subjects {
    private String subjectId;
    private String subjectName;
    private int units;
    private String courseId;
    private String semester;

    public Subjects() {}

    public Subjects(String subjectId, String subjectName, int units, String courseId, String semester) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.units = units;
        this.courseId = courseId;
        this.semester = semester;
    }

    public String getSubjectId() { return subjectId; }
    public void setSubjectId(String subjectId) { this.subjectId = subjectId; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public int getUnits() { return units; }
    public void setUnits(int units) { this.units = units; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
}