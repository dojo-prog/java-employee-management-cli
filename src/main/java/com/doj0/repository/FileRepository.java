package com.doj0.repository;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

public class FileRepository {

    protected  void initalize(
        Path main,
        String fileHeader,
        String entityName
    ) {
        try {
            Files.createDirectories(main.getParent());

            if (Files.notExists(main)) {
                try (BufferedWriter writer = Files.newBufferedWriter(
                    main,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
                )) {
                    
                    writer.write(fileHeader);
                    writer.newLine();
    
                } 
            }

        } catch (IOException e) {
            throw new IllegalArgumentException(
                "Unable to intialize " +
                entityName + " file",
                e
            );
        }
    }

    protected void moveTempToMain(
        Path temp, 
        Path main
    ) throws IOException {
        try {
            Files.move(
                temp, 
                main, 
                StandardCopyOption.REPLACE_EXISTING, 
                StandardCopyOption.ATOMIC_MOVE
            );
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(
                temp, 
                main, 
                StandardCopyOption.REPLACE_EXISTING
            );
        }
    }
}
