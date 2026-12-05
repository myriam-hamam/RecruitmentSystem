package com.myriam.recruitment.recruitmentsystem;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RecruitmentSystemTest {

    @TempDir
    Path tmp;

    private RecruitmentSystem freshSystem() {
        return RecruitmentSystem.loadFromFile(tmp.resolve("missing.dat").toString());
    }

    @Test
    void passwordIsHashedAndVerified() {
        String stored = PasswordHasher.hash("s3cret-pass");
        assertNotEquals("s3cret-pass", stored);
        assertTrue(PasswordHasher.verify("s3cret-pass", stored));
        assertFalse(PasswordHasher.verify("wrong-pass", stored));
    }

    @Test
    void samePasswordProducesDifferentHashes() {
        assertNotEquals(PasswordHasher.hash("same-password"), PasswordHasher.hash("same-password"));
    }

    @Test
    void emailValidationAcceptsNonComDomains() {
        assertTrue(Validator.isValidEmail("student@miu.edu.eg"));
        assertTrue(Validator.isValidEmail("hr@company.org"));
        assertFalse(Validator.isValidEmail("no-at-sign.com"));
        assertFalse(Validator.isValidEmail("user@nodot"));
        assertFalse(Validator.isValidEmail(null));
    }

    @Test
    void factoryCreatesCorrectTypesAndRejectsInvalidInput() {
        assertInstanceOf(Candidate.class,
                UserFactory.createUser("candidate", "Sara", "sara@miu.edu.eg", "password1", "Backend Intern"));
        assertInstanceOf(Recruiter.class,
                UserFactory.createUser("Recruiter", "Omar", "omar@company.org", "password1", "Acme"));
        assertThrows(IllegalArgumentException.class,
                () -> UserFactory.createUser("admin", "X", "x@y.com", "password1", "z"));
        assertThrows(IllegalArgumentException.class,
                () -> UserFactory.createUser("candidate", "X", "bad-email", "password1", "Dev"));
        assertThrows(IllegalArgumentException.class,
                () -> UserFactory.createUser("candidate", "X", "x@y.com", "short", "Dev"));
    }

    @Test
    void loginSucceedsOnlyWithCorrectPasswordAndIgnoresEmailCase() {
        RecruitmentSystem system = freshSystem();
        system.addUser(UserFactory.createUser("candidate", "Sara", "Sara@MIU.edu.eg", "password1", "Backend Intern"));

        assertNotNull(system.login("sara@miu.edu.eg", "password1"));
        assertNull(system.login("sara@miu.edu.eg", "wrong-password"));
        assertNull(system.login("nobody@miu.edu.eg", "password1"));
        assertNotNull(new LoginService(system).login("SARA@miu.edu.eg", "password1"));
    }

    @Test
    void dataSurvivesSaveAndLoad() throws Exception {
        Path file = tmp.resolve("data.dat");
        RecruitmentSystem system = freshSystem();
        system.addUser(UserFactory.createUser("recruiter", "Omar", "omar@company.org", "password1", "Acme"));
        system.saveToFile(file.toString());

        assertTrue(Files.size(file) > 0);
        RecruitmentSystem reloaded = RecruitmentSystem.loadFromFile(file.toString());
        assertNotNull(reloaded.login("omar@company.org", "password1"));
        assertFalse(new String(Files.readAllBytes(file)).contains("password1"));
    }
}
