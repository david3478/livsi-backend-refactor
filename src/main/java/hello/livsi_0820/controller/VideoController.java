package hello.livsi_0820.controller;

import hello.livsi_0820.global.ApiResponse;
import hello.livsi_0820.dto.request.VideoAnalyzeRequestDto;
import hello.livsi_0820.dto.request.VideoUpdateRequestDto;
import hello.livsi_0820.dto.response.JobAcceptedResponseDto;
import hello.livsi_0820.dto.response.JobStatusResponseDto;
import hello.livsi_0820.dto.response.VideoResponseDto;
import hello.livsi_0820.entity.Video;
import hello.livsi_0820.repository.JobRepository;
import hello.livsi_0820.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@Tag(name = "Video API", description = "영상 생성, 업로드 및 정보 관리를 위한 API")
@RestController
@RequestMapping("/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;
    private final JobRepository jobRepository;

    @PostMapping(value = "/video-analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "영상 생성 요청 접수")
    public ResponseEntity<ApiResponse<JobAcceptedResponseDto>> requestAnalyze(
            @RequestPart("videoFile") MultipartFile videoFile,
            @RequestPart("video") VideoAnalyzeRequestDto requestDto,
            @RequestParam String sigunguEnglish,
            @RequestParam String voicePack) throws IOException {

        Video videoInfo = requestDto.toEntity();

        String jobId = videoService.requestAnalysis(videoFile, videoInfo, sigunguEnglish, voicePack);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(new JobAcceptedResponseDto(jobId)));
    }

    @GetMapping("/video-analyze/status/{jobId}")
    @Operation(summary = "영상 생성 상태 확인")
    public ResponseEntity<ApiResponse<JobStatusResponseDto>> getAnalyzeStatus(@PathVariable String jobId) {
        return jobRepository.findById(jobId)
                .map(job -> ResponseEntity.ok(ApiResponse.success(JobStatusResponseDto.from(job))))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail("작업을 찾을 수 없습니다.")));
    }

    @GetMapping("/sido")
    @Operation(summary = "시/도 별 영상 조회", description = "특정 시/도에 해당하는 영상 목록을 조회합니다.")
    public ApiResponse<List<VideoResponseDto>> getVideosBySIdo(@RequestParam String sido) {
        List<VideoResponseDto> videos = videoService.findBySido(sido).stream()
                .map(VideoResponseDto::new)
                .toList();
        return ApiResponse.success(videos);
    }

    @GetMapping("/district")
    @Operation(summary = "시/군/구 별 영상 조회", description = "특정 시/군/구에 해당하는 영상 목록을 조회합니다.")
    public ApiResponse<List<VideoResponseDto>> getVideosBySigungu(@RequestParam String sigungu) {
        List<VideoResponseDto> videos = videoService.findBySigungu(sigungu).stream()
                .map(VideoResponseDto::new)
                .toList();
        return ApiResponse.success(videos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "특정 영상 조회 (ID)", description = "ID를 사용하여 특정 영상을 조회합니다.")
    public ResponseEntity<ApiResponse<VideoResponseDto>> getVideoById(@PathVariable Long id) {
        return videoService.findById(id)
                .map(video -> ResponseEntity.ok(ApiResponse.success(new VideoResponseDto(video))))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail("영상을 찾을 수 없습니다.")));
    }

    @PutMapping("/{id}")
    @Operation(summary = "영상 정보 수정", description = "ID를 사용하여 기존 영상의 정보를 수정합니다.")
    public ResponseEntity<ApiResponse<VideoResponseDto>> updateVideo(@PathVariable Long id,
                                                                      @RequestBody VideoUpdateRequestDto requestDto) {
        return videoService.updateVideo(id, requestDto.toEntity())
                .map(video -> ResponseEntity.ok(ApiResponse.success(new VideoResponseDto(video))))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail("영상을 찾을 수 없습니다.")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "영상 삭제", description = "ID를 사용하여 특정 영상을 삭제합니다.")
    public ResponseEntity<Void> deleteVideo(@PathVariable Long id) {
        videoService.deleteVideo(id);
        return ResponseEntity.noContent().build();
    }
}
