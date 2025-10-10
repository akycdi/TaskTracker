package com.tasktracker.controller;

import com.tasktracker.dto.AttachmentDTO;
import com.tasktracker.service.AttachmentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/attachments")
public class AttachmentController {
    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping(value = "/task/{taskId}")
    public AttachmentDTO add(@PathVariable Long taskId, @RequestParam MultipartFile file) throws Exception {
        return attachmentService.addAttachment(taskId, file);
    }

    @GetMapping("/task/{taskId}")
    public List<AttachmentDTO> list(@PathVariable Long taskId) {
        return attachmentService.getAttachments(taskId);
    }
}
