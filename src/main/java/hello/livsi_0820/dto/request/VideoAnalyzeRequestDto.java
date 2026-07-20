package hello.livsi_0820.dto.request;

import hello.livsi_0820.entity.Member;
import hello.livsi_0820.entity.Store;
import hello.livsi_0820.entity.Video;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class VideoAnalyzeRequestDto {

    private String title;
    private String description;
    private String sido;
    private String sigungu;
    private MemberInfo member;
    private StoreInfo store;

    public Video toEntity() {
        return Video.builder()
                .title(title)
                .description(description)
                .sido(sido)
                .sigungu(sigungu)
                .member(member != null ? member.toEntity() : null)
                .store(store != null ? store.toEntity() : null)
                .build();
    }

    @Getter
    @NoArgsConstructor
    public static class MemberInfo {
        private String email;
        private String memberName;

        public Member toEntity() {
            return Member.builder()
                    .email(email)
                    .memberName(memberName)
                    .build();
        }
    }

    @Getter
    @NoArgsConstructor
    public static class StoreInfo {
        private String storeName;
        private String storeAddress;

        public Store toEntity() {
            return Store.builder()
                    .storeName(storeName)
                    .storeAddress(storeAddress)
                    .build();
        }
    }
}
