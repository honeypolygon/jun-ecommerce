/********************************** UserUpdateDTO.java + MySQL ****************************************/
/*
    private Long id;
    private String userId;
    private String userName;
    private String userBirth;
    private String userEmail;
    private String userTel;
    private String zipCode;
    private String address;
    private String detailAddress;
    private String extraAddress;
    private String receiveYn;
*/

/********************************** recfity.html ****************************************/

$(function () {
    // 1단계: 본인 확인 후 정보 로드
    $('#checkAuthBtn').click(function () {
        const userId = $('#loginUserId').val();
        const userPass = $('#userPass').val();

        if (!userId || !userPass) {
            alert("아이디와 비밀번호를 입력해주세요.");
            return;
        }

        $.ajax({
            url: '/user/auth-check', /* UserController.java 에서 경로 사용 */
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ userId, userPass }),
            success: function (data) {
                $('#auth-check').hide();
                $('#info-edit').show();

                $('#id').val(data.id);
                $('#displayUserId').val(data.userId);
                $('#userName').val(data.userName);
                $('#userBirth').val(data.userBirth);

                const phoneParts = data.userTel.split("-");
                $('#phone2a').val(phoneParts[0]);
                $('#phone2b').val(phoneParts[1]);
                $('#phone2c').val(phoneParts[2]);

                const emailParts = data.userEmail.split("@");
                $('#emaila').val(emailParts[0]);
                $('#emailb').val(emailParts[1]);

                $('#zipCode').val(data.zipCode);
                $('#address').val(data.address);
                $('#extraAddress').val(data.extraAddress);
                $('#detailAddress').val(data.detailAddress);

                $('#receiveYn').prop('checked', data.receiveYn === 'Y');
            },
            error: function (xhr) {
                if (xhr.status === 401) {
                    alert('아이디 또는 비밀번호가 일치하지 않습니다.');
                } else if (xhr.status === 403) {
                    alert('로그인한 사용자와 입력한 아이디가 다릅니다.');
                } else {
                    alert('알 수 없는 오류가 발생했습니다.');
                }
            }
        });
    });


    // 2단계: 개인정보 수정 버튼 클릭
    $('#updateBtn').click(function () {

        // 사용자 정보 객체 생성
        const updateDto = {
            id: $('#id').val(),
            userId: $('#displayUserId').val(),
            userName: $('#userName').val(),
            userBirth: $('#userBirth').val(),
            userEmail: $('#emaila').val() + '@' + $('#emailb').val(),
            userTel: $('#phone2a').val() + '-' + $('#phone2b').val() + '-' + $('#phone2c').val(),
            zipCode: $('#zipCode').val(),
            address: $('#address').val(),
            detailAddress: $('#detailAddress').val(),
            extraAddress: $('#extraAddress').val(),
            receiveYn: $('#receiveYn').is(':checked') ? 'Y' : 'N',
        };

        console.log('수정될 UserDTO:', updateDto);

        // AJAX 요청 보내기
        $.ajax({
            url: '/user/update', /* UserController.java 에서 경로 사용 */
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(updateDto),
            success: function () {
                alert('수정이 완료되었습니다.');
                location.reload();
            },
            error: function () {
                alert('수정 중 오류가 발생했습니다.');
            }
        });
    });

    // 3단계: 이메일 도메인 선택 처리
    const emailaInput = document.getElementById('emaila');
    const emailbInput = document.getElementById('emailb');
    const emailDomainSelect = document.getElementById('emailc');
    const hiddenUserEmailInput = document.getElementById('userEmail');

    emailDomainSelect.addEventListener('change', function () {
        const selectedDomain = this.value;

        if (selectedDomain === '') {
            emailbInput.readOnly = false;
            emailbInput.value = '';
        } else if (selectedDomain === 'none') {
            emailbInput.readOnly = true;
            emailbInput.value = '';
        } else {
            emailbInput.readOnly = true;
            emailbInput.value = selectedDomain;
        }
        updateFullEmail();
    });

    emailaInput.addEventListener('input', updateFullEmail);
    emailbInput.addEventListener('input', updateFullEmail);

    function updateFullEmail() {
        const emaila = emailaInput.value.trim();
        const emailb = emailbInput.value.trim();
        if (emaila && emailb) {
            hiddenUserEmailInput.value = `${emaila}@${emailb}`;
        } else {
            hiddenUserEmailInput.value = '';
        }
    }

    // 4단계: 전화번호 입력 처리
    document.querySelectorAll('.numberOnly').forEach(input => {
        input.addEventListener('input', function (event) {
            event.target.value = event.target.value.replace(/[^0-9]/g, '');
        });
    });

    // 5단계: 주소 검색 처리 (Daum Postcode API)
    const btnJusoPop = document.getElementById("btnJusoPop");
    if (btnJusoPop) {
        btnJusoPop.addEventListener("click", function () {
            $('#myModal2').modal('show');
        });
    }

    $('#myModal2').on('shown.bs.modal', function () {
        const element_layer = document.getElementById('postcode_search_result');
        new daum.Postcode({
            oncomplete: function (data) {
                document.getElementById("zipCode").value = data.zonecode;
                document.getElementById("address").value = data.address;
                document.getElementById("extraAddress").value = data.buildingName || "";
                document.getElementById("detailAddress").value = "";
                document.getElementById("detailAddress").focus();
                $('#myModal2').modal('hide');
            },
            width: '100%',
            height: '100%'
        }).embed(element_layer);
    });

    $('#myModal2').on('hidden.bs.modal', function () {
        btnJusoPop.focus();
    });
});

