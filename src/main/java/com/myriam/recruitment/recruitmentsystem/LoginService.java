package com.myriam.recruitment.recruitmentsystem;

public class LoginService {
    private final RecruitmentSystem system;

    public LoginService(RecruitmentSystem system) {
        this.system = system;
    }

    /** Console wrapper around RecruitmentSystem.login, which holds the actual authentication logic. */
    public User login(String email, String password) {
        User user = system.login(email, password);
        System.out.println(user != null ? "✅ Login successful." : "❌ Invalid credentials.");
        return user;
    }
}
