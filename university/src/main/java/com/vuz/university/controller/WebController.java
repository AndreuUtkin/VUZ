package com.vuz.university.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vuz.university.entity.Group;
import com.vuz.university.entity.Student;
import com.vuz.university.entity.Teacher;
import com.vuz.university.service.UniversityService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/web")
@RequiredArgsConstructor
public class WebController {
    
    private final UniversityService universityService;
    
    // ==================== ГЛАВНАЯ СТРАНИЦА ====================
    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("title", "Университет - Главная");
        return "index";
    }
    
    // ==================== СТУДЕНТЫ ====================
    
    @GetMapping("/students")
    public String showStudents(Model model) {
        List<Student> students = universityService.getAllStudents();
        List<Group> groups = universityService.getAllGroups();
        
        model.addAttribute("title", "Студенты");
        model.addAttribute("students", students);
        model.addAttribute("groups", groups);
        model.addAttribute("newStudent", new Student());
        
        return "students";
    }
    
    @PostMapping("/students/add")
    public String addStudent(@ModelAttribute Student student, RedirectAttributes redirectAttributes) {
        try {
            universityService.createStudent(student);
            redirectAttributes.addFlashAttribute("successMessage", "Студент успешно добавлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при добавлении студента: " + e.getMessage());
        }
        return "redirect:/web/students";
    }
    
    @GetMapping("/students/edit/{id}")
    public String showEditStudentForm(@PathVariable Long id, Model model) {
        try {
            Student student = universityService.getStudentById(id);
            List<Group> groups = universityService.getAllGroups();
            
            model.addAttribute("title", "Редактирование студента");
            model.addAttribute("student", student);
            model.addAttribute("groups", groups);
            
            return "edit-student";
        } catch (Exception e) {
            return "redirect:/web/students";
        }
    }
    
    @PostMapping("/students/update/{id}")
    public String updateStudent(@PathVariable Long id, @ModelAttribute Student student, RedirectAttributes redirectAttributes) {
        try {
            student.setId(id);
            universityService.createStudent(student); // save работает и как update при наличии id
            redirectAttributes.addFlashAttribute("successMessage", "Студент успешно обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при обновлении студента: " + e.getMessage());
        }
        return "redirect:/web/students";
    }
    
    @GetMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // Вместо удаления деактивируем студента
            Student student = universityService.getStudentById(id);
            student.setIsActive(false);
            universityService.createStudent(student);
            
            redirectAttributes.addFlashAttribute("successMessage", "Студент успешно деактивирован!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при деактивации студента: " + e.getMessage());
        }
        return "redirect:/web/students";
    }
    
    // ==================== ПРЕПОДАВАТЕЛИ ====================
    
    @GetMapping("/teachers")
    public String showTeachers(Model model) {
        List<Teacher> teachers = universityService.getAllTeachers();
        
        model.addAttribute("title", "Преподаватели");
        model.addAttribute("teachers", teachers);
        model.addAttribute("newTeacher", new Teacher());
        
        return "teachers";
    }
    
    @PostMapping("/teachers/add")
    public String addTeacher(@ModelAttribute Teacher teacher, RedirectAttributes redirectAttributes) {
        try {
            universityService.createTeacher(teacher);
            redirectAttributes.addFlashAttribute("successMessage", "Преподаватель успешно добавлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при добавлении преподавателя: " + e.getMessage());
        }
        return "redirect:/web/teachers";
    }
    
    @GetMapping("/teachers/edit/{id}")
    public String showEditTeacherForm(@PathVariable Long id, Model model) {
        try {
            Teacher teacher = universityService.getTeacherById(id);
            
            model.addAttribute("title", "Редактирование преподавателя");
            model.addAttribute("teacher", teacher);
            
            return "edit-teacher";
        } catch (Exception e) {
            return "redirect:/web/teachers";
        }
    }
    
    @PostMapping("/teachers/update/{id}")
    public String updateTeacher(@PathVariable Long id, @ModelAttribute Teacher teacher, RedirectAttributes redirectAttributes) {
        try {
            teacher.setId(id);
            universityService.createTeacher(teacher);
            redirectAttributes.addFlashAttribute("successMessage", "Преподаватель успешно обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при обновлении преподавателя: " + e.getMessage());
        }
        return "redirect:/web/teachers";
    }
    
    @GetMapping("/teachers/delete/{id}")
    public String deleteTeacher(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Teacher teacher = universityService.getTeacherById(id);
            teacher.setIsActive(false);
            universityService.createTeacher(teacher);
            
            redirectAttributes.addFlashAttribute("successMessage", "Преподаватель успешно деактивирован!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при деактивации преподавателя: " + e.getMessage());
        }
        return "redirect:/web/teachers";
    }
    
    // ==================== ГРУППЫ ====================
    
    @GetMapping("/groups")
    public String showGroups(Model model) {
        List<Group> groups = universityService.getAllGroups();
        
        model.addAttribute("title", "Группы");
        model.addAttribute("groups", groups);
        model.addAttribute("newGroup", new Group());
        
        return "groups";
    }
    
    @PostMapping("/groups/add")
    public String addGroup(@ModelAttribute Group group, RedirectAttributes redirectAttributes) {
        try {
            universityService.createGroup(group);
            redirectAttributes.addFlashAttribute("successMessage", "Группа успешно добавлена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при добавлении группы: " + e.getMessage());
        }
        return "redirect:/web/groups";
    }
    
    @GetMapping("/groups/edit/{id}")
    public String showEditGroupForm(@PathVariable Long id, Model model) {
        try {
            Group group = universityService.getGroupById(id);
            
            model.addAttribute("title", "Редактирование группы");
            model.addAttribute("group", group);
            
            return "edit-group";
        } catch (Exception e) {
            return "redirect:/web/groups";
        }
    }
    
    @PostMapping("/groups/update/{id}")
    public String updateGroup(@PathVariable Long id, @ModelAttribute Group group, RedirectAttributes redirectAttributes) {
        try {
            group.setId(id);
            universityService.createGroup(group);
            redirectAttributes.addFlashAttribute("successMessage", "Группа успешно обновлена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при обновлении группы: " + e.getMessage());
        }
        return "redirect:/web/groups";
    }
    
    @GetMapping("/groups/delete/{id}")
    public String deleteGroup(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Group group = universityService.getGroupById(id);
            group.setIsActive(false);
            universityService.createGroup(group);
            
            redirectAttributes.addFlashAttribute("successMessage", "Группа успешно деактивирована!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при деактивации группы: " + e.getMessage());
        }
        return "redirect:/web/groups";
    }
    
    @GetMapping("/groups/{id}/students")
    public String showGroupStudents(@PathVariable Long id, Model model) {
        try {
            Group group = universityService.getGroupById(id);
            List<Student> students = universityService.getStudentsByGroup(id);
            
            model.addAttribute("title", "Студенты группы " + group.getName());
            model.addAttribute("group", group);
            model.addAttribute("students", students);
            
            return "group-students";
        } catch (Exception e) {
            return "redirect:/web/groups";
        }
    }
    
    // ==================== СТАТИСТИКА ====================
    
    @GetMapping("/stats")
    public String showStats(Model model) {
        try {
            UniversityService.UniversityStats stats = universityService.getUniversityStats();
            
            model.addAttribute("title", "Статистика университета");
            model.addAttribute("stats", stats);
            
            return "stats";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при получении статистики: " + e.getMessage());
            return "stats";
        }
    }
}