package org.mayureshpatel.imagefilenamerefactorutil;

import lombok.extern.slf4j.Slf4j;
import org.mayureshpatel.imagefilenamerefactorutil.adapters.cli.CliRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Slf4j
public class ImageFilenameRefactorUtilApplication implements CommandLineRunner {
    private final CliRunner cliRunner;

    @Autowired
    public ImageFilenameRefactorUtilApplication(CliRunner cliRunner) {
        this.cliRunner = cliRunner;
    }

    public static void main(String[] args) {
        SpringApplication.run(ImageFilenameRefactorUtilApplication.class, args);
    }

    @Override
    public void run(String... args) {
        this.cliRunner.run(args);
    }
}
