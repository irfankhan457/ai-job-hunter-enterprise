package com.aijobhunter.documentplatform.application.port;

import java.io.InputStream;

public interface ChecksumPort {

    String sha256Hex(InputStream content);
}
