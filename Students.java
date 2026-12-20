public class Students {
    private final String studentId, firstName, lastName, gender, birthdate, address, contactNumber, courseId;

    public Students(String studentId, String firstName, String lastName, String gender,
                    String birthdate, String address, String contactNumber, String courseId) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.birthdate = birthdate;
        this.address = address;
        this.contactNumber = contactNumber;
        this.courseId = courseId;
    }

    public String getStudentId() { return studentId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getGender() { return gender; }
    public String getBirthdate() { return birthdate; }
    public String getAddress() { return address; }
    public String getContactNumber() { return contactNumber; }
    public String getCourseId() { return courseId; }
}
