package com.example.campusdirectory;

record UserAccount(long id, String username, String password, String role,
                   String phone, String email, long createdAt) {
}
