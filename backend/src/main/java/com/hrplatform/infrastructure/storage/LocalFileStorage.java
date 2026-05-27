package com.hrplatform.infrastructure.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class LocalFileStorage {
  private final Path root;

  public LocalFileStorage(@Value("${app.storage.local-root}") String root) {
    this.root = Path.of(root).toAbsolutePath().normalize();
  }

  public StoredFile store(UUID employeeId, String documentType, MultipartFile file) {
    try {
      String originalFilename = file.getOriginalFilename() == null ? "upload.bin" : file.getOriginalFilename();
      String safeFilename = UUID.randomUUID() + "-" + originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
      Path directory = root.resolve(employeeId.toString()).resolve(documentType.replaceAll("[^a-zA-Z0-9._-]", "_"));
      Files.createDirectories(directory);
      Path target = directory.resolve(safeFilename).normalize();
      if (!target.startsWith(root)) {
        throw new IllegalArgumentException("Invalid storage path");
      }
      file.transferTo(target);
      return new StoredFile(target.toString(), originalFilename, file.getContentType(), file.getSize());
    } catch (IOException ex) {
      throw new IllegalStateException("Unable to store file", ex);
    }
  }

  public record StoredFile(String path, String originalFilename, String contentType, long sizeBytes) {}
}
