package com.myweb.backend.utils;

import com.aliyun.oss.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class Oss {

    private static final String endpoint = "oss-cn-nanjing.aliyuncs.com";
    private static final String accessKeyId = System.getenv("OSS_ACCESS_KEY_ID");
    private static final String accessKeySecret = System.getenv("OSS_ACCESS_KEY_SECRET");
    private static final String bucketName = "workimages-ly";

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
        "jpg", "jpeg", "png", "gif", "bmp", "webp"
    ));

    private static final Set<String> ALLOWED_MIME_TYPES = new HashSet<>(Arrays.asList(
        "image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp"
    ));

    private static final byte[] JPEG_MAGIC = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_MAGIC = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] GIF_MAGIC_87 = new byte[]{0x47, 0x49, 0x46, 0x38, 0x37, 0x61};
    private static final byte[] GIF_MAGIC_89 = new byte[]{0x47, 0x49, 0x46, 0x38, 0x39, 0x61};
    private static final byte[] BMP_MAGIC = new byte[]{0x42, 0x4D};
    private static final byte[] WEBP_MAGIC_PREFIX = new byte[]{0x52, 0x49, 0x46, 0x46};
    private static final byte[] WEBP_MAGIC_SUFFIX = new byte[]{0x57, 0x45, 0x42, 0x50};

    public static String getFileUrl(MultipartFile fileupload) throws OSSException, ClientException, IOException {
        validateFile(fileupload);

        String suffix = getSafeSuffix(fileupload);

        if (accessKeyId == null || accessKeySecret == null) {
            throw new IllegalStateException("OSS_ACCESS_KEY_ID 和 OSS_ACCESS_KEY_SECRET 环境变量必须设置");
        }
        OSSClient ossClient = new OSSClient(endpoint, accessKeyId, accessKeySecret);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddhhmmssSSS");
        String dateString = sdf.format(new Date()) + "." + suffix;

        ossClient.putObject(bucketName, dateString, new ByteArrayInputStream(fileupload.getBytes()));

        Date expiration = new Date(new Date().getTime() + 3600L * 1000 * 24 * 365 * 100);
        URL url = ossClient.generatePresignedUrl(bucketName, dateString, expiration);

        ossClient.shutdown();

        return url.toString();
    }

    private static void validateFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小不能超过5MB");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IllegalArgumentException("文件名无效");
        }

        if (originalFilename.contains("..") || originalFilename.contains("/") || originalFilename.contains("\\")) {
            throw new IllegalArgumentException("文件名包含非法字符");
        }

        String extension = getSafeSuffix(file).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("不支持的文件类型: " + extension);
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("不支持的MIME类型: " + contentType);
        }

        if (!validateMagicNumber(file, extension)) {
            throw new IllegalArgumentException("文件内容与扩展名不匹配");
        }
    }

    private static boolean validateMagicNumber(MultipartFile file, String extension) throws IOException {
        byte[] header = new byte[12];
        try (InputStream is = file.getInputStream()) {
            int read = is.read(header);
            if (read < 4) {
                return false;
            }
        }

        switch (extension.toLowerCase()) {
            case "jpg":
            case "jpeg":
                return arrayStartsWith(header, JPEG_MAGIC);
            case "png":
                return arrayStartsWith(header, PNG_MAGIC);
            case "gif":
                return arrayStartsWith(header, GIF_MAGIC_87) || arrayStartsWith(header, GIF_MAGIC_89);
            case "bmp":
                return arrayStartsWith(header, BMP_MAGIC);
            case "webp":
                if (!arrayStartsWith(header, WEBP_MAGIC_PREFIX)) {
                    return false;
                }
                byte[] webpSuffix = Arrays.copyOfRange(header, 8, 12);
                return arrayStartsWith(webpSuffix, WEBP_MAGIC_SUFFIX);
            default:
                return false;
        }
    }

    private static boolean arrayStartsWith(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    public static String getSafeSuffix(MultipartFile fileupload) {
        String originalFilename = fileupload.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        int lastDotIndex = originalFilename.lastIndexOf(".");
        if (lastDotIndex == -1 || lastDotIndex == originalFilename.length() - 1) {
            throw new IllegalArgumentException("文件名无效，缺少扩展名");
        }

        String suffix = originalFilename.substring(lastDotIndex + 1);
        return suffix.toLowerCase().replaceAll("[^a-zA-Z0-9]", "");
    }

}
