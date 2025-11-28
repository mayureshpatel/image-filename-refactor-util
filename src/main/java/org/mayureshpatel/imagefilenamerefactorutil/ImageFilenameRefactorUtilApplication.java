package org.mayureshpatel.imagefilenamerefactorutil;

import lombok.extern.slf4j.Slf4j;
import org.mayureshpatel.imagefilenamerefactorutil.application.inspect.InspectSingleFileService;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFile;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFileWithMetadata;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MetadataSnapshot;
import org.mayureshpatel.imagefilenamerefactorutil.application.scan.ScanAndExtractMetadataService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@SpringBootApplication
@Slf4j
public class ImageFilenameRefactorUtilApplication implements CommandLineRunner {

    private final ScanAndExtractMetadataService scanAndExtractMetadataService;
    private final InspectSingleFileService inspectSingleFileService;

    public ImageFilenameRefactorUtilApplication(ScanAndExtractMetadataService scanAndExtractMetadataService,
                                                InspectSingleFileService inspectSingleFileService) {
        this.scanAndExtractMetadataService = scanAndExtractMetadataService;
        this.inspectSingleFileService = inspectSingleFileService;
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

        String command = args[0];
        try {
            switch (command) {
                case "scan" -> handleScanCommand(Arrays.copyOfRange(args, 1, args.length));
                case "inspect" -> handleInspectCommand(Arrays.copyOfRange(args, 1, args.length));
                default -> {
                    System.out.println("Unknown command: " + command);
                    printUsage();
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error", e);
            System.out.println("Unexpected error: " + e.getMessage());
        }
    }

    private void handleScanCommand(String[] args) {
        if (args.length == 0) {
            System.out.println("scan: missing <path> argument");
            printUsage();
            return;
        }

        String rootArg = args[0];
        boolean recursive = Arrays.asList(args).contains("--recursive");
        Path root = Paths.get(rootArg);

        log.info("Scanning {} (recursive={})", root.toAbsolutePath(), recursive);

        List<MediaFileWithMetadata> results = this.scanAndExtractMetadataService.scan(root, recursive);

        if (results.isEmpty()) {
            System.out.println("No media files found.");
            return;
        }

        for (MediaFileWithMetadata result : results) {
            MediaFile mediaFile = result.getMediaFile();
            MetadataSnapshot metadataSnapshot = result.getMetadata();

            System.out.printf("""
                            File: %s
                              type     : %s
                              takenAt  : %s
                              size     : %s x %s
                              camera   : %s
                            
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

    private void handleInspectCommand(String[] args) {
        if (args.length == 0) {
            System.out.println("inspect: missing <file> argument");
            printUsage();
            return;
        }

        String fileArg = args[0];
        Path path = Paths.get(fileArg);

        MediaFileWithMetadata result = this.inspectSingleFileService.inspect(path);
        MediaFile file = result.getMediaFile();
        MetadataSnapshot meta = result.getMetadata();

        // Compute best guess date
        Instant bestDate = null;
        String bestDateSource = null;

        if (meta.getTakenAt() != null) {
            bestDate = meta.getTakenAt();
            bestDateSource = "EXIF takenAt";
        } else if (meta.getFileCreationTime() != null) {
            bestDate = meta.getFileCreationTime();
            bestDateSource = "Filesystem creationTime";
        } else if (meta.getFileModifiedTime() != null) {
            bestDate = meta.getFileModifiedTime();
            bestDateSource = "Filesystem modifiedTime";
        }

        System.out.println("========================================");
        System.out.println(" METADATA INSPECTION");
        System.out.println("========================================");
        System.out.println("File      : " + file.getPath().toAbsolutePath());
        System.out.println("Type      : " + file.getMediaType());
        System.out.println("----------------------------------------");
        System.out.println("Normalized fields (our MetadataSnapshot):");
        System.out.println("  takenAt (EXIF)      : " + meta.getTakenAt());
        System.out.println("  fileCreationTime    : " + meta.getFileCreationTime());
        System.out.println("  fileModifiedTime    : " + meta.getFileModifiedTime());
        System.out.println("  width               : " + meta.getWidth());
        System.out.println("  height              : " + meta.getHeight());
        System.out.println("  cameraModel         : " + meta.getCameraModel());
        System.out.println("----------------------------------------");
        System.out.println("Best-guess date for rename:");
        if (bestDate == null) {
            System.out.println("  (none – no EXIF or filesystem dates available)");
        } else {
            System.out.println("  value  : " + bestDate);
            System.out.println("  source : " + bestDateSource);
        }
        System.out.println("----------------------------------------");

        // Date/time-ish raw tags
        System.out.println("Raw tags (date/time-related):");
        var dateTags = meta.getRawTags().entrySet().stream()
                .filter(e -> {
                    String k = e.getKey().toLowerCase();
                    String v = e.getValue() == null ? "" : e.getValue().toLowerCase();
                    return k.contains("date") || k.contains("time") ||
                            v.contains("date") || v.contains("time");
                })
                .sorted(Map.Entry.comparingByKey())
                .toList();

        if (dateTags.isEmpty()) {
            System.out.println("  (no obvious date/time-like tags)");
        } else {
            dateTags.forEach(entry -> {
                System.out.printf("  %-45s = %s%n", entry.getKey(), entry.getValue());
            });
        }

        System.out.println("----------------------------------------");
        System.out.println("All raw tags (from metadata-extractor):");
        meta.getRawTags().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    System.out.printf("  %-45s = %s%n", entry.getKey(), entry.getValue());
                });

        System.out.println("========================================");
        System.out.println(" End of inspection");
        System.out.println("========================================");
    }

    private void printUsage() {
        System.out.println("""
                Usage:
                  java -jar image-filename-refactor-util.jar scan <path> [--recursive]
                  java -jar image-filename-refactor-util.jar inspect <file>
                
                Commands:
                  scan      Scan a directory for image files (JPEG, PNG, HEIC, WebP)
                            and print a summary of key metadata.
                
                  inspect   Inspect a single image file and print all known metadata
                            (normalized fields + all raw tags).
                
                Examples:
                  java -jar image-filename-refactor-util.jar scan C:\\Photos --recursive
                  java -jar image-filename-refactor-util.jar inspect C:\\Photos\\IMG_1234.HEIC
                """);
    }
}
