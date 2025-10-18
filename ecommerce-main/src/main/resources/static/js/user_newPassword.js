/********************************** UserNewPasswordDTO.java + MySQL ****************************************/
/*
    private String userId;
    private String currentPass; // 기존 비밀번호 (확인용)
    private String userPass; // 새 비밀번호 (저장용)
*/

/********************************** newPassword.html ****************************************/
$(function() {
    // 비밀번호 확인 유효성 검사
    $('#passwordChangeForm').on('submit', function(e) {
        e.preventDefault();

        const currentPass = $('#currentPass').val().trim();
        const userPass = $('#userPass').val().trim();
        const newPassConfirm = $('#newPassConfirm').val().trim();

        let valid = true;

        // 현재 비밀번호 체크
        if (!currentPass) {
            $('#currentPass').addClass('is-invalid');
            valid = false;
        } else {
            $('#currentPass').removeClass('is-invalid');
        }

        // 새 비밀번호 유효성 체크 (정규식 패턴 검사)
        const pwPattern = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[@$!%*#?&~^()\-\_+=|\\,.'":;?\/`])[A-Za-z\d@$!%*#?&~^()\-\_+=|\\,.'":;?\/`]{8,}$/;

        if (!pwPattern.test(userPass)) {
            $('#userPass').addClass('is-invalid');
            valid = false;
        } else {
            $('#userPass').removeClass('is-invalid');
        }

        // 새 비밀번호와 현재 비밀번호가 같은지 확인
        if (currentPass && userPass && currentPass === userPass) {
            alert('새 비밀번호는 현재 비밀번호와 달라야 합니다.');
            $('#userPass').addClass('is-invalid');
            valid = false;
        }

        // 새 비밀번호 확인 체크
            if (userPass !== newPassConfirm || newPassConfirm === '') {
            $('#newPassConfirm').addClass('is-invalid');
            valid = false;
        } else {
            $('#newPassConfirm').removeClass('is-invalid');
        }

        if (!valid) return;

        // AJAX로 비밀번호 변경 요청
        $.ajax({
            url: '/user/change-password',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({
                currentPass: currentPass,
                userPass: userPass
            }),
            success: function() {
                alert('비밀번호가 성공적으로 변경되었습니다.');
                window.location.href = '/user/mypage/newPassword';  // 페이지 이동
            },
            error: function(xhr) {
                if (xhr.status === 401) {
                    let message = xhr.responseText;
                    // 서버에서 응답으로 "로그인이 필요합니다." 를 보냈는지 확인
                    if (message.includes("로그인")) {
                        alert("로그인이 필요합니다. 로그인 페이지로 이동합니다.");
                        window.location.href = '/user/login'; // 실제 로그인 경로에 맞게 수정
                    } else {
                        alert('현재 비밀번호가 일치하지 않습니다.');
                    }
                } else {
                    alert('비밀번호 변경 중 오류가 발생했습니다.');
                }
            }
        });
    });
}); 