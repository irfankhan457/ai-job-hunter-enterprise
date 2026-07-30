package com.aijobhunter.documentplatform.application.port;

import java.io.InputStream;

public interface EncryptionPort {

    boolean enabled();

    /** Pass-through or encrypt stream; returns possibly wrapped stream + flag. */
    TransformResult transformOutbound(InputStream plain);

    TransformResult transformInbound(InputStream maybeCipher);

    record TransformResult(InputStream stream, boolean transformed) {
    }
}
