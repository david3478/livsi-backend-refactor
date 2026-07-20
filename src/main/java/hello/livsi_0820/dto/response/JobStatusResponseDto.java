package hello.livsi_0820.dto.response;

import hello.livsi_0820.entity.Job;
import hello.livsi_0820.status.JobStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class JobStatusResponseDto {

    private final String jobId;
    private final JobStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final String resultUrl;

    private JobStatusResponseDto(String jobId, JobStatus status, LocalDateTime createdAt,
                                  LocalDateTime updatedAt, String resultUrl) {
        this.jobId = jobId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resultUrl = resultUrl;
    }

    public static JobStatusResponseDto from(Job job) {
        String resultUrl = job.getStatus() == JobStatus.COMPLETED ? job.getResultUrl() : null;
        return new JobStatusResponseDto(job.getJobId(), job.getStatus(), job.getCreatedAt(), job.getUpdatedAt(), resultUrl);
    }
}
