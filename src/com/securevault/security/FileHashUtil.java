
package com.securevault.security;

import java.io.FileInputStream;
import java.security.MessageDigest;
import java.util.HexFormat;

public class FileHashUtil {

    public static String calculateHash(String filePath)
            throws Exception {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        try (FileInputStream input =
                     new FileInputStream(filePath)) {

            byte[] buffer = new byte[8192];

            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        return HexFormat.of().formatHex(digest.digest());
    }
}

