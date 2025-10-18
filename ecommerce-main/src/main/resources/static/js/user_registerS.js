/********************************** UserDTO.java + MySQL ****************************************/
/*
    private int id;
    private String userId;        // 필수
    private String userPass;      // 필수
    private String userName;      // 필수
    private String userBirth;     // 필수
    private String userEmail;     // 필수
    private String userTel;       // 필수
    private String zipCode;       // 필수
    private String address;       // 필수
    private String detailAddress; // 필수 
    private String extraAddress;  // 필수
    private String privacyYn;     // 개인정보동의 여부 (필수 - 4가지 )
    private String receiveYn;     // 수신동의 여부 (선택 - 3가지 생략)
    private Timestamp createDtm;  // JavaScript에서 넘기지 않아도 됩니다.(서버나 DB가 자동 처리) - 회원가입 시 생성 시간, (DB 자동 처리 가능) JavaScript로 처리해야 하나요? ❌ 아니요 — 백엔드 또는 DB에서 자동 생성하는 것이 일반적입니다.
    private Timestamp updateDtm;  // JavaScript에서 넘기지 않아도 됩니다.(서버나 DB가 자동 처리) - 정보 수정 시 갱신 시간, JavaScript로 처리해야 하나요? ❌ 아니요 — 백엔드에서 수정 시 자동 갱신 처리하는 게 일반적입니다.
    private String userYn;        // JavaScript에서 넘기지 않아도 됩니다.(서버나 DB가 자동 처리) - 회원 여부 (Y/N), JavaScript로 처리해야 하나요? ⭕ 상황에 따라 — UI에서 "회원 여부 체크" 같은 기능이 있으면 사용 가능 → 필요 시 (예: 비회원 선택 옵션이 있으면)
    private String userRole;      // JavaScript에서 넘기지 않아도 됩니다.(서버나 DB가 자동 처리) - 회원 구분 (예: 일반회원, 관리자 등), JavaScript로 처리해야 하나요? ⭕ 보통 드롭다운 등으로 프론트에서 선택하도록 함 → 사용자 선택 값이라면 반드시 프론트 처리해야 함
*/

/********************************** registerSecond.html ****************************************/
document.addEventListener('DOMContentLoaded', function () {

    let loginType = document.getElementById('loginType');

    // ✅ 이름 입력 처리 : 글자만 입력 가능
    const elInputUserName = document.querySelector('#userName');
    elInputUserName.addEventListener('input', function () {
        let value = this.value.trim();
        this.value = value.replace(/[^ㄱ-ㅎ가-힣a-zA-Z\s]/g, '');
    });

    if(loginType.value == 'GENERAL') {

        // ✅ 주민등록번호 입력 처리 : 숫자만 입력 가능 + 자리수 제한 + 자동 포커스 이동
        document.querySelectorAll('#usernum1a, #usernum1b').forEach(input => {
            input.addEventListener('input', function (e) {
                let value = e.target.value.replace(/[^0-9]/g, '');
                if (e.target.id === 'usernum1a') {
                    value = value.slice(0, 6); // 최대 6자리
                    e.target.value = value;
                    if (value.length === 6) {// 6자리 입력 시 다음 필드로 포커스 이동
                        document.getElementById('usernum1b').focus();
                    }
                } else if (e.target.id === 'usernum1b') {
                    value = value.slice(0, 7); // 최대 7자리
                    e.target.value = value;
                }
            });
        });

        // ✅ 아이디
        // 중복 여부를 저장하는 전역변수 (undefined는 아직 확인하지 않았음, true는 중복됨, false는 중복되지 않음을 나타냄)
        let isUserIdDuplicated;
        // DOM 요소 미리 변수에 저장 
        const elInputUserId = document.querySelector('#userId'); 
        const elUserIdMessage = document.getElementById('userIdMessage'); //아이디 입력 관련 메시지
        // 유효성 검사 함수 (영문자, 숫자 5~12자)
        function validUsername(userId) {
            return /^[A-Za-z0-9]{5,12}$/.test(userId);
        }
        // 입력란에 키보드를 입력할 때마다 실행
        elInputUserId.addEventListener('keyup', function () {
            let loginType = $("#loginType").val();

            if(loginType != 'KAKAO') {
                const value = elInputUserId.value.trim();
                // 입력값이 없을 경우
                if (value === '') { 
                    elUserIdMessage.textContent = '※영문자, 숫자를 포함한 5~12자 입력하세요.';
                    elUserIdMessage.classList.remove('text-danger', 'text-success');
                    elUserIdMessage.classList.add('text-black');
                    isUserIdDuplicated = undefined;
                    return;
                }
                // 유효성 검사 통과 여부에 따라 메시지 색상 설정
                if (validUsername(value)) { 
                    elUserIdMessage.classList.remove('text-danger');
                    elUserIdMessage.classList.add('text-black');
                } else {
                    elUserIdMessage.classList.remove('text-black');
                    elUserIdMessage.classList.add('text-danger');
                }
                // 이전에 중복확인을 했던 경우, 값이 변경되면 다시 확인하라는 안내 메시지 표시
                if (isUserIdDuplicated === false || isUserIdDuplicated === true) {
                    elUserIdMessage.textContent = '아이디를 수정하셨습니다. 다시 중복 확인을 해주세요.';
                    elUserIdMessage.classList.remove('text-success');
                    elUserIdMessage.classList.add('text-danger');
                }
                // 중복확인 상태 초기화
                isUserIdDuplicated = undefined; 
            }
        });
        // 중복확인 버튼 클릭시 호출되는 함수
        function ajaxIdUseCheck() {
            const userId = document.getElementById('userId').value.trim();
            const messageEl = document.getElementById('userIdMessage');
            if (!validUsername(userId)) {
                messageEl.textContent = '아이디 형식이 올바르지 않습니다.';
                messageEl.classList.remove('text-black', 'text-success');
                messageEl.classList.add('text-danger');
                return;
            }
            fetch('/user/userId', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ userId: userId })
            })
            .then(response => response.json())
            .then(data => {
                if (!data.available) {
                    messageEl.textContent = '이미 사용 중인 아이디입니다.';
                    messageEl.classList.remove('text-black', 'text-success');
                    messageEl.classList.add('text-danger');
                    window.isUserIdDuplicated = true;
                } else {
                    messageEl.textContent = '사용 가능한 아이디입니다!';
                    messageEl.classList.remove('text-danger', 'text-black');
                    messageEl.classList.add('text-success');
                    window.isUserIdDuplicated = false;
                }
            })
            .catch(() => {
                messageEl.textContent = '오류가 발생했습니다.';
                messageEl.classList.remove('text-black', 'text-success');
                messageEl.classList.add('text-danger');
                window.isUserIdDuplicated = true;
            });  
        };
        // ✅✅ 사용자가 아이디를 다시 수정하면 중복확인 상태를 무효화
        elInputUserId.addEventListener('input', function () {
            window.isUserIdDuplicated = undefined;
            elUserIdMessage.textContent = '※ 아이디 중복 확인을 다시 해주세요.';
            elUserIdMessage.classList.remove('text-success');
            elUserIdMessage.classList.add('text-danger');
        });
        // 중복확인 버튼 클릭시 위 함수 실행 연결
        document.getElementById('btnIdUseCheck')?.addEventListener('click', ajaxIdUseCheck);


        // ✅ 비밀번호
        // 비밀번호 강도 검사 함수
        function strongPassword(str) {
            return /^(?=.*[A-Za-z])(?=.*\d)(?=.*[@$!%*#?&~^()\-\_+=|\\,.'":;?\/`])[A-Za-z\d@$!%*#?&~^()\-\_+=|\\,.'":;?\/`]{8,}$/.test(str);
        }
        // 비밀번호 DOM 요소 참조 -> HTML의 특정 요소(버튼, 입력창, 체크박스 등)를 JavaScript 코드에서 '가리키는 것' 을 말합니다.
        const elInputPassword = document.querySelector('#userPass');
        const elInputPasswordRetype = document.querySelector('#userPass2');
        const elMismatchMessage = document.querySelector('.mismatch-message');
        const elStrongPasswordMessage = document.getElementById('strongPasswordMessage');
        // 비밀번호 강도 확인 이벤트
        elInputPassword.addEventListener('keyup', function () {
            const value = elInputPassword.value;
            if (value.length !== 0) {
                if (strongPassword(value)) {
                    elStrongPasswordMessage.classList.remove('text-danger');
                    elStrongPasswordMessage.classList.add('text-black');
                } else {
                    elStrongPasswordMessage.classList.remove('text-black');
                    elStrongPasswordMessage.classList.add('text-danger');
                }
            } else {
                elStrongPasswordMessage.classList.remove('text-danger');
                elStrongPasswordMessage.classList.add('text-black');
            }
        });

        // ✅ 비밀번호 재입력
        // 비밀번호 일치 여부 확인 함수
        function isMatch(password, confirmPassword) {
            return password === confirmPassword;
        }
        // 비밀번호 재입력 확인 이벤트
        elInputPasswordRetype.addEventListener('keyup', function () {
            const value = elInputPasswordRetype.value;
            if (value.length !== 0) {
                if (isMatch(elInputPassword.value, value)) {
                    elMismatchMessage?.classList.add('hide');
                } else {
                    elMismatchMessage?.classList.remove('hide');
                }
            } else {
                elMismatchMessage?.classList.add('hide');
            }
        });

        // ✅ 전화번호 입력 처리 : 숫자만 입력 가능
        document.querySelectorAll('.numberOnly').forEach(input => {
            input.addEventListener('input', function (event) {
                event.target.value = event.target.value.replace(/[^0-9]/g, '');
            });
        });
    }
    
    // ✅ 이메일
    // DOM 요소 참조
    const emailaInput = document.getElementById('emaila');
    const emailbInput = document.getElementById('emailb');
    const emailDomainSelect = document.getElementById('emailc');
    const hiddenUserEmailInput = document.getElementById('userEmail');
    // 도메인 선택 처리
    if (emailDomainSelect && emailbInput) {
        emailDomainSelect.addEventListener('change', function () {
            const selectedDomain = this.value;
            if (selectedDomain === '') {
                emailbInput.value = '';
                emailbInput.readOnly = false;
            } else if (selectedDomain === 'none') {
                emailbInput.value = '';
                emailbInput.readOnly = true;
            } else {
                emailbInput.value = selectedDomain;
                emailbInput.readOnly = true;
            }
            updateFullEmail();
        });
    }
    // 입력값이 바뀔 때마다 이메일 결합
    if (emailaInput && emailbInput) {
        emailaInput.addEventListener('input', updateFullEmail);
        emailbInput.addEventListener('input', updateFullEmail);
    }
    function updateFullEmail() {
        const emaila = emailaInput.value.trim();
        const emailb = emailbInput.value.trim();
        if (emaila && emailb) {
            hiddenUserEmailInput.value = `${emaila}@${emailb}`;
        } else {
            hiddenUserEmailInput.value = '';
        }
    }

    // ✅ 주소
    // 주소 검색 모달 열기
    const btnJusoPop = document.getElementById("btnJusoPop");
    if (btnJusoPop) {
        btnJusoPop.addEventListener("click", function () {
            $('#myModal2').modal('show'); 
        });
    }
    // 모달이 열리면 다음 주소 API를 삽입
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
//     $(document).ready(function() {
//     $('#btnJusoPop').on('click', function() {
//         // 모달 먼저 띄움
//         $('#myModal2').modal('show');

//         // 모달이 열리고 난 후에 embed (setTimeout으로 안전하게 처리)
//         setTimeout(function() {
//             new daum.Postcode({
//                 oncomplete: function(data) {
//                     $('#zipCode').val(data.zonecode);
//                     $('#address').val(data.address);
//                     $('#extraAddress').val(data.buildingName || '');
//                     $('#myModal2').modal('hide');
//                 },
//                 width: '100%',
//                 height: '100%'
//             }).embed(document.getElementById('postcode_search_result'));
//         }, 300); // 모달이 렌더링 완료되기를 기다림
//     });
// });

    
    //daum.Postcode가 자동으로 처리
    $('#myModal2').on('hidden.bs.modal', function () {
        if (btnJusoPop) {
            btnJusoPop.focus();
        }
    });


    // ✅ 가입하기 버튼 처리
    const submitBtn = document.getElementById('submitBtn');
    submitBtn.addEventListener('click', submitThis);
});


// ✅✅ 주민등록번호 앞자리와 뒷자리로 생년월일을 추출
// 날짜 유효성 검사 함수
function isValidDate(year, month, day) {
    const date = new Date(`${year}-${month}-${day}`);
    return (
    date.getFullYear() === parseInt(year) &&
    date.getMonth() + 1 === parseInt(month) &&
    date.getDate() === parseInt(day)
    );
}

// 주민등록번호로 생년월일 추출
function parseJuminToBirth(num1, num2) {
    if (!num1 || !num2 || num1.length !== 6 || num2.length !== 7) return '';

    const centuryCode = parseInt(num2.charAt(0));
    let yearPrefix = '';

    if ([1, 2, 5, 6].includes(centuryCode)) {
    yearPrefix = '19';
    } else if ([3, 4, 7, 8].includes(centuryCode)) {
    yearPrefix = '20';
    } else if ([9, 0].includes(centuryCode)) {
    yearPrefix = '18';
    } else {
    return '';
    }

    const year = yearPrefix + num1.substring(0, 2);
    const month = num1.substring(2, 4);
    const day = num1.substring(4, 6);

    if (!isValidDate(year, month, day)) return '';
    return `${year}-${month}-${day}`;
}

// 입력 시 자동 채움
function autoFillBirth() {
    const num1 = document.getElementById('jumin1').value;
    const num2 = document.getElementById('jumin2').value;
    const birthField = document.getElementById('userBirth');

    const birth = parseJuminToBirth(num1, num2);
    if (birth) {
        birthField.value = birth;
    } else {
        birthField.value = '';
        alert('유효하지 않은 주민등록번호입니다. 다시 입력해주세요.');
    }
}


// 폼 제출 유효성 검사
function submitThis() {
    const phone2a = document.getElementById('phone2a').value.trim();
    const phone2b = document.getElementById('phone2b').value.trim();
    const phone2c = document.getElementById('phone2c').value.trim();

    const form = document.getElementById('myform');
    if(loginType.value === 'GENERAL'){
    const userName = document.getElementById('userName').value.trim();
    const usernum1a = document.getElementById('usernum1a').value.trim();
    const usernum1b = document.getElementById('usernum1b').value.trim();

    const userBirth = parseJuminToBirth(usernum1a, usernum1b);
    document.getElementById('userBirth').value = userBirth;

    const userId = document.getElementById('userId').value.trim();
    const userPass = document.getElementById('userPass').value.trim();
    const userPass2 = document.getElementById('userPass2').value.trim();
    

    const userTel = `${phone2a}-${phone2b}-${phone2c}`;
    document.getElementById('userTel').value = userTel;

    const userEmail = document.getElementById('userEmail').value.trim();
    const zipCode = document.getElementById('zipCode').value.trim();
    const address = document.getElementById('address').value.trim();
    const detailAddress = document.getElementById('detailAddress').value.trim();

    if (!userName) {
        alert('이름을 입력하세요.');
        return;
    }

    if (usernum1a.length !== 6 || usernum1b.length !== 7) {
        alert('주민등록번호를 입력하세요.');
        return;
    }
    
    if (!userBirth) {
        alert('주민등록번호를 정확히 입력하세요.');
        return;
    }

    if (!userId || !/^[A-Za-z0-9]{5,12}$/.test(userId)) {
        alert('아이디를 5~12자의 영문자와 숫자로 입력하세요.');
        return;
    }

    if (typeof window.isUserIdDuplicated !== 'boolean') {
        alert('아이디 중복 확인을 해주세요.');
        return;
    }

    if (window.isUserIdDuplicated) {
        alert('이미 사용 중인 아이디입니다.');
        return;
    }

    if (!userPass || !/^(?=.*[A-Za-z])(?=.*\d)(?=.*[@$!%*#?&~^()\-\_+=|\\,.'":;?\/`]).{8,}$/.test(userPass)) {
        alert('비밀번호는 영문자, 숫자, 특수문자를 포함한 8자 이상이어야 합니다.');
        return;
    }

    if (!userPass2) {
        alert('비밀번호 확인을 입력하세요.');
        return;
    }

    if (userPass !== userPass2) {
        alert('비밀번호가 일치하지 않습니다.');
        return;
    }

    if (!phone2a || !phone2b || !phone2c) {
        alert('휴대폰 번호를 모두 입력하세요.');
        return;
    }

    if (!userEmail) {
        alert('이메일을 입력하세요.');
        return;
    }

    if (!zipCode || !address || !detailAddress) {
        alert('주소를 모두 입력하세요.');
        return;
    }
    };
    if(loginType.value == 'KAKAO'){
        const userName = document.getElementById('userName').value.trim();
        const userTel = `${phone2a}-${phone2b}-${phone2c}`;
        document.getElementById('userTel').value = userTel;
    
        const zipCode = document.getElementById('zipCode').value.trim();
        const address = document.getElementById('address').value.trim();
        const detailAddress = document.getElementById('detailAddress').value.trim();

         if (!userName) {
        alert('이름을 입력하세요.');
        return;
         }
         if (!phone2a || !phone2b || !phone2c) {
        alert('휴대폰 번호를 모두 입력하세요.');
        return;
        }

        if (!zipCode || !address || !detailAddress) {
            alert('주소를 모두 입력하세요.');
            return;
        }
    }
    // 모든 유효성 검사를 통과하면 폼 제출
    form.submit();

}