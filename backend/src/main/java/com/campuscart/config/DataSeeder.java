package com.campuscart.config;

import com.campuscart.entity.*;
import com.campuscart.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final StudentRepository studentRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public DataSeeder(
            StudentRepository studentRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            PurchaseRequestRepository purchaseRequestRepository,
            PasswordEncoder passwordEncoder,
            AppProperties appProperties) {
        this.studentRepository = studentRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    @Override
    @Transactional
    public void run(String... args) {
        bootstrapAdminIfEnabled();
        if (studentRepository.countByRole(Role.STUDENT) == 0) {
            seedDemoMarketplace();
        }
    }

    private void bootstrapAdminIfEnabled() {
        AppProperties.AdminBootstrap cfg = appProperties.getAdminBootstrap();
        if (!cfg.isEnabled() || !StringUtils.hasText(cfg.getEmail()) || !StringUtils.hasText(cfg.getPassword())) {
            return;
        }
        if (studentRepository.existsByEmailIgnoreCase(cfg.getEmail())) {
            return;
        }

        Student admin = new Student();
        admin.setFullName(cfg.getFullName());
        admin.setEmail(cfg.getEmail().trim().toLowerCase());
        admin.setStudentId(cfg.getStudentId());
        admin.setDepartment("Administration");
        admin.setSemester(8);
        admin.setPhoneNumber("9999900001");
        admin.setPasswordHash(passwordEncoder.encode(cfg.getPassword()));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        admin.setBio("Campus Cart Platform Administrator");
        studentRepository.save(admin);
        log.info("Bootstrapped admin account for {}", admin.getEmail());
    }

    private void seedDemoMarketplace() {
        String demoPasswordHash = passwordEncoder.encode("Student@123");

        createStudent("Aarav Sharma", "aarav.sharma@campuscart.edu", "1CC23CS001",
                "Computer Science", 6, "9876543210", demoPasswordHash,
                "Final-year CSE student selling textbooks and desk gear before graduation.");
        createStudent("Diya Patel", "diya.patel@campuscart.edu", "1CC24EC014",
                "Electronics & Comm.", 4, "9876543211", demoPasswordHash,
                "Hostel resident looking for lab gear and study essentials.");
        createStudent("Rohan Verma", "rohan.verma@campuscart.edu", "1CC23ME028",
                "Mechanical Engg.", 6, "9876543212", demoPasswordHash,
                "Cycling enthusiast and mech senior.");

        log.info("Seeded demo students for Campus Cart (no demo products seeded).");
    }

    private Student createStudent(
            String name, String email, String studentId, String dept,
            int sem, String phone, String hash, String bio) {
        Student s = new Student();
        s.setFullName(name);
        s.setEmail(email);
        s.setStudentId(studentId);
        s.setDepartment(dept);
        s.setSemester(sem);
        s.setPhoneNumber(phone);
        s.setPasswordHash(hash);
        s.setRole(Role.STUDENT);
        s.setEnabled(true);
        s.setBio(bio);
        return studentRepository.save(s);
    }
}
