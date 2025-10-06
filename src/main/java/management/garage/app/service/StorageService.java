package management.garage.app.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface StorageService {
    String saveOne(MultipartFile files, String subFolder) throws IOException;
    void deleteRecursive(String subFolder) throws IOException; // xoá thư mục chuyến nếu cần
    Path resolve(String relativePath);
}
