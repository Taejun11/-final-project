package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.entity.Department;
import THE_JEONG.Hospital.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {
    private final DepartmentRepository departmentRepository;

    public void save(String name) {
        departmentRepository.save(new Department(null, name));
    }

    public List<String> getAllNames() {
        return departmentRepository.findAll()
                .stream()
                .map(Department::getName)
                .collect(Collectors.toList());
    }
    public boolean existsByName(String department) {
        return departmentRepository.existsByName(department);
    }
    public List<Department> findAll() {
        return departmentRepository.findAll();
    }
}
