// 페이지 로딩 시 실행
document.addEventListener('DOMContentLoaded', () => {

    let uploadedFiles = [];

    /*** 시작 시간 선택지 초기화 (시/분) ***/
    initTimeSelectors();

    function initTimeSelectors() {
        const hourSelect = document.getElementById("start-hour");
        const minuteSelect = document.getElementById("start-minute");

        if (hourSelect && minuteSelect) {
            for (let h = 0; h < 24; h++) {
                const option = document.createElement("option");
                option.value = h.toString().padStart(2, "0");
                option.textContent = h.toString().padStart(2, "0");
                hourSelect.appendChild(option);
            }

            ["00", "30"].forEach(m => {
                const option = document.createElement("option");
                option.value = m;
                option.textContent = m;
                minuteSelect.appendChild(option);
            });
        }
    }

    const priceInput = document.getElementById("start-price");
    if (priceInput) {
        priceInput.addEventListener("input", validateStartPrice);
    }

    document.getElementById('submitBtn').addEventListener('click', async (e) => {
        e.preventDefault();

        console.log("uploadedFiles:", uploadedFiles);

        if (uploadedFiles.length === 0) {
            alert('최소 1장의 이미지를 등록해주세요.');
            return;
        }

        let imageUrls;
        try {
            imageUrls = await uploadFilesAndGetUrls(uploadedFiles);
            console.log("upload 성공", imageUrls);
        } catch (err) {
            console.error("upload 실패", err);
            alert('이미지 업로드 실패');
            return;
        }

        const imageDtos = imageUrls.map((img, index) => {
            return {
                filename: img.filename,
                imageUrl: img.imageUrl,
                sortOrder: index,
                isMain: index === 0 ? 1 : 0
            };
        });

        const payload = {
            title: document.getElementById('title').value,
            description: tinymce.get('descriptionEditor').getContent(),
            categoryId: parseInt(document.getElementById('categoryId').value),
            categoryPath: document.getElementById('categoryPath').textContent,
            deliveryMethod: document.querySelector('input[name="deliveryMethod"]:checked')?.value,
            mixDelivery: document.querySelector('input[name="mixDelivery"]:checked')?.value,
            feeResponsibility: document.querySelector('input[name="feeResponsibility"]:checked')?.value,
            size: document.getElementById('size').value,
            taxStatus: document.querySelector('input[name="origin"]:checked')?.value,
            startPrice: parseInt(document.getElementById('start-price').value),
            prepaidCost: parseInt(document.getElementById('prepaidCost').value) || 0,
            collectCost: parseInt(document.getElementById('collectCost').value) || 0,
            bidUnit: parseInt(document.getElementById('bidUnit').value),
            auctionStartDatetime: makeAuctionStartDatetime(),
            auctionEndDatetime: document.getElementById('end-datetime').value,
            images: imageDtos
        };

        console.log("등록내용:", payload);

        try {
            const response = await fetch('/api/items', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(payload)
            });

            if (!response.ok) throw new Error('등록실패');

            alert('✅ 등록 완료!');
            window.location.href = '/user/itemlist';
        } catch (error) {
            console.error('❌ 등록 에러:', error);
            alert('❌ 등록 실패');
        }
    });

    // 画像ファイルをサーバーにアップロードして、URLリストを取得する関数
    async function uploadFilesAndGetUrls(files) {
        if (files.length === 0) return [];

        const formData = new FormData();
        files.forEach(file => {
            formData.append('files', file);
        });

        const response = await fetch('/api/images/upload', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) throw new Error('이미지 업로드 실패');

        const data = await response.json();
        return data.images;
    }


    //경매 시작일시 만드는 함수
    function makeAuctionStartDatetime() {
        const date = document.getElementById('start-date').value;
        const hour = document.getElementById('start-hour').value;
        const minute = document.getElementById('start-minute').value;
        return `${date}T${hour}:${minute}`;
    }


    /*** 오늘 날짜 설정 ***/
    const today = new Date().toISOString().split('T')[0];
    const startDateInput = document.getElementById('start-date');
    if (startDateInput) {
        startDateInput.setAttribute('min', today);
        startDateInput.value = today;
    }

    /*** 경매 종료 날짜 자동 계산 ***/
    ['duration-select', 'start-date', 'start-hour', 'start-minute'].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.addEventListener("change", updateEndDatetime);
    });

    function updateEndDatetime() {
        const days = parseInt(document.getElementById("duration-select").value);
        const date = document.getElementById("start-date").value;
        const hour = document.getElementById("start-hour").value;
        const minute = document.getElementById("start-minute").value;
        const endInput = document.getElementById("end-datetime");
        const display = document.getElementById("end-datetime-display");

        if (!date || isNaN(days)) return;

        const start = new Date(`${date}T${hour}:${minute}`);
        const end = new Date(start);
        end.setDate(end.getDate() + days);

        const yyyy = end.getFullYear();
        const MM = String(end.getMonth() + 1).padStart(2, '0');
        const dd = String(end.getDate()).padStart(2, '0');
        const hh = String(end.getHours()).padStart(2, '0');
        const mm = String(end.getMinutes()).padStart(2, '0');

        const formatted = `${yyyy}-${MM}-${dd}T${hh}:${mm}`;
        const formattedForDisplay = `${yyyy}-${MM}-${dd} ${hh}:${mm}`;

        if (endInput) endInput.value = formatted;
        if (display) display.textContent = formattedForDisplay;
    }

    const feeDisplay = document.getElementById('currentFee');


    /*** ▶ 스텝 전환 UI ***/
    const steps = document.querySelectorAll('.step');
    const stepContents = document.querySelectorAll('.step-content');

    function showStepContent(stepNum) {
        stepContents.forEach(content => {
            content.classList.toggle('hidden', parseInt(content.dataset.step) !== stepNum);
        });
    }

    steps.forEach(step => {
        step.addEventListener('click', () => {
            const currentStep = parseInt(step.dataset.step);
            steps.forEach(s => s.classList.toggle('active', parseInt(s.dataset.step) <= currentStep));
            showStepContent(currentStep);
        });
    });

    document.querySelectorAll('.next-step-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const currentStep = parseInt(document.querySelector('.step-content:not(.hidden)').dataset.step);
            const nextStep = currentStep + 1;
            showStepContent(nextStep);
            steps.forEach(s => s.classList.toggle('active', parseInt(s.dataset.step) <= nextStep));
        });
    });

    document.querySelectorAll('.prev-step-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const currentStep = parseInt(document.querySelector('.step-content:not(.hidden)').dataset.step);
            const prevStep = currentStep - 1;
            showStepContent(prevStep);
            steps.forEach(s => s.classList.toggle('active', parseInt(s.dataset.step) <= prevStep));
        });
    });

    /*** 카테고리 3단계 연동 처리 ***/
    const parentSelect = document.getElementById('parentSelect');
    const childSelect = document.getElementById('childSelect');
    const grandchildSelect = document.getElementById('grandchildSelect');
    const pathDisplay = document.getElementById('categoryPath');


    populateSelect(parentSelect, window.categoryTree);

    function populateSelect(select, options) {
        select.innerHTML = '';

        const defaultOption = document.createElement('option');
        defaultOption.value = '';
        defaultOption.textContent = '- 선택하세요 -';
        defaultOption.disabled = true;
        select.appendChild(defaultOption);

        options.forEach((opt, index) => {
            const option = document.createElement('option');
            option.value = opt.id;
            option.textContent = opt.categoryName;
            option.dataset.children = JSON.stringify(opt.children || []);
            option.dataset.fee = opt.fee;
            select.appendChild(option);
        });

        if (options.length > 0) {
            select.selectedIndex = 0;
            select.classList.remove('hidden');
            select.disabled = false;
        }
    }

    function resetSelect(select) {
        select.innerHTML = '<option value="" disabled selected>- 선택하세요 -</option>';
        select.disabled = true;
        select.classList.add('hidden');
    }

    function updatePath() {
        const parentSelected = parentSelect.value;
        const childSelected = childSelect.value;
        const grandSelected = grandchildSelect.value;

        const parentText = parentSelect.selectedOptions[0]?.textContent || '';
        const childText = childSelect.selectedOptions[0]?.textContent || '';
        const grandText = grandchildSelect.selectedOptions[0]?.textContent || '';

        if (!parentSelected) {
            pathDisplay.textContent = '카테고리 미선택';
            document.getElementById('categoryId').value = '';
        } else if (!childSelected && !grandSelected) {
            pathDisplay.textContent = parentText;
            document.getElementById('categoryId').value = parentSelected;
        } else if (childSelected && !grandSelected) {
            pathDisplay.textContent = `${parentText} > ${childText}`;
            document.getElementById('categoryId').value = childSelected;
        } else if (grandSelected) {
            pathDisplay.textContent = `${parentText} > ${childText} > ${grandText}`;
            document.getElementById('categoryId').value = grandSelected;
        }
    }

    function updateFeeDisplay(fee) {
        const feeDisplay = document.getElementById('currentFee');
        if (fee) {
            feeDisplay.textContent = fee + '%';
        } else {
            feeDisplay.textContent = '없음';
        }
    }

    parentSelect.addEventListener('change', () => {
        const selected = parentSelect.selectedOptions[0];
        const children = JSON.parse(selected.dataset.children || '[]');
        populateSelect(childSelect, children);
        resetSelect(grandchildSelect);
        updatePath();
        updateFeeDisplay(null);
    });

    childSelect.addEventListener('change', () => {
        const selected = childSelect.selectedOptions[0];
        const children = JSON.parse(selected.dataset.children || '[]');
        populateSelect(grandchildSelect, children);
        updatePath();
        updateFeeDisplay(null);
    });

    grandchildSelect.addEventListener('change', () => {
        updatePath();
        const selected = grandchildSelect.selectedOptions[0];
        const fee = selected.dataset.fee;
        updateFeeDisplay(fee);
    });

    /*** 이미지 업로드 버튼 클릭 시 input 작동 ***/
    document.getElementById('uploadBtn').addEventListener('click', () => {
        document.getElementById('imageInput').click();
    });

    /*** 이미지 업로드 처리 및 미리보기 표시 ***/
    const imageInput = document.getElementById('imageInput');
    const previewContainer = document.getElementById('previewContainer');
    const uploadDropText = document.getElementById('uploadDropText');
    const dropArea = document.querySelector('.image-upload-box');

    function handleFiles(files) {
        files.forEach(file => {
            const reader = new FileReader();
            reader.onload = e => {
                const wrapper = document.createElement('div');
                wrapper.className = 'preview-image-wrapper';

                const img = document.createElement('img');
                img.src = e.target.result;
                img.dataset.rotate = "0";

                const del = document.createElement('button');
                del.innerText = '×';
                del.className = 'delete-btn';
                del.onclick = () => {
                    wrapper.remove();
                    if (previewContainer.children.length === 0) {
                        uploadDropText.classList.remove('hidden');
                    }
                };

                const rotate = document.createElement('button');
                rotate.innerText = '↻';
                rotate.className = 'rotate-btn';
                rotate.onclick = () => {
                    let current = parseInt(img.dataset.rotate || '0');
                    current = (current + 90) % 360;
                    img.dataset.rotate = current;
                    img.style.transform = `rotate(${current}deg)`;
                };

                wrapper.appendChild(img);
                wrapper.appendChild(del);
                wrapper.appendChild(rotate);
                previewContainer.appendChild(wrapper);
                uploadDropText.classList.add('hidden');
            };
            reader.readAsDataURL(file);
        });
    }

    dropArea.addEventListener('dragover', (e) => {
        e.preventDefault();
        dropArea.classList.add('dragover');
    });
    dropArea.addEventListener('dragleave', () => {
        dropArea.classList.remove('dragover');
    });
    dropArea.addEventListener('drop', (e) => {
        e.preventDefault();
        dropArea.classList.remove('dragover');
        const files = Array.from(e.dataTransfer.files);
        handleFiles(files);
    });

    imageInput.addEventListener('change', () => {
        const files = Array.from(imageInput.files);
        uploadedFiles.push(...files);
        handleFiles(files);
    });

    new Sortable(previewContainer, {
        animation: 150,
    });

// OPEN
    document.addEventListener('click', function (e) {
        if (e.target.closest('[data-modal]')) {
            const targetModal = e.target.closest('[data-modal]').getAttribute('data-modal');
            document.getElementById(targetModal).style.display = 'flex';
        }
    });

// CLOSE
    document.addEventListener('click', function (e) {
        if (e.target.closest('.modal-close')) {
            e.target.closest('.modal').style.display = 'none';
        }
    });


    /*** TinyMCE 에디터 초기화 ***/
    tinymce.init({
        selector: '#descriptionEditor',
        apiKey: 'ob9wjsu27rx0xebkrx4e75ca4rkqoikmr445prns70hlt3uz',
        height: 300,
        menubar: false,
        plugins: 'lists link image table code',
        toolbar: 'undo redo | bold italic underline | alignleft aligncenter alignright | bullist numlist | code',
        language: 'ko_KR'
    });


    /*** 수수료 표시 업데이트 ***/
    function updateFeeDisplay(fee) {
        const feeDisplay = document.getElementById('currentFee');
        if (!fee) {
            feeDisplay.textContent = '없음';
            feeDisplay.style.color = '#333';
        } else {
            feeDisplay.textContent = `${fee}%`;
            feeDisplay.style.color = '#c00';
        }
    }

    /*** 시작가 동작 ***/
    function validateStartPrice() {
        const priceInput = document.getElementById("start-price");
        const errorDiv = document.getElementById("start-price-error");
        const value = priceInput.value.trim();
        const num = parseInt(value, 10);

        if (value === "") {
            errorDiv.textContent = "가격을 입력해주세요.";
            return false;
        }

        if (isNaN(num)) {
            errorDiv.textContent = "숫자만 입력해주세요.";
            return false;
        }

        if (num < 1000) {
            errorDiv.textContent = "시작가는 최소 1000원 이상이어야 합니다.";
            return false;
        }

        errorDiv.textContent = "";
        return true;
    }

    /*** 선불 착불 빈칸 ***/
    function updateFeeResponsibilityDisplay() {
        const feeType = document.querySelector('input[name="feeResponsibility"]:checked')?.value;

        const prepaidWrapper = document.getElementById('prepaidCostWrapper');
        const collectWrapper = document.getElementById('collectCostWrapper');

        if (feeType === '선택부담') {
            prepaidWrapper.style.display = 'inline-flex';
            collectWrapper.style.display = 'inline-flex';
        } else if (feeType === '착불만 가능') {
            prepaidWrapper.style.display = 'none';
            collectWrapper.style.display = 'inline-flex';
        } else if (feeType === '무료') {
            prepaidWrapper.style.display = 'none';
            collectWrapper.style.display = 'none';
        }
    }

    document.querySelectorAll('input[name="feeResponsibility"]').forEach(radio => {
        radio.addEventListener('change', updateFeeResponsibilityDisplay);
    });

    document.querySelectorAll('.next-step-btn, .prev-step-btn').forEach(btn => {
        btn.addEventListener('click', function () {
            const currentStep = parseInt(document.querySelector('.step-content:not(.hidden)').dataset.step);
            if (currentStep === 3) {
                updateFeeResponsibilityDisplay();
            }
        });
    });

    updateFeeResponsibilityDisplay();
});


