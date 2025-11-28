package org.mayureshpatel.imagefilenamerefactorutil;

import lombok.extern.slf4j.Slf4j;
import org.mayureshpatel.imagefilenamerefactorutil.model.MediaFile;
import org.mayureshpatel.imagefilenamerefactorutil.model.MediaFileWithMetadata;
import org.mayureshpatel.imagefilenamerefactorutil.model.MetadataSnapshot;
import org.mayureshpatel.imagefilenamerefactorutil.service.ScanAndExtractMetadataService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

@SpringBootApplication
@Slf4j
public class ImageFilenameRefactorUtilApplication implements CommandLineRunner {

    private final ScanAndExtractMetadataService scanAndExtractMetadataService;

    public ImageFilenameRefactorUtilApplication(ScanAndExtractMetadataService scanAndExtractMetadataService) {
        this.scanAndExtractMetadataService = scanAndExtractMetadataService;
    }

    public static void main(String[] args) {
        SpringApplication.run(ImageFilenameRefactorUtilApplication.class, args);
    }

    @Override
    public void run(String... args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String rootArg = args[0];
        boolean recursive = Arrays.asList(args).contains("--recursive");

        Path root = Paths.get(rootArg);

        log.info("Scanning {} (recursive={})", root.toAbsolutePath(), recursive);

        List<MediaFileWithMetadata> results = this.scanAndExtractMetadataService.scan(root, recursive);

        if (results.isEmpty()) {
            log.info("No media files found.");
            return;
        }

        for (MediaFileWithMetadata item : results) {
            MediaFile mediaFile = item.getMediaFile();
            MetadataSnapshot metadataSnapshot = item.getMetadata();

            log.info("""
                    File: {}
                        type:        {}
                        takenAt:     {}
                        width:       {}
                        height:      {}
                        cameraModel: {}
                    """,
                    mediaFile.getPath(),
                    mediaFile.getMediaType(),
                    metadataSnapshot.getTakenAt(),
                    metadataSnapshot.getWidth(),
                    metadataSnapshot.getHeight(),
                    metadataSnapshot.getCameraModel()
            );
        }
    }

    private void printUsage() {
        System.out.println("""
                Usage:
                    java -jar image-filename-refactor-util.jar <path> [--recursive]
                
                Examples:
                    java -jar image-filename-refactor-util.jar /home/user/Pictures
                    java -jar image-filename-refactor-util.jar /home/user/Pictures --recursive
                """);
    }
}
