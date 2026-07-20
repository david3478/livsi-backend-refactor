package hello.livsi_0820.dto.response;

import hello.livsi_0820.entity.Video;
import lombok.Getter;

@Getter
public class VideoResponseDto {

    private final Long videoId;
    private final String title;
    private final String description;
    private final String videoUrl;
    private final String sido;
    private final String sigungu;
    private final Long storeId;
    private final Long memberId;

    public VideoResponseDto(Video video) {
        this.videoId = video.getVideoId();
        this.title = video.getTitle();
        this.description = video.getDescription();
        this.videoUrl = video.getVideoUrl();
        this.sido = video.getSido();
        this.sigungu = video.getSigungu();
        this.storeId = video.getStore() != null ? video.getStore().getStoreId() : null;
        this.memberId = video.getMember() != null ? video.getMember().getMemberId() : null;
    }
}
