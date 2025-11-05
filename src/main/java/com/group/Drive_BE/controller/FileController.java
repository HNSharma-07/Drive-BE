package com.group.Drive_BE.controller;

import com.group.Drive_BE.entity.FileEntity;
import com.group.Drive_BE.service.FileStorageService;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {
    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file")MultipartFile file,
                                             @RequestParam(value = "parentFolderId", required = false) Long parentFolderId) {
        try {
            String response = fileStorageService.saveFile(file, parentFolderId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("File upload fail...");
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile (@PathVariable Long id) {
        try {
            FileEntity fileEntity = fileStorageService.getFileById(id);
            Path path = Paths.get(fileEntity.getPath());
            Resource resource = new UrlResource(path.toUri());
            return ResponseEntity.ok()
                    .header("content-Disposition", "attachment; filename=\""+fileEntity.getName()+"\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(404).build();
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<FileEntity>> listFiles(@RequestParam(value = "parentFolderId", required = false) Long parentFolderId) {
        List<FileEntity> files;
        if(parentFolderId==null) {
            files = fileStorageService.getFilesInFolder(null);
        }else {
            files = fileStorageService.getFilesInFolder(parentFolderId);
        }
        return ResponseEntity.ok(files);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable Long id){
        try {
            FileEntity fileEntity = fileStorageService.getFileById(id);
            Path path = Paths.get(fileEntity.getPath());
            Files.deleteIfExists(path);
            fileStorageService.deleteById(id);
            return ResponseEntity.ok("file deleted successfully...");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Fail to delete file...");
        }
    }
}
