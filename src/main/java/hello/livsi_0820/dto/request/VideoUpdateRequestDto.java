package hello.livsi_0820.dto.request;

import hello.livsi_0820.entity.Video;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class VideoUpdateRequestDto {

    private String title;
    private String videoUrl;
    private String sido;
    private String sigungu;

    public Video toEntity() {
        return Video.builder()
                .title(title)
                .videoUrl(videoUrl)
                .sido(sido)
                .sigungu(sigungu)
                .build();
    }
}
