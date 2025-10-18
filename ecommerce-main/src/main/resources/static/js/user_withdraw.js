/********************************** UserWithdrawDTO.java + MySQL **************************/
/*
    기준 DTO 필드 정리 (탈퇴 시 사용되는 항목만) 

    // from UserDTO
    private int id;
    private String userId;
    private String userPass;
    private String userYn; // 회원 여부 ("N"으로 변경)

    // 추가 정보 (별도 DTO 사용 시)
    private String reason; // 탈퇴 사유
    private String feedback; // 추가 의견
*/

/********************************** withdraw.html ****************************************/
$(function () {
    // 1단계: 본인 확인 버튼 클릭
    $('#checkWithdrawAuthBtn').on('click', function () {
        const userId = $('#userId').val().trim();
        const userPass = $('#userPass').val().trim();

        if (!userId || !userPass) {
            $('#withdrawAuthError').text('아이디와 비밀번호를 모두 입력하세요.').show();
            return;
        }

        $.ajax({
            url: '/user/auth-check', /* UserController.java 에서 경로 사용 */
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ userId: userId, userPass: userPass }),
            success: function () {
                // 본인 확인 성공
                $('#withdraw-auth-check').hide();
                $('#withdraw-confirm').show();
                $('#withdrawAuthError').hide();
            },
            error: function (xhr) {
                if (xhr.status === 401 || xhr.status === 403) {
                    $('#withdrawAuthError').text(xhr.responseText).show();
                } else {
                    $('#withdrawAuthError').text('서버 오류가 발생했습니다.').show();
                }
            }
        });
    });

    // 2단계: 탈퇴 취소 버튼
    $('#cancelWithdraw').on('click', function () {
        $('#withdraw-confirm').hide();
        $('#withdraw-auth-check').show();
    });

    // 2단계: 탈퇴 확정 버튼
    $('#confirmWithdrawBtn').on('click', function () {
        const reason = $('#reason').val();
        const feedback = $('#feedback').val();

        if (!reason) {
            alert('탈퇴 사유를 선택해주세요.');
            return;
        }

        if (!confirm('정말로 회원 탈퇴를 진행하시겠습니까? 이 작업은 되돌릴 수 없습니다.')) {
            return;
        }

        $.ajax({
            url: '/user/withdraw', /* UserController.java 에서 경로 사용 */
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({
                reason: reason,
                feedback: feedback
            }),
            success: function () {
                alert('회원 탈퇴가 완료되었습니다.');
                window.location.href = '/';
            },
            error: function () {
                alert('회원 탈퇴 중 오류가 발생했습니다.');
            }
        });
    });
});
