package hello.livsi_0820.dto.request;

import hello.livsi_0820.entity.Member;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class MemberRequestDto {

    private String password;
    private String memberName;
    private String email;

    public Member toEntity() {
        return Member.builder()
                .password(password)
                .memberName(memberName)
                .email(email)
                .build();
    }
}
