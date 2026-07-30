package com.aijobhunter.documentplatform.infrastructure.crypto;

import com.aijobhunter.documentplatform.application.port.EncryptionPort;
import java.io.InputStream;
import org.springframework.stereotype.Component;

@Component
public class NoOpEncryptionPort implements EncryptionPort {

    @Override
    public boolean enabled() {
        return false;
    }

    @Override
    public TransformResult transformOutbound(InputStream plain) {
        return new TransformResult(plain, false);
    }

    @Override
    public TransformResult transformInbound(InputStream maybeCipher) {
        return new TransformResult(maybeCipher, false);
    }
}
