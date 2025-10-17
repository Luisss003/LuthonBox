package com.luthonbox.LuthonBox.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class FileStorageService {

    //Read filepath for temp storage of malware sample
    private final Path storageLocation = Paths.get("/tmp/luthonbox/samples");
    
    public FileStorageService() throws IOException {
        // Create storage directory if it doesn't exist
        Files.createDirectories(storageLocation);
    }
    
    /**
     * Saves uploaded file to disk and returns the file path
     */
    public String storeFile(MultipartFile file, String hash) throws IOException {
        // Get original filename
        String originalFilename = file.getOriginalFilename();
        
        // Create unique filename: hash_originalname.exe
        String storedFilename = hash + "_" + originalFilename;
        Path targetLocation = storageLocation.resolve(storedFilename);
        
        // Copy file to storage location
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        return targetLocation.toString();
    }
    
    /**
     * Calculates SHA256 hash of uploaded file
     */
    public String calculateHash(MultipartFile file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] fileBytes = file.getBytes();
        byte[] hashBytes = digest.digest(fileBytes);
        
        // Convert to hex string
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        
        return hexString.toString();
    }
    
    /**
     * Retrieves file from disk
     */
    public Path loadFile(String filePath) {
        return Paths.get(filePath);
    }
    
    /**
     * Deletes file from disk
     */
    public void deleteFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        Files.deleteIfExists(path);
    }
}