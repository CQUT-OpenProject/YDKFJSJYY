package com.example.campusdirectory;

import java.io.File;

record FileItem(File file, String name, boolean directory, long sizeBytes,
                long lastModified, boolean readable, boolean writable, int childCount) {
}
