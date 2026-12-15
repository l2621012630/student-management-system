package org.example.studentmanagementsystem.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.example.studentmanagementsystem.data.Student;
import org.example.studentmanagementsystem.data.StudentCourse;
import org.example.studentmanagementsystem.domain.StudentDetail;
import org.example.studentmanagementsystem.repository.StudentRepositry;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentService {

  private final StudentRepositry studentRepositry;

  public List<Student> searchStudents() {
    return studentRepositry.searchStudents();
  }

  public List<StudentCourse> searchStudentCourses() {
    return studentRepositry.searchStudentCourses();
  }

  public StudentDetail searchStudentDetail(Long id) {
    Student student = studentRepositry.searchStudentById(id);
    if (student == null) {
      return null;
    }

    StudentDetail detail = new StudentDetail();
    detail.setStudent(student);
    detail.setStudentCourses(studentRepositry.searchStudentCoursesByStudentId(id));
    return detail;
  }

  @Transactional
  public boolean updateStudent(Long id, StudentDetail detail) {
    Student student = detail.getStudent();
    student.setId(id);
    if (studentRepositry.updateStudent(student) == 0) {
      return false;
    }

    for (StudentCourse course : detail.getStudentCourses()) {
      if (studentRepositry.updateStudentCourse(id, course) != 1) {
        throw new OptimisticLockingFailureException("更新対象のコースが見つかりません。");
      }
    }
    return true;
  }

  @Transactional
  public void registerStudent(StudentDetail studentDetail) {
    Student student = studentDetail.getStudent();
    StudentCourse studentCourse = studentDetail.getStudentCourses().get(0);

    studentRepositry.registerStudent(student);

    studentCourse.setStudentId(student.getId());
    studentRepositry.registerStudentCourse(studentCourse);
  }

}
