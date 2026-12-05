package com.myriam.recruitment.recruitmentsystem;

public class UserFactory {
    public static User createUser(String type, String name, String email, String password, String extra) {
        if (!Validator.isValidName(name)) {
            throw new IllegalArgumentException("Name must not be empty.");
        }
        if (!Validator.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
        return switch (type.toLowerCase()) {
            case "candidate" -> {
                if (!Validator.isValidPosition(extra)) {
                    throw new IllegalArgumentException("Position must be at least 3 characters.");
                }
                yield new Candidate(name.trim(), email.trim(), password, extra.trim());
            }
            case "recruiter" -> new Recruiter(name.trim(), email.trim(), password, extra.trim());
            default -> throw new IllegalArgumentException("Invalid user type.");
        };
    }
}
