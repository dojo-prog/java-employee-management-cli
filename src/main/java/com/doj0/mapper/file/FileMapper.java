package com.doj0.mapper.file;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import com.doj0.mapper.input.InputMapper;

public class FileMapper extends InputMapper {

    protected String[] returnColumns(String csvRow, int colCount) {
        if (csvRow.length() == 0) {
            throw new IllegalArgumentException(
                "CSV row cannot be empty"
            );
        }

        String[] cols = csvRow.split(",", -1);

        if (cols.length != colCount) {
            throw new IllegalArgumentException(
                "Invalid csv row column count"
            );
        }

        return cols;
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

    protected String resolveBlank(String value) {
        return value.isBlank() 
            ? null
            : value;
    }

    protected String resolveNull(Object value) {
        return value == null 
            ? ""
            : value.toString();
    }
}
