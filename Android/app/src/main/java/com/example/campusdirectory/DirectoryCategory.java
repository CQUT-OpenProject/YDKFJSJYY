package com.example.campusdirectory;

enum DirectoryCategory {
    ALL(R.string.category_all),
    CLASS(R.string.category_class),
    TEACHING(R.string.category_teaching),
    SERVICE(R.string.category_service),
    TOOLS(R.string.category_tools);

    final int label;

    DirectoryCategory(int label) {
        this.label = label;
    }
}
