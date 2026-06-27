package com.example.doanandroid;

public class User {
    public Object fullName;
    public Object email;
    public Object phone;
    public Object username;
    public Object password;

    // Required empty constructor for Firebase
    public User() {
    }

    public User(String fullName, String email, String phone, String username, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.password = password;
    }

    public String getFullName() {
        return fullName != null ? String.valueOf(fullName) : "";
    }

    public String getEmail() {
        return email != null ? String.valueOf(email) : "";
    }

    public String getPhone() {
        return phone != null ? String.valueOf(phone) : "";
    }

    public String getUsername() {
        return username != null ? String.valueOf(username) : "";
    }

    public String getPassword() {
        return password != null ? String.valueOf(password) : "";
    }
}
