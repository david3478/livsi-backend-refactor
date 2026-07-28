package hello.livsi_0820.service;


import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.genai.Client;
import com.google.genai.types.*;
import hello.livsi_0820.entity.*;
import hello.livsi_0820.entity.Video;
import hello.livsi_0820.mascot.model.SceneData;
import hello.livsi_0820.mascot.service.VideoGenerationService;
import hello.livsi_0820.repository.JobRepository;
import hello.livsi_0820.repository.MemberRepository;
import hello.livsi_0820.repository.StoreRepository;
import hello.livsi_0820.repository.VideoRepository;
import hello.livsi_0820.response.VideoResult;
import hello.livsi_0820.status.JobStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Slf4j
@Component
@RequiredArgsConstructor
public class VideoTaskWorker {

    private final JobRepository jobRepository;
    private final VideoRepository videoRepository;
    private final MemberRepository memberRepository;
    private final StoreRepository storeRepository;
    private final RegionService regionService;
    private final AmazonS3 amazonS3;
    private final RestTemplate restTemplate;
    private final ShortsMaker shortsMaker;
    private final VideoGenerationService videoGenerationService;
    private final ObjectMapper objectMapper;

    @Value("${gemini.key}")
    private String GEMINI_API_KEY;

    @Value("${gemini.requestText}")
    private String requestText;

    @Value("${gemini.model}")
    private String geminiModel;

    @Value("${aws.s3.bucket}")
    private String bucketName;
    @Async("videoProcessingExecutor")
    @Transactional
    public void analyze(String jobId, File tempFile,  Video videoInfo,String sigunguEnglish, String voicePack) {
        File jobDir = null;
        try {
            log.info("Job ID [{}] - 실제 비동기 작업 시작...", jobId);
            jobDir = new File("temp_jobs", jobId);
            jobDir.mkdirs();
            // 1. Gemini 서버에 임시 업로드
            Client client = Client.builder().apiKey(GEMINI_API_KEY).build();
            String fileId = uploadFile(tempFile, client);

            Content content = Content.fromParts(
                            Part.fromUri(fileId, "video/mp4"),
                            Part.fromText(requestText));

            // 1. 배열 안에 들어갈 Scene 객체의 스키마를 먼저 정의합니다.
            Schema sceneSchema = Schema.builder()
                    .type(Type.Known.OBJECT)
                    .properties(ImmutableMap.of(
                            "sceneNumber", Schema.builder().type(Type.Known.INTEGER).description("1부터 시작하는 장면 번호").build(),
                            // description을 추가하면 모델이 형식을 더 잘 이해합니다.
                            "originalTimestamp", Schema.builder().type(Type.Known.STRING).description("예: 00:00~00:05").build(),
                            "content", Schema.builder().type(Type.Known.STRING).description("쇼츠 내레이션 또는 자막").build()
                    ))
                    .required(ImmutableList.of("sceneNumber", "originalTimestamp", "content"))
                    .build();

// 2. 최상위 Root 스키마를 정의하고, 위에서 만든 sceneSchema를 배열의 items로 넣습니다.
            Schema rootSchema = Schema.builder()
                    .type(Type.Known.OBJECT)
                    .properties(ImmutableMap.of(
                            "concept", Schema.builder().type(Type.Known.STRING).build(),
                            "scenes", Schema.builder().type(Type.Known.ARRAY).items(sceneSchema).build()
                    ))
                    .required(ImmutableList.of("concept", "scenes"))
                    .build();

            GenerateContentConfig config =
                    GenerateContentConfig.builder()
                            .responseMimeType("application/json")
                            .candidateCount(1)
                            .responseJsonSchema(rootSchema)
                            .build();

            GenerateContentResponse response = client.models.generateContent(
                    geminiModel,
                    content,
                    config
            );
            log.info("response :{}", response.text());
//            // 2. Gemini 영상 분석 요청
//            String geminiURL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//            GeminiReqDto request = GeminiReqDto.createVideoRequest("video/mp4", fileId, requestText);
//
//
//            HttpEntity<GeminiReqDto> requestEntity = new HttpEntity<>(request, headers);
//
//            ResponseEntity<GeminiResDto> response = restTemplate.exchange(geminiURL, HttpMethod.POST, requestEntity, GeminiResDto.class);
//            log.info("Job ID [{}] - Gemini 응답 수신", jobId);
//
//            // 3. Gemini 응답에서 순수 JSON만 추출
//            String rawResponseText = response.getBody().getCandidates().get(0).getContent().getParts().get(0).getText();
//            log.info("========== RAW GEMINI RESPONSE START (Job ID: {}) ==========", jobId);
//            log.info(rawResponseText);
//            log.info("========== RAW GEMINI RESPONSE END (Job ID: {}) ==========", jobId);
//
//            int startIndex = rawResponseText.indexOf("{");
//            int endIndex = rawResponseText.lastIndexOf("}");
//            if (startIndex == -1 || endIndex == -1 || endIndex < startIndex) {
//                throw new IOException("Gemini 응답에서 유효한 JSON을 찾을 수 없습니다: " + rawResponseText);
//            }
//            String jsonResult = rawResponseText.substring(startIndex, endIndex + 1);

            // 4. 영상 제작 로직 실행
            VideoResult videoResult = objectMapper.readValue(response.text(), VideoResult.class);
            List<File> clips = shortsMaker.makeShorts(tempFile, videoResult);
            List<String> contents = new ArrayList<>();
            for(VideoResult.Scene scene : videoResult.getScenes()) {
                contents.add(scene.getContent());
            }

            List<SceneData> sceneDataList = new ArrayList<>();
            for(int i=0; i<clips.size(); i++) {
                SceneData sceneData = new SceneData();
                sceneData.setBGVN(clips.get(i).getAbsolutePath());
                sceneData.setText(contents.get(i));
                sceneDataList.add(sceneData);
            }

            // 5.생성된 최종 영상 파일을 S3에 업로드
            File finalVideoFile = videoGenerationService.generateMultiSceneVideo(jobDir, sigunguEnglish, voicePack, sceneDataList);


            String fileName = "videos/" + jobId + ".mp4";

            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(finalVideoFile.length());
            metadata.setContentType("video/mp4");


            amazonS3.putObject(bucketName, fileName, new FileInputStream(finalVideoFile), metadata);

            String videoUrl = amazonS3.getUrl(bucketName, fileName).toString();
            videoInfo.setVideoUrl(videoUrl); // 전달받은 videoInfo 객체에 최종 URL 설정

            Member memberRequest = videoInfo.getMember();
            Member member = memberRepository.findByEmail(memberRequest.getEmail())
                    .orElseGet(() -> memberRepository.save(memberRequest));
            videoInfo.setMember(member);

            Region region = regionService.findBySidoAndSigungu(videoInfo.getSido(), videoInfo.getSigungu())
                    .orElseGet(() -> {
                        Region newRegion = new Region();
                        newRegion.setSido(videoInfo.getSido());
                        newRegion.setSigungu(videoInfo.getSigungu());
                        return regionService.save(newRegion);
                    });
            videoInfo.setRegion(region);

            Store storeRequest = videoInfo.getStore();
            // 가게 정보(store)가 JSON에 포함되어 있을 때만 처리하도록 변경
            if (storeRequest != null && storeRequest.getStoreName() != null) {
                storeRequest.setRegion(region);
                Store savedStore = storeRepository.save(storeRequest);
                videoInfo.setStore(savedStore);
            } else {
                // 가게 정보가 없으면 null로 설정
                videoInfo.setStore(null);
            }


            videoRepository.save(videoInfo); // 최종 Video 정보 저장

            // --- Job 상태를 COMPLETED로 업데이트 ---
            Job job = jobRepository.findById(jobId).orElseThrow(() -> new IllegalStateException("Job not found"));
            job.setStatus(JobStatus.COMPLETED);
            job.setResultUrl(videoUrl);
            jobRepository.save(job);
            log.info("Job ID [{}] - 영상 제작 및 DB 저장 성공.", jobId);

        } catch (Exception e) {
            log.error("Job ID [{}] - 영상 제작 실패", jobId, e);
            // 6. 실패 처리
            Job job = jobRepository.findById(jobId).orElseThrow(() -> new IllegalStateException("Job not found: " + jobId));
            job.setStatus(JobStatus.FAILED);
            // (선택) job에 에러 메시지를 저장하는 필드가 있다면 여기에 저장
            jobRepository.save(job);
        } finally {
            // 7. 임시 파일 및 작업 디렉토리 삭제
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
            if (jobDir != null && jobDir.exists()) {
                try {
                    deleteDirectory(jobDir);
                } catch (IOException e) {
                    log.error("Job ID [{}] - 작업 디렉토리 삭제 실패: {}", jobId, jobDir.getAbsolutePath(), e);
                }
            }
        }
    }

    private void deleteDirectory(File dir) throws IOException {
        try (Stream<Path> walk = Files.walk(dir.toPath())) {
            walk.sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
    }

    public String uploadFile(File file, Client client) throws IOException, InterruptedException {
        UploadFileConfig config = UploadFileConfig.builder()
                .mimeType("video/mp4")
                .displayName("video-" + UUID.randomUUID() + ".mp4")
                .build();

        log.info(
                "Gemini 업로드 시작 - 실제 파일명={}, 업로드 방식=InputStream",
                file.getName()
        );

        com.google.genai.types.File upload;

        try (InputStream inputStream = new FileInputStream(file)) {
            upload = client.files.upload(
                    inputStream,
                    file.length(),
                    config
            );
        }

        String uploadedFileName = upload.name()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Gemini 업로드 응답에 file name이 없습니다."
                        )
                );

        com.google.genai.types.File activeFile =
                waitUntilFileisActive(uploadedFileName, client);

        String url = Objects.requireNonNull(activeFile).uri()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Gemini ACTIVE 파일에 URI가 없습니다."
                        )
                );

        log.info("Gemini upload={}", activeFile);
        log.info("Gemini file URI={}", url);

        return url;
//        UploadFileConfig config = UploadFileConfig.builder()
//                .mimeType("video/mp4")
//                .displayName("video-" + UUID.randomUUID() + ".mp4")
//                .build();
//
//        com.google.genai.types.File upload = client.files.upload(file, config);
//        waitUntilFileisActive(upload.name().get(), client);
//        String url = upload.uri().get();
//        log.info("upload : {}", upload);
//        log.info("url : {}", url);
//        return url;
    }

    private com.google.genai.types.File waitUntilFileisActive(String name, Client client) throws JsonProcessingException, InterruptedException {

        int retry = 0;
        while (retry < 10) {
            com.google.genai.types.File file = client.files.get(name, null);
            String state = file.state().get().toString();
            if ("ACTIVE".equals(state)) {
                return file;
            }
            Thread.sleep(1000); // 1초 대기
            retry++;
        }
        return null;
    }
}