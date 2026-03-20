package com.sentinel.keystore_sentinel.controller;

import com.sentinel.keystore_sentinel.repository.CertificateRecordRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CertificateRecordRepository certificateRecordRepository;

    public HomeController(CertificateRecordRepository certificateRecordRepository) {
        this.certificateRecordRepository = certificateRecordRepository;
    }

    @GetMapping("/")
    public String index(Model model) {
        var certificates = certificateRecordRepository.findAllByOrderByValidToAsc();

        long criticalCount = certificates.stream()
                .filter(c -> c.getDaysRemaining() <= 7)
                .count();

        long warningCount = certificates.stream()
                .filter(c -> c.getDaysRemaining() > 7 && c.getDaysRemaining() <= 30)
                .count();

        long healthyCount = certificates.stream()
                .filter(c -> c.getDaysRemaining() > 30)
                .count();

        model.addAttribute("certificates", certificates);
        model.addAttribute("criticalCount", criticalCount);
        model.addAttribute("warningCount", warningCount);
        model.addAttribute("healthyCount", healthyCount);
        model.addAttribute("totalCount", certificates.size());

        return "index";
    }
}