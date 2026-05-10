package com.example.social_media.service;

import com.example.social_media.exception.AvatarUpdateException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

@Service
public class AvatarService {

    @Value("${avatar.service.path}")
    private String avatarPath;

    //TODO: remove old image if exists.
    public String updateAvatarImage(MultipartFile image) {
        Path path = Path.of(avatarPath);
        try {
            Files.createDirectories(path);
            String fileName = image.getOriginalFilename();
            if (fileName == null || !fileName.contains(".")) {
                throw new AvatarUpdateException("Invalid file name.");
            }
            String extension = fileName.substring(fileName.lastIndexOf(".") + 1);
            Set<String> allowedExtensions = Set.of("png", "jpg", "jpeg", "webp");
            if (!allowedExtensions.contains(extension)) {
                throw new AvatarUpdateException("Invalid file extension.");
            }
            String newName = UUID.randomUUID() + "." + extension;
            Path newPath = path.resolve(newName);
            image.transferTo(newPath);
            return "/avatars/" + newName;

        } catch (Exception ex) {
            throw new AvatarUpdateException(String.format("Error while uploading avatar image: %s", ex.getMessage()));
        }
    }
}
