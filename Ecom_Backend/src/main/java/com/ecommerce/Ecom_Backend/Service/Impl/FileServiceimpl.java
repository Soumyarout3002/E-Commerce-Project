package com.ecommerce.Ecom_Backend.Service.Impl;

import com.ecommerce.Ecom_Backend.Service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceimpl implements FileService {

    @Override
    public String uploadImage(String path, MultipartFile file) throws IOException {
        String originalFileName= file.getOriginalFilename();

        String fileId=UUID.randomUUID().toString();

        String fileName=fileId.concat(originalFileName.substring(originalFileName.lastIndexOf('.')));
        String filePath=path + File.separator + fileName;

        File folder=new File(path);
        if(!folder.exists())
            folder.mkdir();

        Files.copy(file.getInputStream(), Paths.get(filePath));
        return fileName;
    }
}
