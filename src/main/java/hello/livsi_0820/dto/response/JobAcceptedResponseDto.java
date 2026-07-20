package hello.livsi_0820.dto.response;

import lombok.Getter;

@Getter
public class JobAcceptedResponseDto {
    private final String jobId;

    public JobAcceptedResponseDto(String jobId) {
        this.jobId = jobId;
    }
}
