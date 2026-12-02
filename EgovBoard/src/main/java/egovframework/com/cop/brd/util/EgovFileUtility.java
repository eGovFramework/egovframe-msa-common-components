package egovframework.com.cop.brd.util;

import egovframework.com.cop.brd.service.FileVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
@Slf4j
public class EgovFileUtility {

    @Value("${file.board.upload-dir:#{systemProperties['user.home'] + '/upload/board'}}")
    private String uploadDir;

    @Value("${file.board.allowed-extensions:jpg,jpeg,gif,bmp,png,pdf}")
    private String allowedExtensions;

    @Value("${file.max-file-size:1048576}")
    private Long maxFileSize;

    private static final Pattern UNSAFE_FILENAME_CHARS =
            Pattern.compile("[\\p{Cntrl}<>:\"/\\\\|?*]");

    public List<FileVO> parseFile(List<MultipartFile> files) throws IOException {
        List<FileVO> result = new ArrayList<>();

        File uploadDirectory = new File(uploadDir);
        if (!uploadDirectory.exists() && !uploadDirectory.mkdirs()) {
            log.error("##### Upload directory creation failed");
        } else {
            log.debug("##### Upload directory created successfully");
        }

        log.debug("##### EgovEnvCryptoServiceImpl files size >>> {}", files.size());

        int fileSn = 0;
        for (MultipartFile file : files) {
            log.debug("##### Processing file: {}", file.getOriginalFilename());

            String originalFileName = file.getOriginalFilename();
            if (originalFileName == null || originalFileName.trim().isEmpty()) {
                continue;
            }

            String safeName = sanitizeFilename(originalFileName);
            boolean isValid = rejectReason(file) == null;
            // If the file is not valid, move to the next iteration
            if (!isValid) {
                continue;
            }

            // Proceed with file processing
            String newFileName = newFileName();
            File destinationFile = new File(uploadDir, newFileName);
            file.transferTo(destinationFile);

            FileVO fileVO = new FileVO();
            fileVO.setUseAt("Y");
            fileVO.setFileSn(String.valueOf(fileSn++));
            fileVO.setFileStreCours(uploadDir);
            fileVO.setStreFileNm(newFileName);
            fileVO.setOrignlFileNm(safeName);
            int dot = safeName.lastIndexOf('.');
            fileVO.setFileExtsn(dot >= 0 ? safeName.substring(dot + 1) : "");
            fileVO.setFileSize(file.getSize());
            result.add(fileVO);
        }

        return result;
    }

    /**
     * 첨부할 수 없는 파일이 있으면 첫 번째 파일의 거부 사유(안내메시지), 모두 첨부 가능하면 null.
     * 저장 전에 확인하여 거부된 파일이 조용히 빠진 채 등록·수정되지 않도록 한다.
     */
    public String findRejectedFileMessage(List<MultipartFile> files) throws IOException {
        for (MultipartFile file : files) {
            String reason = rejectReason(file);
            if (reason != null) {
                return file.getOriginalFilename() + " : " + reason;
            }
        }
        return null;
    }

    private String rejectReason(MultipartFile file) throws IOException {
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.trim().isEmpty()) {
            return null;
        }
        String safeName = sanitizeFilename(originalFileName);
        Path targetPath = Paths.get(uploadDir).resolve(safeName).normalize();
        if (file.isEmpty()) {
            return "빈 파일은 첨부할 수 없습니다.";
        } else if (file.getSize() > maxFileSize) {
            return "파일 크기는 " + (maxFileSize / 1024 / 1024) + "MB 를 넘을 수 없습니다.";
        } else if (!targetPath.startsWith(Paths.get(uploadDir))) {
            return "올바르지 않은 파일 경로입니다.";
        } else if (!validFileType(file) || !validFileExtension(safeName)) {
            return "허용되지 않는 파일 형식입니다. (" + allowedExtensions + ")";
        }
        return null;
    }

    private boolean validFileType(MultipartFile file) throws IOException {
        Tika tika = new Tika();
        String contentType = tika.detect(file.getInputStream());
        return contentType != null && (contentType.startsWith("image/") || contentType.equals("application/pdf"));
    }

    private boolean validFileExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return false;
        }
        // 로케일 독립: 터키어 등 일부 로케일에서 대소문자 규칙 차이로
        // 허용 확장자(예: GIF) 비교가 어긋나 정상 파일이 거부되는 문제 방지
        String extension = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        return Arrays.asList(allowedExtensions.split(",")).contains(extension);
    }

    private String sanitizeFilename(String original) {
        if (original == null) {
            return "untitled";
        }
        String name = original.replaceAll("[\\\\/]", "_");
        name = UNSAFE_FILENAME_CHARS.matcher(name).replaceAll("_");
        if (name.length() > 200) {
            name = name.substring(0, 200);
        }
        if (name.trim().isEmpty()) {
            name = "untitled";
        }
        return name;
    }

    // 저장 파일명: 추측 불가한 UUID (Base64 암호문의 '/', '+' 로 인한 경로 오류 방지)
    private String newFileName() {
        return "BBS_" + UUID.randomUUID().toString().replace("-", "");
    }

}
