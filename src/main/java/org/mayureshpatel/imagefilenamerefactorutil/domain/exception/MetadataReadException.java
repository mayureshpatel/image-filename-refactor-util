package org.mayureshpatel.imagefilenamerefactorutil.domain.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=true)
public class MetadataReadException extends RuntimeException {

    public MetadataReadException(String message) {
        super(message);
    }

    public MetadataReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
