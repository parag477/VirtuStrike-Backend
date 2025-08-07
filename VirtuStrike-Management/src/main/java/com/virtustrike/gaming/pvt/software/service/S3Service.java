package com.virtustrike.gaming.pvt.software.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.core.sync.RequestBody;

@Service
public class S3Service {

	private final S3Client s3Client;

	@Value("${aws.s3.bucket}")
	private String bucketName;

	@Value("${aws.region}")
	private String awsRegion;

	@Value("${aws.s3.video-path}")
	private String videoPath;

	@Value("${aws.s3.image-path}")
	private String imagePath;

	@Value("${aws.s3.max-file-size}")
	private String maxFileSize;

	public S3Service(S3Client s3Client) {
		this.s3Client = s3Client;
	}

	public long getFileMaxSize() {
		try {
			String size = maxFileSize.toUpperCase().trim();
			if (size.endsWith("MB")) {
				return Long.parseLong(size.replace("MB", "").trim()) * 1024 * 1024;
			} else if (size.endsWith("KB")) {
				return Long.parseLong(size.replace("KB", "").trim()) * 1024;
			} else if (size.endsWith("GB")) {
				return Long.parseLong(size.replace("GB", "").trim()) * 1024 * 1024 * 1024;
			} else {
				return Long.parseLong(size); // bytes
			}
		} catch (Exception e) {
			throw new RuntimeException("Invalid max file size format in application.yml: " + maxFileSize);
		}
	}

	public String uploadFile(MultipartFile multipartFile, boolean isImage) throws Exception {
		String folderPath = isImage ? imagePath : videoPath;
		String key = folderPath + System.currentTimeMillis() + "_" + multipartFile.getOriginalFilename();

		PutObjectRequest putObjectRequest = PutObjectRequest.builder().bucket(bucketName).key(key)
				.contentType(multipartFile.getContentType()).build();

		s3Client.putObject(putObjectRequest, RequestBody.fromBytes(multipartFile.getBytes()));

		return getFileUrl(key);
	}

	public String getFileUrl(String key) {
		return "https://" + bucketName + ".s3." + awsRegion + ".amazonaws.com/" + key;
	}
}