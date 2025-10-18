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

/********************************** registerFirst.html ****************************************/
document.addEventListener('DOMContentLoaded', function () {
    // 1️⃣ 약관 토글 초기화
    document.querySelectorAll('.agreeOpen').forEach(toggleBtn => {
        toggleBtn.addEventListener('click', function () {
            const agreeBox = this.closest('.agreeBox');
            const content = agreeBox.querySelector('.agreeCont');
            const icon = this.querySelector('i');

            if (content.style.display === 'none' || content.style.display === '') {
                content.style.display = 'block';
                icon.classList.replace('fa-chevron-down', 'fa-chevron-up');
            } else {
                content.style.display = 'none';
                icon.classList.replace('fa-chevron-up', 'fa-chevron-down');
            }
        });
    });

    // 2️⃣ 약관 내용 초기 비노출
    document.querySelectorAll('.agreeCont').forEach(cont => {
        cont.style.display = 'none';
    });

    // 3️⃣ 이메일 인증 버튼 활성화 상태 함수
    function updateEmailAuthButton() {
        const requiredBoxes = document.querySelectorAll(".mandatoryBox");
        const allChecked = Array.from(requiredBoxes).every(box => box.checked);
        const authBtn = document.getElementById("emailAuth");
        if (authBtn) {
            authBtn.style.pointerEvents = allChecked ? "auto" : "none";
            authBtn.classList.toggle("btn-gray", !allChecked);
            authBtn.classList.toggle("btn-blue", allChecked);
        }
    }

    // 4️⃣ 숨겨진 input 필드 업데이트 함수
    function updateConsentFields() {
        const mandatoryBoxes = document.querySelectorAll('.mandatoryBox');
        const privacyYnField = document.getElementById('privacyYn');
        const receiveYnField = document.getElementById('receiveYn');
        const optionalBoxAll = document.getElementById('optionalBoxAll');

        if (privacyYnField && receiveYnField) {
            // 모든 mandatoryBox가 체크된 경우만 'Y'
            privacyYnField.value = Array.from(mandatoryBoxes).every(cb => cb.checked) ? 'Y' : 'N';
            // optionalBoxAll이 체크된 경우만 'Y'
            receiveYnField.value = optionalBoxAll?.checked ? 'Y' : 'N';

             // 👇 콘솔 로그 추가 (디버깅용)
            console.log("privacyYn:", privacyYnField.value);
            console.log("receiveYn:", receiveYnField.value);
        }
    }

    // 5️⃣ 체크박스 상태 변경 시 연결
    document.querySelectorAll(".mandatoryBox, .optionalBox").forEach(box => {
        box.addEventListener("change", () => {
            updateEmailAuthButton();
            updateConsentFields();
        });
    });

    // 6️⃣ 전체동의 & 선택동의
    const allBox = document.getElementById("AgreeBoxAll");
    if (allBox) {
        allBox.addEventListener("change", function () {
            document.querySelectorAll(".agreeBox input[type='checkbox']").forEach(box => {
                box.checked = this.checked;
            });
            updateEmailAuthButton();
            updateConsentFields();
        });
    }

    const optBox = document.getElementById("optionalBoxAll");
    if (optBox) {
        optBox.addEventListener("change", function () {
            document.querySelectorAll(".optionalBox").forEach(box => {
                box.checked = this.checked;
            });
            updateConsentFields();
        });
    }

    // 7️⃣ 이메일 인증 버튼 모달 관련 기능
    if (typeof emailjs !== 'undefined') {
        emailjs.init("PsWgkrub9uTn_NhVp");
    }

    let generatedCode = "";
    let isVerified = false;
    let intervalHandle;

    function isValidEmail(email) {
        const emailRegex = /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,6}$/;
        return emailRegex.test(email);
    }

    const sendEmailBtn = document.getElementById("sendEmailBtn");
    if (sendEmailBtn) {
        sendEmailBtn.addEventListener("click", function () {
            const emailInput = document.getElementById("modalEmailInput");
            const authMsg = document.getElementById("modalAuthMsg");
            const timerElement = document.getElementById("timer");

            const email = emailInput?.value.trim();
            if (!email || !isValidEmail(email)) {
                alert("유효한 이메일을 입력하세요.");
                return;
            }

            generatedCode = Math.floor(100000 + Math.random() * 900000).toString();

            emailjs.send("service_r9n8vdf", "template_mldc99q", {
                email,
                code: generatedCode,
                time: "3분간 유효합니다."
            }).then(() => {
                authMsg.innerText = "인증번호가 이메일로 발송되었습니다.";
                authMsg.style.color = "green";

                let remainingTime = 180;
                clearInterval(intervalHandle);
                intervalHandle = setInterval(() => {
                    remainingTime--;
                    const minutes = Math.floor(remainingTime / 60);
                    const seconds = remainingTime % 60;
                    timerElement.innerText = `${minutes}분 ${seconds}초`;

                    if (remainingTime <= 0) {
                        clearInterval(intervalHandle);
                        generatedCode = "";
                        authMsg.innerText = "인증번호가 만료되었습니다.";
                        authMsg.style.color = "red";
                    }
                }, 1000);
            }).catch(error => {
                console.error("이메일 전송 실패:", error);
                alert("이메일 전송에 실패했습니다. 다시 시도해주세요.");
            });
        });
    }

    const verifyCodeBtn = document.getElementById("verifyCodeBtn");
    if (verifyCodeBtn) {
        verifyCodeBtn.addEventListener("click", function () {
            const inputCode = document.getElementById("modalCodeInput")?.value.trim();
            const authMsg = document.getElementById("modalAuthMsg");

            if (!inputCode) {
                alert("인증번호를 입력하세요.");
                return;
            }

            if (inputCode === generatedCode) {
                isVerified = true;
                authMsg.innerText = "인증이 완료되었습니다.";
                authMsg.style.color = "green";
                document.getElementById("nextStepBtn").disabled = false;
            } else {
                authMsg.innerText = "인증번호가 올바르지 않습니다.";
                authMsg.style.color = "red";
            }
        });
    }

    const nextStepBtn = document.getElementById("nextStepBtn");
    if (nextStepBtn) {
        nextStepBtn.addEventListener("click", function () {
            if (isVerified) {
                updateConsentFields();  // 🟡 체크박스 상태 → hidden input 반영
                document.getElementById("frmAuth").submit();  // ✅ POST로 서버에 전달
            } else {
                alert("이메일 인증을 완료해주세요.");
            }
        });
    }


    // 8️⃣ 폼 제출 시 마지막으로 필드 동기화
    const frmAuth = document.getElementById('frmAuth');
    if (frmAuth) {
        frmAuth.addEventListener('submit', (e) => {
            updateConsentFields();

            const privacyYnField = document.getElementById('privacyYn');
            if (privacyYnField && privacyYnField.value !== 'Y') {
                e.preventDefault();
                alert('개인정보 수집에 동의해야 합니다.');
            }
        });
    }

    // 9️⃣ 초기 상태 동기화
    updateEmailAuthButton();
    updateConsentFields();
});

