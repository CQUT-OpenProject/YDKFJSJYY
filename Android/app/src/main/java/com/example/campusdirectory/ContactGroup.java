package com.example.campusdirectory;

enum ContactGroup {
    CLASSMATES(R.string.group_classmates),
    COMMITTEE(R.string.group_committee),
    LECTURERS(R.string.group_lecturers),
    ADVISORS(R.string.group_advisors),
    ACADEMICS(R.string.group_academics),
    LIBRARY(R.string.group_library),
    CLINIC(R.string.group_clinic);

    final int label;

    ContactGroup(int label) {
        this.label = label;
    }
}
