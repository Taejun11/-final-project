package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.entity.Department;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.DepartmentRepository;
import THE_JEONG.Hospital.service.DepartmentService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentRepository departmentRepository;
    private final DepartmentService departmentService;

    // 진료과 전체 목록 (JSON 반환)
    @GetMapping("/all")
    @ResponseBody
    public List<String> getAllDepartmentNames() {
        return departmentRepository.findAll()
                .stream()
                .map(Department::getName)
                .collect(Collectors.toList());
    }

    // 진료과 추가 폼 (관리자만 접근, 보안은 SecurityConfig에서 처리)
    @GetMapping("/add")
    public String showAddForm() {
        return "add-department"; // templates/add-department.html
    }

    // 진료과 추가 처리
    @PostMapping("/add")
    public String addDepartment(@RequestParam String name) {
        departmentService.save(name);
        return "redirect:/departments/list";
    }


    @GetMapping("/list")
    public String listDepartments(Model model) {
        List<Department> departments = departmentRepository.findAll();
        model.addAttribute("departments", departments);
        return "department-list"; // 리스트 페이지
    }

    @GetMapping("/edit/{id}")
    public String editDepartmentForm(@PathVariable Long id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 ID"));
        model.addAttribute("department", dept);
        return "edit-department";
    }


    @PostMapping("/edit/{id}")
    public String updateDepartment(@PathVariable Long id, @RequestParam String name) {
        Department dept = departmentRepository.findById(id).orElseThrow();
        dept.setName(name);
        departmentRepository.save(dept);
        return "redirect:/departments/list";
    }

    @PostMapping("/delete/{id}")
    public String deleteDepartment(@PathVariable Long id) {
        departmentRepository.deleteById(id);
        return "redirect:/departments/list";
    }

}
