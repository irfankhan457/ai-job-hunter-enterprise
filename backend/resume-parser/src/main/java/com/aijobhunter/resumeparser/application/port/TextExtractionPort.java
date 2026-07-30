package com.aijobhunter.resumeparser.application.port;

import java.io.InputStream;

public interface TextExtractionPort {

    boolean supports(String contentType, String extension);

    String extract(InputStream content, String contentType) throws Exception;

    String adapterName();
}
