package com.sentinel.keystore_sentinel.controller;

import com.sentinel.keystore_sentinel.service.KeystoreSyncService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SyncController {

    private final KeystoreSyncService keystoreSyncService;

    public SyncController(KeystoreSyncService keystoreSyncService) {
        this.keystoreSyncService = keystoreSyncService;
    }

    @PostMapping("/sync")
    public String sync(RedirectAttributes redirectAttributes) {
        try {
            int count = keystoreSyncService.syncFromSap();
            redirectAttributes.addFlashAttribute("message",
                    "SAP sync completed successfully. Loaded " + count + " keystore entries.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error",
                    "SAP sync failed: " + rootMessage(ex));
        }
        return "redirect:/";
    }

    private String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current.getMessage();
    }
}