package org.example.studentmanagementsystem.repository;

import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.studentmanagementsystem.data.Student;
import org.example.studentmanagementsystem.data.StudentCourse;

@Mapper
public interface StudentRepositry {

  @Select("SELECT * FROM students WHERE is_deleted = FALSE")
  List<Student> searchStudents();

  @Select("SELECT * FROM students WHERE id = #{id} AND is_deleted = FALSE")
  Student searchStudentById(@Param("id") Long id);

  @Select("SELECT * FROM students_courses")
  List<StudentCourse> searchStudentCourses();

  @Select("SELECT * FROM students_courses WHERE student_id = #{studentId} ORDER BY id")
  List<StudentCourse> searchStudentCoursesByStudentId(@Param("studentId") Long studentId);

  @Insert("""
      INSERT INTO students (
          name, kana_name, nickname, email,
          area, age, sex, remark, is_deleted
      )
      VALUES (
          #{name}, #{kanaName}, #{nickname}, #{email},
          #{area}, #{age}, #{sex}, #{remark}, FALSE
      )
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void registerStudent(Student student);

  @Insert("""
      INSERT INTO students_courses (
          student_id, course_name, course_start_at, course_end_at
      )
      VALUES (
          #{studentId}, #{courseName}, #{courseStartAt}, #{courseEndAt}
      )
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void registerStudentCourse(StudentCourse studentCourse);

  @Update("""
      UPDATE students
      SET name = #{name}, kana_name = #{kanaName}, nickname = #{nickname},
          email = #{email}, area = #{area}, age = #{age}, sex = #{sex}, remark = #{remark},
          is_deleted = #{deleted}
      WHERE id = #{id} AND is_deleted = FALSE
      """)
  int updateStudent(Student student);

  @Update("""
      UPDATE students_courses
      SET course_name = #{course.courseName}, course_start_at = #{course.courseStartAt},
          course_end_at = #{course.courseEndAt}
      WHERE id = #{course.id} AND student_id = #{studentId}
      """)
  int updateStudentCourse(@Param("studentId") Long studentId, @Param("course") StudentCourse course);

}
