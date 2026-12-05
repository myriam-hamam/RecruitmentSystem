package com.myriam.recruitment.recruitmentsystem;

import java.io.Serializable;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 2L;

    protected String name;
    protected String email;
    private final String passwordHash;

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.passwordHash = PasswordHasher.hash(password);
    }

    public String getName() { return name; }
    public String getEmail() { return email; }

    /** Checks a plain-text password against the stored salted hash; the password itself is never stored. */
    public boolean checkPassword(String password) {
        return PasswordHasher.verify(password, passwordHash);
    }

    public abstract String getDetails();
}
