package com.example.campusdirectory;

enum ContactGroup {
    CLASSMATES(R.string.group_classmates, R.drawable.ic_classmates, DirectoryCategory.CLASS),
    COMMITTEE(R.string.group_committee, R.drawable.ic_committee, DirectoryCategory.CLASS),
    LECTURERS(R.string.group_lecturers, R.drawable.ic_lecturers, DirectoryCategory.TEACHING),
    ADVISORS(R.string.group_advisors, R.drawable.ic_advisors, DirectoryCategory.TEACHING),
    ACADEMICS(R.string.group_academics, R.drawable.ic_academics, DirectoryCategory.TEACHING),
    LIBRARY(R.string.group_library, R.drawable.ic_library, DirectoryCategory.SERVICE),
    CLINIC(R.string.group_clinic, R.drawable.ic_clinic, DirectoryCategory.SERVICE);

    final int label;
    final int icon;
    final DirectoryCategory category;

    ContactGroup(int label, int icon, DirectoryCategory category) {
        this.label = label;
        this.icon = icon;
        this.category = category;
    }
}
