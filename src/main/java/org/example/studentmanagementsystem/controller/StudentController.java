package org.example.studentmanagementsystem.controller;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.example.studentmanagementsystem.controller.converter.StudentConverter;
import org.example.studentmanagementsystem.data.Student;
import org.example.studentmanagementsystem.data.StudentCourse;
import org.example.studentmanagementsystem.domain.StudentDetail;
import org.example.studentmanagementsystem.service.StudentService;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
public class StudentController {

  private final StudentService studentService;
  private final StudentConverter studentConverter;

  @GetMapping("/students")
  public String getStudents(Model model) {
    List<Student> students = studentService.searchStudents();
    List<StudentCourse> studentCourses = studentService.searchStudentCourses();
    List<StudentDetail> studentDetails = studentConverter.convertStudentDetails(students,
        studentCourses);
    model.addAttribute("studentDetails", studentDetails);
    return "studentList";
  }

  @GetMapping("/students/{id}")
  public String showUpdateStudent(@PathVariable("id") Long id, Model model) {
    StudentDetail detail = studentService.searchStudentDetail(id);
    if (detail == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "受講生が見つかりません");
    }

    model.addAttribute("editDetail", detail);
    return "updateStudent";
  }

  @PostMapping("/students/{id}")
  public String updateStudent(@PathVariable("id") Long id,
      @ModelAttribute("editDetail") StudentDetail detail, BindingResult errors) {
    Student student = detail.getStudent();
    if (student == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "受講生情報を入力してください");
    }
    student.setId(id);
    if (detail.getStudentCourses() == null) {
      detail.setStudentCourses(List.of());
    }
    Set<Long> courseIds = new HashSet<>();
    for (StudentCourse course : detail.getStudentCourses()) {
      if (course == null || course.getId() == null || !courseIds.add(course.getId())) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "コースIDが不正です");
      }
      if (course.getCourseName() == null || course.getCourseName().isBlank()
          || course.getCourseName().length() > 50) {
        errors.reject("courseName", "コース名は1〜50文字で入力してください。");
      }
    }
    if (student.getName() == null || student.getName().isBlank()
        || student.getKanaName() == null || student.getKanaName().isBlank()
        || student.getEmail() == null || student.getEmail().isBlank()) {
      errors.reject("required", "名前、カナ名、メールアドレスを入力してください。");
    }
    if (student.getAge() < 0) {
      errors.rejectValue("student.age", "negative", "年齢は0以上で入力してください。");
    }

    if (errors.hasErrors()) {
      return "updateStudent";
    }

    try {
      if (!studentService.updateStudent(id, detail)) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "受講生が見つかりません");
      }
    } catch (OptimisticLockingFailureException ex) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "画面を開き直してください", ex);
    }
    return "redirect:/students";
  }

  @GetMapping("/studentCourses")
  public List<StudentCourse> getStudentCourses() {
    return studentService.searchStudentCourses();
  }

  @GetMapping("/newStudent")
  public String newStudent(Model model) {
    StudentDetail studentDetail = new StudentDetail();
    studentDetail.setStudent(new Student());

    List<StudentCourse> studentCourses = new ArrayList<>();
    studentCourses.add(new StudentCourse());
    studentDetail.setStudentCourses(studentCourses);

    model.addAttribute("studentDetail", studentDetail);
    return "registerStudent";
  }

  @PostMapping("/registerStudent")
  public String registerStudent(
      @ModelAttribute("studentDetail") StudentDetail studentDetail, BindingResult bindingResult) {

    if (bindingResult.hasErrors()) {
      return "registerStudent";
    }

    studentService.registerStudent(studentDetail);
    return "redirect:/students";
  }

}
