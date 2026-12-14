package com.sliit.feedback.domain.session;

import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AcademicDomainTest {

    @Test
    void moduleAndSemesterKeepCleanLabels() {
        Module module = new Module(0, " ec2943 ", " Object Oriented Programming ");
        Semester semester = new Semester(0, " Year 2 Semester 1 ");

        assertEquals("EC2943", module.getCode());
        assertEquals("Object Oriented Programming", module.getName());
        assertEquals("Year 2 Semester 1", semester.getLabel());
    }

    @Test
    void lecturerKeepsCleanContactDetails() {
        Lecturer lecturer = new Lecturer(0, " Sample Lecturer ", " lecturer@example.test ");

        assertEquals("Sample Lecturer", lecturer.getName());
        assertEquals("lecturer@example.test", lecturer.getEmail());
    }

    @Test
    void sessionCanBeCreatedFromDomainObjects() {
        Module module = new Module(1, "ec2943", "Object Oriented Programming");
        Lecturer lecturer = new Lecturer(2, "Sample Lecturer", "lecturer@example.test");
        Semester semester = new Semester(3, "Year 2 Semester 1");
        LocalDateTime openAt = LocalDateTime.of(2026, 12, 14, 9, 0);
        LocalDateTime closeAt = openAt.plusDays(7);

        FeedbackSession session = new FeedbackSession(
                module, lecturer, semester, openAt, closeAt, 100, 20);

        assertEquals("EC2943", session.getModuleCode());
        assertEquals("Object Oriented Programming", session.getModuleName());
        assertEquals("Sample Lecturer", session.getLecturerName());
        assertEquals("lecturer@example.test", session.getLecturerEmail());
        assertEquals("Year 2 Semester 1", session.getSemester());
    }

    @Test
    void academicDomainRejectsInvalidDetails() {
        assertThrows(ValidationException.class, () -> new Module(0, " ", "Module name"));
        assertThrows(ValidationException.class, () -> new Semester(0, " "));
        assertThrows(ValidationException.class,
                () -> new Lecturer(0, "Sample Lecturer", "not-an-email"));
    }
}
