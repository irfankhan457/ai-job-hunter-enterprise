package com.aijobhunter.documentplatform.infrastructure.metrics;

import com.aijobhunter.documentplatform.application.port.StorageMetricsPort;
import com.aijobhunter.documentplatform.domain.model.StorageProviderType;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class InMemoryStorageMetrics implements StorageMetricsPort {

    private final ConcurrentHashMap<String, LongAdder> counters = new ConcurrentHashMap<>();

    @Override
    public void recordUpload(StorageProviderType provider, long bytes, boolean success) {
        increment("upload.count." + provider.name() + "." + success);
        counters.computeIfAbsent("upload.bytes." + provider.name(), k -> new LongAdder()).add(bytes);
    }

    @Override
    public void recordDownload(StorageProviderType provider, long bytes) {
        increment("download.count." + provider.name());
        counters.computeIfAbsent("download.bytes." + provider.name(), k -> new LongAdder()).add(bytes);
    }

    @Override
    public void recordDelete(StorageProviderType provider) {
        increment("delete.count." + provider.name());
    }

    @Override
    public long counter(String name) {
        LongAdder a = counters.get(name);
        return a == null ? 0L : a.sum();
    }

    @Override
    public Map<String, Long> snapshot() {
        return counters.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, e -> e.getValue().sum()));
    }

    private void increment(String name) {
        counters.computeIfAbsent(name, k -> new LongAdder()).increment();
    }
}
