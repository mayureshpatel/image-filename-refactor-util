package org.mayureshpatel.imagefilenamerefactorutil.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.nio.file.Path;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MediaFile {
    private Path path;
    private MediaType mediaType;
}
