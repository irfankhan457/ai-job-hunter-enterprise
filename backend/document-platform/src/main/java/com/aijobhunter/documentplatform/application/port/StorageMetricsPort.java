package com.aijobhunter.documentplatform.application.port;

import com.aijobhunter.documentplatform.domain.model.StorageProviderType;
import java.util.Map;

public interface StorageMetricsPort {

    void recordUpload(StorageProviderType provider, long bytes, boolean success);

    void recordDownload(StorageProviderType provider, long bytes);

    void recordDelete(StorageProviderType provider);

    long counter(String name);

    Map<String, Long> snapshot();
}
