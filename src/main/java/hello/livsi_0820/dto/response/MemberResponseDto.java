package hello.livsi_0820.dto.response;

import hello.livsi_0820.entity.Member;
import lombok.Getter;

@Getter
public class MemberResponseDto {

    private final Long memberId;
    private final String memberName;
    private final String email;

    public MemberResponseDto(Member member) {
        this.memberId = member.getMemberId();
        this.memberName = member.getMemberName();
        this.email = member.getEmail();
    }
}
