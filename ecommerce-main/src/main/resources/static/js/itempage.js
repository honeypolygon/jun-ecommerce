$(document).ready(function () {
  const urlParams = new URLSearchParams(window.location.search);
  const itemId = urlParams.get('id');

  const $deliveryModal = $("#deliveryModal");
  const $closeBtn = $deliveryModal.find(".close-btn");

  const $questionModal = $("#questionModal");
  const $closeBtn2 = $questionModal.find(".close-btn");
  const $closeBtn3 = $questionModal.find(".question-btn2");

  let count = 0;
  let nextBidPrice = 0;
  let addUnit = 1000;
  let currentProductSeq = null;

  let loginUserId = null;
  let id = null;

  let userIp = null;
  let bidHistoryData = [];
  let currentBidPage = 1;
  const bidsPerPage = 10;
  let isAuthenticated = false;
  let isPagePopulated = false;

  let loadedImages = [];
  let thumbCurrentIndex = 0;
  const imagesPerPage = 4;

  let sellerId = null;

  // 사용자 IP 받아오기
  fetch("/api/bid/ip")
    .then(res => res.text())
    .then(ip => {
      console.log("📡 사용자 IP:", ip);
      // 필요한 경우 이 값을 DTO에 넣어 입찰 시 함께 보냄
    })
    .catch(err => {
      console.warn("IP 정보 가져오기 실패:", err);
    });

  fetch('/api/user/me')
    .then(res => {
      const contentType = res.headers.get("content-type") || "";
      if (!res.ok || !contentType.includes("application/json")) {
        return null;
      }
      return res.json();
    })
    .then(data => {
      if (data && data.authenticated) {
        loginUserId = data.userId;
        id = data.id;
        isAuthenticated = true;
        console.log("로그인된 사용자:", loginUserId);
      }
    })
    .catch(err => {
      console.error("/api/user/me 호출 실패:", err.message);
    });

  function populateItemPage(item) {
    if (isPagePopulated) return;
    isPagePopulated = true;

    currentProductSeq = item.id;
    addUnit = Number(item.bidUnit) || 1000;
    sellerId = item.userId;


    $(".title").text(item.title);
    $("#endTimeCountdown").text(item.auctionEndDatetime);
    $(".auction-number").empty().text(item.auctionCode);
    $(".bid-number").text(item.viewCount);
    $(".bid-money").text(item.bidUnit.toLocaleString() + "원");
    $(".product-description").html(item.description);
    $(".categoryPath a").text(item.categoryPath);
    $(".modal-userid").text(loginUserId ? loginUserId : "guest");
    $("#auctionNumber-modal").text(item.auctionCode);
    $("#deliveryMethod").text(item.deliveryMethod);

    fetch(`/api/bid/highest/${item.id}`)
      .then(res => res.ok ? res.json() : Promise.reject())
      .then(data => {
        const highestPrice = Number(data?.bidPrice) ?? Number(item.startPrice) ?? 0;
        addUnit = Number(item.bidUnit) || 1000;

        nextBidPrice = highestPrice + addUnit;
        count = nextBidPrice;

        $(".currentPrice span").text(highestPrice.toLocaleString() + "원");
        $(".hopePrice").val(count.toLocaleString() + "원");

        // 예상 구매가 관련 값들 렌더링도 여기서 한 번에 처리
        const commPrice = Math.floor(count * 0.099);
        const totalPrice = count + commPrice;

        $(".commPrice").text(commPrice.toLocaleString());
        $(".totalPrice").text(totalPrice.toLocaleString());
        $(".display-hope-price").text(count.toLocaleString());

      })

      .catch(() => {
        const fallback = item.startPrice ?? 0;
        addUnit = Number(item.bidUnit) || 1000;

        nextBidPrice = fallback + addUnit;
        count = nextBidPrice;

        $(".currentPrice span").text(fallback.toLocaleString() + "원");
        $(".hopePrice").val(count.toLocaleString() + "원");

        const commPrice = Math.floor(count * 0.099);
        const totalPrice = count + commPrice;

        $(".commPrice").text(commPrice.toLocaleString());
        $(".totalPrice").text(totalPrice.toLocaleString());
        $(".display-hope-price").text(count.toLocaleString());
      })
      .finally(() => {
        checkWishlistStatus();
      });

    fetch(`/api/bid/summary/${itemId}`)
      .then(res => res.json())
      .then(data => {
        $(".bidPrice").text(data.bidPrice.toLocaleString());
        $(".commPrice").text(data.commPrice.toLocaleString());
        $(".totalPrice").text(data.totalPrice.toLocaleString());
      });

    fetch(`/api/bid/${item.id}/count`)
      .then(res => res.json())
      .then(count => $(".bid-number").text(count))
      .catch(err => console.error("입찰 수 불러오기 실패:", err));

    fetch(`/api/images/item/${item.id}/all`)
      .then(res => res.json())
      .then(images => {
        if (!images || images.length === 0) {
          return;
        }

        // 메인 슬라이드 이미지 출력
        const imageList = images.map(img =>
          `<li><img src="${img.imageUrl}" alt="상품 이미지"></li>`
        ).join('');
        $(".slide-images").html(imageList);

        // 썸네일 컨테이너 뼈대만 먼저 그리기
        $(".subImage-wrapper").html(`
      <div class="thumb-left"><i class="ri-arrow-left-s-line"></i></div>
         <div class="subImage-viewport">
          <div class="subImage-track"></div>
        </div>
      <div class="thumb-right"><i class="ri-arrow-right-s-line"></i></div>
    `);

        // 상세 하단 이미지 출력
        const detailImages = images.map(img =>
          `<img src="${img.imageUrl}" class="mt-5">`
        ).join('');
        $(".pdImageBox").html(detailImages);

        // 이미지 저장 후 렌더링 호출
        loadedImages = images;
        renderThumbnailImages();
        updateThumbnailPosition(); // (슬라이드 위치 초기화)

        rebindSlideEvents();  // 기존 슬라이드 기능 있으면 유지
      })
      .catch(err => {
        console.error("이미지 불러오기 실패:", err);
      });

    renderInquiryList(item.auctionCode);

  }
  $(document).on("click", ".bid", function () {
    if (!loginUserId) {
      alert("로그인이 필요한 페이지입니다.");
      return;
    }

    if (loginUserId === sellerId) {
      alert("본인이 등록한 상품에는 입찰할 수 없습니다.");
      return;
    }

    const currentPriceText = $(".currentPrice span").text().replace(/[^\d]/g, "");
    const currentPrice = Number(currentPriceText);

    const hopePriceText = $(".hopePrice").val().replace(/[^\d]/g, "");
    const hopePrice = Number(hopePriceText);

    if (hopePrice <= currentPrice) {
      alert("현재가보다 높은 금액을 입력해주세요.");
      return;
    }

    count = hopePrice;
    $(".bidModalHopePrice span").text(count.toLocaleString() + "원");
    $("#bidModal").show();
  });

  //썸네일 슬라이드
  function renderThumbnailImages() {
    const thumbs = loadedImages.map(img =>
      `<img src="${img.imageUrl}" class="img-thumbnail" width="60">`
    ).join('');
    $(".subImage-track").html(thumbs);
  }

  function updateThumbnailPosition() {
    const thumbnailWidth = 70;
    $('.subImage-track').css('transform', `translateX(-${thumbCurrentIndex * thumbnailWidth}px)`);
  }

  $(document).on('click', '.thumb-left', function () {
    if (thumbCurrentIndex > 0) {
      thumbCurrentIndex--;
      updateThumbnailPosition();
    }
  });

  // 오른쪽 버튼
  $(document).on('click', '.thumb-right', function () {
    if (thumbCurrentIndex + imagesPerPage < loadedImages.length) {
      thumbCurrentIndex++;
      updateThumbnailPosition();
    }
  });

  function rebindSlideEvents() {
    $('.subImage-track img').on('click', function () {
      const index = $(this).index();
      $(".slide-images li").removeClass("active");
      $(".slide-images li").eq(index).addClass("active");
    });
  }

  $(document).on('click', '.subImage-track img', function () {
    const selectedImageUrl = $(this).attr('src');
    $(".slide-images").html(`<li><img src="${selectedImageUrl}" alt="메인 이미지"></li>`);
  });

  //증가버튼
  $(".increase").on('click', function () {
    if (!count || count < nextBidPrice) {
      count = nextBidPrice;
    }
    count += addUnit;
    $(".hopePrice").val(count.toLocaleString() + "원");

    const commPrice = Math.floor(count * 0.099);
    const totalPrice = count + commPrice;
    $(".commPrice").text(commPrice.toLocaleString());
    $(".totalPrice").text(totalPrice.toLocaleString());
    $(".display-hope-price").text(count.toLocaleString());
  });
  //감소버튼
  $(".decrease").on('click', function () {
    if (count - addUnit >= nextBidPrice) {
      count -= addUnit;
      $(".hopePrice").val(count.toLocaleString() + "원");

      const commPrice = Math.floor(count * 0.099);
      const totalPrice = count + commPrice;
      $(".commPrice").text(commPrice.toLocaleString());
      $(".totalPrice").text(totalPrice.toLocaleString());
      $(".display-hope-price").text(count.toLocaleString());
    }
  });

  $(".hopePrice").on("input", function () {
    const raw = $(this).val().replace(/[^\d]/g, "");
    count = Number(raw) || 0;
    $(this).val(count.toLocaleString() + "원");

    const commPrice = Math.floor(count * 0.099);
    const totalPrice = count + commPrice;

    $(".commPrice").text(commPrice.toLocaleString());
    $(".totalPrice").text(totalPrice.toLocaleString());
    $(".display-hope-price").text(count.toLocaleString());
  });


  function checkWishlistStatus() {
    if (!id || !itemId) return;
    fetch(`/api/wishlist/check?userId=${id}&itemId=${itemId}`)
      .then(res => res.json())
      .then(data => {
        const $heart = $(".wishlist-btn > i");
        data ? $heart.addClass("colorHeart") : $heart.removeClass("colorHeart");
      })
      .catch(err => console.error("관심상품 상태 확인 실패:", err));
  }

  $(".bidbtn").on("click", function () {
    $.ajax({
      url: "/api/bid",
      method: "POST",
      contentType: "application/json",
      data: JSON.stringify({
        productSeq: currentProductSeq,
        userId: id,
        bidPrice: count,
        userName: loginUserId,
        ip: userIp
      }),
      success: function () {
        alert("입찰 완료!");
        $("#bidModal").hide();
        location.reload();
      },
      error: function () {
        alert("입찰 실패. 다시 시도해주세요.");
      }
    });
  });

  $(".bidModalButton .cancelbtn, .close-btn").on("click", function () {
    $(this).closest(".modal").hide();
  });

  $("#openBidHistoryBtn").on("click", function () {
    $("#bidHistoryModal").show();
    fetch(`/api/bid/${currentProductSeq}/joined`)
      .then(res => res.json())
      .then(data => {
        bidHistoryData = data;
        currentBidPage = 1;
        renderBidHistoryPage(currentBidPage);
        renderBidPagination();
      });
  });

  function renderBidHistoryPage(page) {
    const tableBody = $("#bidHistoryTable").empty();
    const start = (page - 1) * bidsPerPage;
    const end = start + bidsPerPage;
    const pageData = bidHistoryData.slice(start, end);

    if (!pageData.length) return tableBody.html("<tr><td colspan='4'>입찰 기록이 없습니다.</td></tr>");

    pageData.forEach(entry => {
      tableBody.append(`
        <tr>
          <td>${new Date(entry.bidDtm).toLocaleString()}</td>
          <td>${entry.userId}</td>
          <td>${Number(entry.bidPrice).toLocaleString()}원</td>
          <td>${entry.bidUserIp || '-'}</td>
        </tr>
      `);
    });
  }

  // 관심상품 등록/해제
  $(document).on('click', '.wishlist-btn', function () {
    if (!id || !itemId) {
      alert("로그인이 필요한 기능입니다.");
      return;
    }

    const $heart = $(this).find("i");
    const isLiked = $heart.hasClass("colorHeart");

    if (isLiked) {
      // 찜 해제 (삭제)
      fetch("/api/wishlist/delete", {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify({ userId: id, itemId: Number(itemId) })
      })
        .then(res => {
          if (!res.ok) throw new Error("서버 응답 실패");
          $heart.removeClass("colorHeart");
        })
        .catch(err => {
          console.error("찜 해제 실패:", err);
          alert("찜 해제 중 오류가 발생했습니다.");
        });
    } else {
      // 찜 등록
      fetch("/api/wishlist", {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify({ userId: id, itemId: Number(itemId) })
      })
        .then(res => {
          if (!res.ok) throw new Error("서버 응답 실패");
          $heart.addClass("colorHeart");
        })
        .catch(err => {
          console.error("찜 등록 실패:", err);
          alert("찜 등록 중 오류가 발생했습니다.");
        });
    }
  });

  //배송 정보 모달
  $(document).on("click", ".deliInfo", function (e) {
    e.preventDefault();
    $deliveryModal.fadeIn(200);
  });

  // 닫기 버튼 이벤트
  $closeBtn.on("click", function () {
    $deliveryModal.fadeOut(200);
  });

  // 모달 외부 클릭 시 닫기
  $(window).on("click", function (e) {
    if ($(e.target).is($deliveryModal)) {
      $deliveryModal.fadeOut(200);
    }
  });

  // 문의하기 모달
  $(document).on("click", ".btn-question", function (e) {
    e.preventDefault();
    $questionModal.fadeIn(200);
  });
  // 문의하기 닫기 버튼 이벤트
  $closeBtn2.on("click", function () {
    $questionModal.fadeOut(200);
  });
  $closeBtn3.on("click", function () {
    $questionModal.fadeOut(200);
  });

  // 문의하기 모달 외부 클릭 시 닫기
  $(window).on("click", function (e) {
    if ($(e.target).is($questionModal)) {
      $questionModal.fadeOut(200);
    }
  });


  function renderBidPagination() {
    const totalPages = Math.ceil(bidHistoryData.length / bidsPerPage);
    const pageBlockSize = 5;
    const currentBlock = Math.floor((currentBidPage - 1) / pageBlockSize);
    const startPage = currentBlock * pageBlockSize + 1;
    const endPage = Math.min(startPage + pageBlockSize - 1, totalPages);


    let html = `<li><a href="#" class="bid-first"><i class="ri-arrow-left-double-line arrow"></i></a></li>`;

    for (let i = startPage; i <= endPage; i++) {
      html += `<li><a href="#" class="${i === currentBidPage ? 'act' : ''}" data-page="${i}">${i}</a></li>`;
    }

    html += `<li><a href="#" class="bid-last"><i class="ri-arrow-right-double-line arrow"></i></a></li>`;
    $("#bidPagination").html(html);

    $("#bidPagination a[data-page]").on("click", function (e) {
      e.preventDefault();
      currentBidPage = parseInt($(this).data("page"));
      renderBidHistoryPage(currentBidPage);
      renderBidPagination();
    });

    $("#bidPagination .bid-first").on("click", function (e) {
      e.preventDefault();
      currentBidPage = 1;
      renderBidHistoryPage(currentBidPage);
      renderBidPagination();
    });

    $("#bidPagination .bid-last").on("click", function (e) {
      e.preventDefault();
      currentBidPage = totalPages;
      renderBidHistoryPage(currentBidPage);
      renderBidPagination();
    });
  }

  window.onclick = function (event) {
    if (event.target.id === "bidHistoryModal") {
      $("#bidHistoryModal").hide();
    }
  };

  fetch(`/api/items/${itemId}`)
    .then((res) => res.json())
    .then((data) => {
      populateItemPage(data);

      // 종료 여부 바로 체크
      const now = new Date().getTime();
      const endTime = new Date(data.auctionEndDatetime).getTime();
      if (now >= endTime) {
        $("#bidBtn").prop("disabled", true).addClass("btn-gray").text("입찰 마감");
      }

      const countDownDate = endTime;
      const countdown = setInterval(function () {
        const now = new Date().getTime();
        const diff = countDownDate - now;

        if (diff < 0) {
          clearInterval(countdown);
          $("#endTimeCountdown").html(
            "<p style='color: red; font-weight: bold;'>입찰시간이 종료되었습니다.</p>"
          );
          $("#bidBtn").prop("disabled", true).addClass("btn-gray").text("입찰 마감");
          return;
        }

        const day = Math.floor(diff / (1000 * 60 * 60 * 24));
        const hour = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
        const minute = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
        const second = Math.floor((diff % (1000 * 60)) / 1000);

        $("#endTimeCountdown").html(
          `<p style='color: red; font-weight: bold;'>${day}일 ${hour}시 ${minute}분 ${second}초</p>`
        );
      }, 1000);
    });

  // 문의하기 모달
  $(".question-btn1").on("click", function () {
    const productCode = $("#auctionNumber-modal").text().trim();
    const inquiryType = $("input[name='inquiryType']:checked").val();
    const inquiryForm = $("input[name='inquiryForm']:checked").val();
    const title = $("input[placeholder='제목을 입력하세요']").val().trim();
    const content = $("textarea").val().trim();

    if (!title || !content) {
      alert("제목과 내용을 모두 입력해주세요.");
      return;
    }

    const inquiryData = {
      productCode,
      inquiryType,
      inquiryForm,
      title,
      content,
      userId: id ?? 0 // 로그인 안 되어 있으면 userId = 0 (게스트)
    };

    fetch("/api/inquiry", {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(inquiryData)
    })
      .then(res => {
        if (!res.ok) throw new Error("등록 실패");
        return res.text();
      })
      .then(msg => {
        alert(msg); // "문의가 등록되었습니다."
        $questionModal.fadeOut(200);
        location.reload();
      })
      .catch(err => {
        console.error("문의 등록 실패:", err);
        alert("문의 등록 중 오류가 발생했습니다.");
      });
  });


  function renderInquiryList(productCode) {
    fetch(`/api/inquiry/${productCode}`)
      .then(res => res.json())
      .then(data => {
        const $body = $(".inquiry-list-body").empty();

        if (!data.length) {
          $body.append(`<tr><td colspan="5" style="text-align:center;">등록된 문의가 없습니다.</td></tr>`);
          return;
        }

        data.forEach((q, index) => {
          const isPrivate = q.inquiryForm === "private";
          const canView = loginUserId === q.userId || q.userId === 0;
          const inquiryTypeMap = {
            product: "상품 관련",
            delivery: "배송 문의",
            etc: "기타"
          };

          $body.append(`
          <tr>
            <td>${index + 1}</td>
            <td>${inquiryTypeMap[q.inquiryType] ?? q.inquiryType}</td>
            <td>${isPrivate && !canView ? "<i style='color:gray'>비공개 문의입니다.</i>" : q.title}</td>
            <td>${q.userId === 0 ? "guest" : (q.userIdStr ?? q.userId)}</td>
            <td>${new Date(q.createDtm).toLocaleDateString()}</td>
          </tr>
        `);
        });
      })
      .catch(err => {
        console.error("문의 목록 불러오기 실패:", err);
      });
  }


});