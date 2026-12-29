package com.max2idea.android.limbo.machine;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Exports and imports VM configuration files as a single ZIP archive,
 * with zip-slip path traversal protection on restore.
 */
public final class VmBackupManager {

    private static final int BUFFER_SIZE = 8192;

    private VmBackupManager() {
    }

    /**
     * Packages the given list of existing files into {@code targetZip}.
     *
     * @return number of files written into the archive.
     */
    public static int exportToZip(List<File> files, File targetZip) throws IOException {
        if (targetZip == null) {
            throw new IllegalArgumentException("targetZip must not be null");
        }
        File parent = targetZip.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        int count = 0;
        byte[] buffer = new byte[BUFFER_SIZE];
        try (ZipOutputStream zos = new ZipOutputStream(
                new BufferedOutputStream(new FileOutputStream(targetZip)))) {
            if (files != null) {
                for (File f : files) {
                    if (f == null || !f.isFile()) continue;
                    zos.putNextEntry(new ZipEntry(f.getName()));
                    try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(f))) {
                        int read;
                        while ((read = bis.read(buffer)) != -1) {
                            zos.write(buffer, 0, read);
                        }
                    }
                    zos.closeEntry();
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Extracts entries from {@code sourceZip} into {@code destDir}, rejecting
     * any entry that attempts path traversal outside {@code destDir}.
     *
     * @return number of files extracted.
     */
    public static int importFromZip(File sourceZip, File destDir) throws IOException {
        if (sourceZip == null || !sourceZip.isFile()) {
            throw new IllegalArgumentException("sourceZip must be an existing file");
        }
        if (destDir == null) {
            throw new IllegalArgumentException("destDir must not be null");
        }
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
        String destCanonical = destDir.getCanonicalPath() + File.separator;
        int count = 0;
        byte[] buffer = new byte[BUFFER_SIZE];
        try (ZipInputStream zis = new ZipInputStream(
                new BufferedInputStream(new FileInputStream(sourceZip)))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    zis.closeEntry();
                    continue;
                }
                File outFile = new File(destDir, entry.getName());
                if (!outFile.getCanonicalPath().startsWith(destCanonical)) {
                    throw new IOException("Blocked unsafe ZIP entry: " + entry.getName());
                }
                File parent = outFile.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(outFile))) {
                    int read;
                    while ((read = zis.read(buffer)) != -1) {
                        bos.write(buffer, 0, read);
                    }
                }
                zis.closeEntry();
                count++;
            }
        }
        return count;
    }
}
