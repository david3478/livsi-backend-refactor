package hello.livsi_0820.controller;

import hello.livsi_0820.global.ApiResponse;
import hello.livsi_0820.dto.request.MemberRequestDto;
import hello.livsi_0820.dto.response.MemberResponseDto;
import hello.livsi_0820.entity.Member;
import hello.livsi_0820.service.MemberService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Member API", description = "회원 정보 관리를 위한 API")
@RestController
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    @Operation(summary = "모든 회원 조회", description = "시스템에 등록된 모든 회원 목록을 조회합니다.")
    public ApiResponse<List<MemberResponseDto>> getAllMembers() {
        List<MemberResponseDto> members = memberService.getAllMembers().stream()
                .map(MemberResponseDto::new)
                .toList();
        return ApiResponse.success(members);
    }

    @GetMapping("/{id}")
    @Operation(summary = "특정 회원 조회", description = "ID를 사용하여 특정 회원을 조회합니다.")
    public ResponseEntity<ApiResponse<MemberResponseDto>> getMemberById(@PathVariable Long id) {
        return memberService.getMemberById(id)
                .map(member -> ResponseEntity.ok(ApiResponse.success(new MemberResponseDto(member))))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail("회원을 찾을 수 없습니다.")));
    }

    @PostMapping
    @Operation(summary = "신규 회원 생성", description = "새로운 회원을 시스템에 등록합니다.")
    public ApiResponse<MemberResponseDto> createMember(@RequestBody MemberRequestDto requestDto) {
        Member created = memberService.createMember(requestDto.toEntity());
        return ApiResponse.success(new MemberResponseDto(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "회원 정보 수정", description = "ID를 사용하여 기존 회원의 정보를 수정합니다.")
    public ResponseEntity<ApiResponse<MemberResponseDto>> updateMember(@PathVariable Long id,
                                                                        @RequestBody MemberRequestDto requestDto) {
        try {
            Member updated = memberService.updateMember(id, requestDto.toEntity());
            return ResponseEntity.ok(ApiResponse.success(new MemberResponseDto(updated)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "회원 삭제", description = "ID를 사용하여 특정 회원을 삭제합니다.")
    public ResponseEntity<Void> deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }
}
