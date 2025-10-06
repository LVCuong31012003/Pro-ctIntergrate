package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FileSystemStorageService implements StorageService{
    @Value("${app.upload.root:uploads}")
    private String rootDir;

    @Override
    public String saveOne(MultipartFile file, String subFolder) throws IOException {
        Path root = Paths.get("uploads").toAbsolutePath(); // gốc duy nhất
        Path dir  = root.resolve(subFolder);                  // subDir chỉ nên là "trips/2"
        Files.createDirectories(dir);

        String ext = Optional.ofNullable(file.getOriginalFilename())
                .filter(n -> n.contains("."))
                .map(n -> n.substring(n.lastIndexOf('.')))
                .orElse("");
        String name = UUID.randomUUID() + ext;

        Path dest = dir.resolve(name);
        file.transferTo(dest.toFile());

        // Giá trị lưu DB là web-path tương đối, DÙNG "/" (kể cả Windows)
        String webPath = "uploads/" + subFolder.replace("\\", "/") + "/" + name;
        return webPath;
    }

    public String saveReviewImage(Integer tripId, MultipartFile file) throws IOException {
        // Gọi lại hàm tổng quát
        return saveOne(file, "reviews/" + tripId);
    }

    @Override
    public void deleteRecursive(String subFolder) throws IOException {
        Path base = Paths.get(rootDir).resolve(subFolder).normalize();
        if (!Files.exists(base)) return;
        // xoá toàn bộ file trong thư mục
        Files.walk(base)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                });
    }

    @Override
    public Path resolve(String relativePath) {
        return Paths.get(rootDir).resolve(relativePath).normalize();
    }

    private String getExt(String name) {
        if (name == null) return null;
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot) : null;
    }

}
