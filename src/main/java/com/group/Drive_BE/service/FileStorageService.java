package com.group.Drive_BE.service;

import com.group.Drive_BE.entity.FileEntity;
import com.group.Drive_BE.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final FileRepository fileRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public String saveFile(MultipartFile file, Long parentFolderId) throws IOException {
        Path uploadPath = Paths.get(uploadDir);

        if(!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        FileEntity fileEntity = new FileEntity();
        fileEntity.setName(fileName);
        fileEntity.setPath(filePath.toString());
        fileEntity.setSize(file.getSize());
        fileEntity.setParentFolderId(parentFolderId);
        fileEntity.setCreatedAt(LocalDateTime.now());
        fileEntity.setType("file");

        fileRepository.save(fileEntity);

        return "file uploaded successfully...";
    }

    public List<FileEntity> getFilesInFolder(Long parentFolderId) {
         if(parentFolderId==null) {
             return fileRepository.findAll()
                     .stream()
                     .filter(f -> f.getParentFolderId()==null)
                     .collect(Collectors.toList());
         }
         else {
             return fileRepository.findAll()
                     .stream()
                     .filter(f -> parentFolderId.equals(f.getParentFolderId()))
                     .collect(Collectors.toList());
         }
    }

    public FileEntity getFileById(Long id) {
        return fileRepository.findById(id).orElseThrow(() -> new RuntimeException("File Not Found..."));
    }

    public void deleteById(Long id) {
        fileRepository.deleteById(id);
    }
}
