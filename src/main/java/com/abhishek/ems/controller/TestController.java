package com.abhishek.ems.controller;

import com.abhishek.ems.repository.DepartmentRepository;
import com.abhishek.ems.repository.EmployeeRepository;
import com.abhishek.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    @GetMapping("/count")
    public Map<String, Long> getCounts() {
        Map<String, Long> counts = new HashMap<>();
        counts.put("departments", departmentRepository.count());
        counts.put("employees", employeeRepository.count());
        counts.put("users", userRepository.count());
        return counts;
    }

    @GetMapping("/whoami")
    public Map<String, String> whoAmI() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Map<String, String> info = new HashMap<>();
        info.put("username", auth.getName());
        info.put("authorities", auth.getAuthorities().toString());
        info.put("authenticated", String.valueOf(auth.isAuthenticated()));
        return info;
    }
}
