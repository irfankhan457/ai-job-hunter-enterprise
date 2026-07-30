package com.aijobhunter.jobs.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.jobs.domain.JobPosting;
import com.aijobhunter.jobs.domain.JobSource;
import com.aijobhunter.jobs.domain.JobSourceType;
import com.aijobhunter.jobs.ingestion.CsvJobParser;
import com.aijobhunter.jobs.ingestion.JobContentHasher;
import com.aijobhunter.jobs.ingestion.JsonFeedFetcher;
import com.aijobhunter.jobs.ingestion.JsonJobParser;
import com.aijobhunter.jobs.ingestion.ManualJobParser;
import com.aijobhunter.jobs.ingestion.NormalizedJob;
import com.aijobhunter.jobs.ingestion.RssFeedFetcher;
import com.aijobhunter.jobs.repo.JobPostingRepository;
import com.aijobhunter.jobs.repo.JobSourceRepository;
import com.aijobhunter.jobs.web.dto.JobDtos.CreateJobRequest;
import com.aijobhunter.jobs.web.dto.JobDtos.CreateSourceRequest;
import com.aijobhunter.jobs.web.dto.JobDtos.ImportPayloadRequest;
import com.aijobhunter.jobs.web.dto.JobDtos.ImportResultResponse;
import com.aijobhunter.jobs.web.dto.JobDtos.JobResponse;
import com.aijobhunter.jobs.web.dto.JobDtos.SourceResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobIngestionService {

    private final JobSourceRepository sourceRepository;
    private final JobPostingRepository postingRepository;
    private final ObjectMapper objectMapper;

    public JobIngestionService(
            JobSourceRepository sourceRepository,
            JobPostingRepository postingRepository,
            ObjectMapper objectMapper) {
        this.sourceRepository = sourceRepository;
        this.postingRepository = postingRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<SourceResponse> listSources(UserPrincipal principal) {
        return sourceRepository
                .findByTenantIdAndDeletedAtIsNullOrderByCreatedAtDesc(principal.getTenantId())
                .stream()
                .map(SourceResponse::from)
                .toList();
    }

    @Transactional
    public SourceResponse createSource(UserPrincipal principal, CreateSourceRequest request) {
        JobSource source = new JobSource(
                UUID.randomUUID(),
                principal.getTenantId(),
                request.name().trim(),
                request.type(),
                request.configJson() == null ? "{}" : request.configJson());
        return SourceResponse.from(sourceRepository.save(source));
    }

    @Transactional
    public void deleteSource(UserPrincipal principal, UUID sourceId) {
        JobSource source = requireSource(principal, sourceId);
        source.softDelete();
    }

    @Transactional
    public ImportResultResponse syncSource(UserPrincipal principal, UUID sourceId) {
        JobSource source = requireSource(principal, sourceId);
        try {
            List<NormalizedJob> jobs = fetchForSource(source);
            ImportResultResponse result = persistJobs(principal.getTenantId(), source.getId(), jobs);
            source.markSynced(result.created() + result.updated());
            return result;
        } catch (RuntimeException ex) {
            source.markError(ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    public JobResponse createManualJob(UserPrincipal principal, CreateJobRequest request) {
        ImportResultResponse result =
                persistJobs(principal.getTenantId(), null, ManualJobParser.singleton(request));
        if (result.created() + result.updated() == 0) {
            throw ApiException.conflict("Job already exists (duplicate content hash)");
        }
        return postingRepository
                .findByTenantIdAndContentHashAndDeletedAtIsNull(
                        principal.getTenantId(), JobContentHasher.hash(ManualJobParser.fromRequest(request)))
                .map(JobResponse::from)
                .orElseThrow(() -> ApiException.notFound("Created job not found"));
    }

    @Transactional
    public ImportResultResponse importPayload(UserPrincipal principal, ImportPayloadRequest request) {
        List<NormalizedJob> jobs = switch (request.format().toLowerCase()) {
            case "csv" -> CsvJobParser.parse(request.content());
            case "json" -> JsonJobParser.parse(request.content());
            default -> throw ApiException.badRequest("Unsupported format. Use csv or json");
        };
        UUID sourceId = request.sourceId();
        if (sourceId != null) {
            requireSource(principal, sourceId);
        }
        return persistJobs(principal.getTenantId(), sourceId, jobs);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> search(
            UserPrincipal principal, String q, Boolean remote, String location, Pageable pageable) {
        return postingRepository
                .search(principal.getTenantId(), emptyToNull(q), remote, emptyToNull(location), pageable)
                .map(JobResponse::from);
    }

    @Transactional(readOnly = true)
    public JobResponse get(UserPrincipal principal, UUID jobId) {
        return JobResponse.from(requireJob(principal.getTenantId(), jobId));
    }

    @Transactional(readOnly = true)
    public JobPosting requireJob(UUID tenantId, UUID jobId) {
        return postingRepository
                .findByIdAndTenantIdAndDeletedAtIsNull(jobId, tenantId)
                .orElseThrow(() -> ApiException.notFound("Job not found"));
    }

    @Transactional(readOnly = true)
    public List<JobPosting> listActiveJobs(UUID tenantId) {
        return postingRepository.findByTenantIdAndActiveTrueAndDeletedAtIsNull(tenantId);
    }

    private ImportResultResponse persistJobs(UUID tenantId, UUID sourceId, List<NormalizedJob> jobs) {
        int created = 0;
        int updated = 0;
        int skipped = 0;
        for (NormalizedJob normalized : jobs) {
            String hash = JobContentHasher.hash(normalized);
            JobPosting existingByHash = postingRepository
                    .findByTenantIdAndContentHashAndDeletedAtIsNull(tenantId, hash)
                    .orElse(null);
            if (existingByHash != null) {
                skipped++;
                continue;
            }

            JobPosting candidate = new JobPosting(
                    UUID.randomUUID(),
                    tenantId,
                    sourceId,
                    normalized.externalId(),
                    normalized.title(),
                    normalized.company(),
                    normalized.location(),
                    normalized.remoteAllowed(),
                    normalized.seniority(),
                    normalized.employmentType(),
                    normalized.salaryMin(),
                    normalized.salaryMax(),
                    normalized.salaryCurrency(),
                    normalized.description(),
                    normalized.applyUrl(),
                    normalized.skillsText(),
                    hash,
                    normalized.postedAt(),
                    normalized.rawPayload());

            if (normalized.externalId() != null && !normalized.externalId().isBlank()) {
                var existingExternal = postingRepository.findByTenantIdAndExternalIdAndDeletedAtIsNull(
                        tenantId, normalized.externalId());
                if (existingExternal.isPresent()) {
                    JobPosting existing = existingExternal.get();
                    existing.updateFrom(candidate);
                    postingRepository.save(existing);
                    updated++;
                    continue;
                }
            }

            postingRepository.save(candidate);
            created++;
        }
        return new ImportResultResponse(created, updated, skipped, created + updated + skipped);
    }

    private List<NormalizedJob> fetchForSource(JobSource source) {
        return switch (source.getType()) {
            case MANUAL, CSV_UPLOAD, JSON_UPLOAD ->
                    throw ApiException.badRequest("Sync is only supported for RSS_FEED and JSON_FEED sources");
            case RSS_FEED -> RssFeedFetcher.fetch(requireUrl(source));
            case JSON_FEED -> JsonFeedFetcher.fetch(requireUrl(source));
        };
    }

    private String requireUrl(JobSource source) {
        try {
            JsonNode node = objectMapper.readTree(source.getConfigJson());
            String url = node.path("url").asText(null);
            if (url == null || url.isBlank()) {
                throw ApiException.badRequest("Source config must include a non-empty 'url' field");
            }
            return url;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.badRequest("Invalid source config JSON");
        }
    }

    private JobSource requireSource(UserPrincipal principal, UUID sourceId) {
        return sourceRepository
                .findByIdAndTenantIdAndDeletedAtIsNull(sourceId, principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Job source not found"));
    }

    private static String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
