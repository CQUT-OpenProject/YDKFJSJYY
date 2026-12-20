package com.example.campusdirectory;

import android.content.Context;
import android.os.Environment;
import android.os.StatFs;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Storage helper for Chapter 16.4 (File Manager) covering internal storage,
 * app-specific external storage, and best-effort public external storage.
 */
final class FileStorageHelper {
    enum StorageRoot {
        INTERNAL(R.string.storage_internal),
        EXTERNAL_PRIVATE(R.string.storage_external_private),
        EXTERNAL_PUBLIC(R.string.storage_external_public);

        final int label;

        StorageRoot(int label) {
            this.label = label;
        }
    }

    record StorageStats(long totalBytes, long availableBytes) {
        long usedBytes() {
            return Math.max(0, totalBytes - availableBytes);
        }
    }

    static final long MAX_TEXT_PREVIEW_BYTES = 256 * 1024L;

    private static final Set<String> TEXT_EXTENSIONS = Set.of(
            "txt", "xml", "json", "md", "csv", "log", "properties",
            "ini", "cfg", "conf", "html", "htm", "js", "java", "css", "yaml", "yml"
    );

    private static final Set<String> BINARY_DB_EXTENSIONS = Set.of(
            "db", "db-wal", "db-shm", "db-journal", "sqlite", "sqlite3"
    );

    private static final Set<String> PROTECTED_DATA_DIR_CHILDREN = Set.of(
            "databases", "shared_prefs", "code_cache", "lib", "no_backup"
    );

    private static final ThreadLocal<SimpleDateFormat> TIME_FORMAT =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()));

    private FileStorageHelper() {
    }

    static boolean isExternalMounted() {
        return Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
    }

    static boolean isExternalReadable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state)
                || Environment.MEDIA_MOUNTED_READ_ONLY.equals(state);
    }

    static File getStartDirectory(Context context, StorageRoot root) {
        return switch (root) {
            case INTERNAL -> context.getFilesDir();
            case EXTERNAL_PRIVATE -> isExternalReadable() ? context.getExternalFilesDir(null) : null;
            case EXTERNAL_PUBLIC -> isExternalReadable() ? Environment.getExternalStorageDirectory() : null;
        };
    }

    static File getBoundaryDirectory(Context context, StorageRoot root) {
        return switch (root) {
            case INTERNAL -> context.getDataDir();
            case EXTERNAL_PRIVATE -> isExternalReadable() ? context.getExternalFilesDir(null) : null;
            case EXTERNAL_PUBLIC -> isExternalReadable() ? Environment.getExternalStorageDirectory() : null;
        };
    }

    static boolean isWithinRoot(File candidate, File boundary) {
        if (candidate == null || boundary == null) {
            return false;
        }
        try {
            String candidatePath = candidate.getCanonicalPath();
            String boundaryPath = boundary.getCanonicalPath();
            return candidatePath.equals(boundaryPath)
                    || candidatePath.startsWith(boundaryPath + File.separator);
        } catch (IOException ignored) {
            return false;
        }
    }

    static boolean isSameFile(File a, File b) {
        if (a == null || b == null) {
            return false;
        }
        try {
            return a.getCanonicalPath().equals(b.getCanonicalPath());
        } catch (IOException ignored) {
            return a.getAbsolutePath().equals(b.getAbsolutePath());
        }
    }

    static StorageStats queryStats(File dir) {
        if (dir == null || !dir.exists()) {
            return null;
        }
        try {
            StatFs statFs = new StatFs(dir.getAbsolutePath());
            return new StorageStats(statFs.getTotalBytes(), statFs.getAvailableBytes());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    /**
     * Returns null when the directory cannot be listed (e.g. Scoped Storage / permission denied).
     */
    static List<FileItem> listDirectory(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return null;
        }
        File[] children = dir.listFiles();
        if (children == null) {
            return null;
        }
        List<FileItem> items = new ArrayList<>(children.length);
        for (File child : children) {
            boolean isDir = child.isDirectory();
            int childCount = -1;
            if (isDir) {
                File[] nested = child.listFiles();
                childCount = nested == null ? -1 : nested.length;
            }
            items.add(new FileItem(
                    child,
                    child.getName(),
                    isDir,
                    isDir ? 0 : child.length(),
                    child.lastModified(),
                    child.canRead(),
                    child.canWrite(),
                    childCount
            ));
        }
        items.sort((a, b) -> {
            if (a.directory() != b.directory()) {
                return a.directory() ? -1 : 1;
            }
            return a.name().compareToIgnoreCase(b.name());
        });
        return items;
    }

    static boolean isValidEntryName(String name) {
        if (name == null) {
            return false;
        }
        String trimmed = name.trim();
        return !trimmed.isEmpty()
                && !".".equals(trimmed)
                && !"..".equals(trimmed)
                && !trimmed.contains("/")
                && !trimmed.contains("\\")
                && !trimmed.contains("\0");
    }

    static boolean isProtectedSystemEntry(Context context, File file) {
        if (file == null) {
            return true;
        }
        File dataDir = context.getDataDir();
        if (isSameFile(file, dataDir) || isSameFile(file, context.getFilesDir())
                || isSameFile(file, context.getCacheDir())) {
            return true;
        }
        for (String protectedName : PROTECTED_DATA_DIR_CHILDREN) {
            File protectedDir = new File(dataDir, protectedName);
            if (isSameFile(file, protectedDir) || isWithinRoot(file, protectedDir)) {
                return true;
            }
        }
        String ext = extensionOf(file.getName());
        return BINARY_DB_EXTENSIONS.contains(ext);
    }

    static boolean isReadOnlyDirectoryForCreate(Context context, File dir) {
        if (dir == null || !dir.isDirectory() || !dir.canWrite()) {
            return true;
        }
        File dataDir = context.getDataDir();
        if (isSameFile(dir, dataDir)) {
            return true;
        }
        for (String protectedName : PROTECTED_DATA_DIR_CHILDREN) {
            if (isWithinRoot(dir, new File(dataDir, protectedName))) {
                return true;
            }
        }
        return false;
    }

    static boolean isTextFile(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }
        String ext = extensionOf(file.getName());
        if (BINARY_DB_EXTENSIONS.contains(ext)) {
            return false;
        }
        return TEXT_EXTENSIONS.contains(ext);
    }

    static boolean isTextEditable(File file) {
        return isTextFile(file) && file.length() <= MAX_TEXT_PREVIEW_BYTES;
    }

    static String readTextFile(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            long total = 0;
            while ((count = in.read(buffer)) != -1) {
                total += count;
                if (total > MAX_TEXT_PREVIEW_BYTES) {
                    throw new IOException("File exceeds preview size limit");
                }
                out.write(buffer, 0, count);
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    static void writeTextFile(File file, String content) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file, false)) {
            out.write((content == null ? "" : content).getBytes(StandardCharsets.UTF_8));
        }
    }

    static boolean createDirectory(File parent, String name) {
        File target = new File(parent, name);
        return !target.exists() && target.mkdir();
    }

    static boolean rename(File source, String newName) {
        File parent = source.getParentFile();
        if (parent == null) {
            return false;
        }
        File target = new File(parent, newName);
        if (target.exists()) {
            return false;
        }
        return source.renameTo(target);
    }

    static boolean deleteRecursively(File target) {
        if (target == null || !target.exists()) {
            return false;
        }
        if (target.isDirectory()) {
            File[] children = target.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (!deleteRecursively(child)) {
                        return false;
                    }
                }
            }
        }
        return target.delete();
    }

    static String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    static String formatSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format(Locale.getDefault(), "%.1f KB", kb);
        }
        double mb = kb / 1024.0;
        if (mb < 1024) {
            return String.format(Locale.getDefault(), "%.1f MB", mb);
        }
        double gb = mb / 1024.0;
        return String.format(Locale.getDefault(), "%.2f GB", gb);
    }

    static String formatTime(long millis) {
        if (millis <= 0) {
            return "-";
        }
        return TIME_FORMAT.get().format(new Date(millis));
    }
}
