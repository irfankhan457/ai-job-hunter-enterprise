package com.aijobhunter.resumeoptimizer.application.port;

import com.aijobhunter.resumeoptimizer.domain.model.ExportFormat;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizedResume;

public interface ResumeExportPort {

    String export(OptimizedResume resume, ExportFormat format);
}
