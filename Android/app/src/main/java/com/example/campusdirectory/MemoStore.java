package com.example.campusdirectory;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Internal storage memo store demonstrating Context file access APIs (Chapter 16.3):
 * openFileOutput (MODE_PRIVATE), openFileInput, fileList, deleteFile, and getFilesDir.
 *
 * Each memo is stored as a UTF-8 plain text file named memo_&lt;timestamp&gt;.txt:
 * line 1 is the title; remaining lines are the body content.
 */
final class MemoStore {
    private static final String PREFIX = "memo_";
    private static final String SUFFIX = ".txt";

    private final Context context;

    MemoStore(Context context) {
        this.context = context.getApplicationContext();
    }

    void seedIfNeeded() {
        LoginPrefs prefs = new LoginPrefs(context);
        if (prefs.isMemoSeeded()) {
            return;
        }
        if (list().isEmpty()) {
            save(null,
                    context.getString(R.string.sample_memo_title),
                    context.getString(R.string.sample_memo_content));
        }
        prefs.markMemoSeeded();
    }

    List<Memo> list() {
        List<Memo> memos = new ArrayList<>();
        String[] files = context.fileList();
        if (files == null) {
            return memos;
        }
        for (String name : files) {
            if (!isMemoFileName(name)) {
                continue;
            }
            Memo memo = read(name);
            if (memo != null) {
                memos.add(memo);
            }
        }
        memos.sort(Comparator.comparingLong(Memo::lastModified).reversed());
        return memos;
    }

    Memo read(String fileName) {
        if (!isMemoFileName(fileName)) {
            return null;
        }
        File file = new File(context.getFilesDir(), fileName);
        if (!file.exists() || !file.isFile()) {
            return null;
        }
        try (FileInputStream in = context.openFileInput(fileName);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) != -1) {
                out.write(buffer, 0, count);
            }
            String raw = out.toString(StandardCharsets.UTF_8.name());
            int newline = raw.indexOf('\n');
            String title = newline >= 0 ? raw.substring(0, newline).trim() : raw.trim();
            String content = newline >= 0 ? raw.substring(newline + 1) : "";
            if (title.isEmpty()) {
                title = fileName;
            }
            return new Memo(fileName, title, content, file.lastModified(), file.length());
        } catch (IOException ignored) {
            return null;
        }
    }

    String save(String existingFileName, String title, String content) {
        String fileName = (existingFileName != null && isMemoFileName(existingFileName))
                ? existingFileName
                : generateFileName();
        String safeTitle = title == null ? "" : title.replace('\n', ' ').replace('\r', ' ').trim();
        String safeContent = content == null ? "" : content;
        String payload = safeTitle + "\n" + safeContent;

        try (FileOutputStream out = context.openFileOutput(fileName, Context.MODE_PRIVATE)) {
            out.write(payload.getBytes(StandardCharsets.UTF_8));
            return fileName;
        } catch (IOException ignored) {
            return null;
        }
    }

    boolean delete(String fileName) {
        if (!isMemoFileName(fileName)) {
            return false;
        }
        return context.deleteFile(fileName);
    }

    private String generateFileName() {
        long now = System.currentTimeMillis();
        String candidate = PREFIX + now + SUFFIX;
        int suffix = 1;
        while (new File(context.getFilesDir(), candidate).exists()) {
            candidate = PREFIX + now + "_" + suffix + SUFFIX;
            suffix++;
        }
        return candidate;
    }

    private static boolean isMemoFileName(String name) {
        return name != null
                && name.startsWith(PREFIX)
                && name.endsWith(SUFFIX)
                && !name.contains("/")
                && !name.contains("\\")
                && !name.contains("..");
    }
}
