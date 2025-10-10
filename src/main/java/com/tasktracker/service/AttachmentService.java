package com.tasktracker.service;

import com.tasktracker.dto.AttachmentDTO;
import com.tasktracker.entity.Attachment;
import com.tasktracker.entity.Task;
import com.tasktracker.repository.AttachmentRepository;
import com.tasktracker.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttachmentService {
    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final FileStorageService fileStorageService;

    public AttachmentService(AttachmentRepository attachmentRepository, TaskRepository taskRepository, FileStorageService fileStorageService) {
        this.attachmentRepository = attachmentRepository;
        this.taskRepository = taskRepository;
        this.fileStorageService = fileStorageService;
    }

    public AttachmentDTO addAttachment(Long taskId, MultipartFile file) throws Exception {
        Task task = taskRepository.findById(taskId).orElseThrow();
        String fileUrl = fileStorageService.store(file);
        Attachment a = Attachment.builder()
                .task(task)
                .fileName(file.getOriginalFilename())
                .fileUrl(fileUrl)
                .uploadedAt(LocalDateTime.now())
                .build();
        Attachment saved = attachmentRepository.save(a);
        AttachmentDTO d = new AttachmentDTO();
        d.setId(saved.getId()); d.setTaskId(taskId); d.setFileName(saved.getFileName()); d.setFileUrl(saved.getFileUrl()); d.setUploadedAt(saved.getUploadedAt());
        return d;
    }

    public List<AttachmentDTO> getAttachments(Long taskId) {
        return attachmentRepository.findByTaskId(taskId).stream().map(a -> {
            AttachmentDTO d = new AttachmentDTO();
            d.setId(a.getId()); d.setTaskId(taskId); d.setFileName(a.getFileName()); d.setFileUrl(a.getFileUrl()); d.setUploadedAt(a.getUploadedAt());
            return d;
        }).collect(Collectors.toList());
    }
}
