$(function () {
  let itemsPerPage = 20;
  let currentPage = 1;
  let allItems = [];
  let currentCategory = "ALL";
  let currentSortedItems = [];

  let loginUserId = null;
  let id = null;
  let wishedItemIds = new Set();

  // 유저 인증 및 찜 목록 불러오기
  fetch('/api/user/me',{
    method: 'GET',
    credentials: 'incloud'
  })
    .then(res => {
      const contentType = res.headers.get("content-type");
      if (contentType && contentType.includes("application/json")) {
        return res.json();
      } else {
        throw new Error("응답이 JSON이 아님");
      }
    })
    .then(data => {
      if (data.authenticated) {
        loginUserId = data.userId;
        id = data.id;
        return fetch(`/api/wishlist/my?userId=${id}`,{
          method: 'GET',
          credentials: 'include'
        });
      } else {
        throw new Error("비로그인 상태");
      }
    })
    .then(res => res.json())
    .then(list => {
      wishedItemIds = new Set(list);
    })
    .catch(() => { });

  // 뷰타입 전환
  $('.list-btn').on('click', function (e) {
    e.preventDefault();
    const viewType = $(this).data('view');
    $('.list-btn').removeClass('act fill');
    $(this).addClass('act fill');
    $('#row').toggleClass('list-view', viewType === 'list');
    $('#row').toggleClass('grid-view', viewType !== 'list');
    renderItem(currentCategory);
  });

  // 아이템 데이터 로딩 (진행중 상품 필터링 포함)
  $.getJSON("/api/items", function (rs) {
    allItems = rs;

    fetch("/api/items/summary")
      .then(res => res.json())
      .then(summaryList => {
        const summaryMap = new Map(summaryList.map(item => [item.id, item]));

        allItems.forEach(item => {
          const summary = summaryMap.get(item.id);
          if (summary) {
            item.startPrice = summary.highestBidPrice ?? item.startPrice;
            item.bidCount = summary.bidCount;
          }
        });

        // 진행중 상품만 필터링: 경매 종료시간이 현재시간 이후인 상품만 남김
        const now = new Date().getTime();
        allItems = allItems.filter(item => new Date(item.auctionEndDatetime).getTime() > now);
        currentSortedItems = [...allItems];
        $('#selector').val('신규경매순').trigger('change');
      })
      .catch(() => {
        // summary API 실패시에도 필터링 적용
        const now = new Date().getTime();
        allItems = allItems.filter(item => new Date(item.auctionEndDatetime).getTime() > now);
        currentSortedItems = [...allItems];
      });
  });


  // 정렬 처리
  $('#selector').on('change', function () {
    const selected = $(this).val();

    if (selected === '마감임박순') {
      currentSortedItems.sort((a, b) =>
        new Date(a.auctionEndDatetime) - new Date(b.auctionEndDatetime)
      );
    } else if (selected === '인기경매순') {
      currentSortedItems.sort((a, b) => (b.bidCount || 0) - (a.bidCount || 0));
    } else if (selected === '신규경매순') {
      currentSortedItems.sort((a, b) =>
        new Date(b.createDtm) - new Date(a.createDtm)
      );
    } else if (selected === '높은가격순') {
      currentSortedItems.sort((a, b) => (b.startPrice || 0) - (a.startPrice || 0));
    } else if (selected === '낮은가격순') {
      currentSortedItems.sort((a, b) => (a.startPrice || 0) - (b.startPrice || 0));
    }

    currentPage = 1;
    renderItem(currentCategory);
    renderPagination();
  });

  // 페이지당 아이템 수 변경
  $('#itemsPerPageSelector').on('change', function () {
    itemsPerPage = parseInt($(this).val());
    currentPage = 1;
    renderItem(currentCategory);
    renderPagination();
  });

  //페이지네이션
  function renderPagination() {
    const totalItems = currentSortedItems.length;
    const totalPages = Math.ceil(totalItems / itemsPerPage);
    const pageBlockSize = 5;
    const currentBlock = Math.floor((currentPage - 1) / pageBlockSize);
    const startPage = currentBlock * pageBlockSize + 1;
    const endPage = Math.min(startPage + pageBlockSize - 1, totalPages);

    let paginationHTML = `
      <li><a href="#" class="first"><i class="ri-arrow-left-double-line arrow"></i></a></li>
      <li><a href="#" class="prev"><i class="ri-arrow-left-s-line arrow"></i></a></li>
    `;

    for (let i = startPage; i <= endPage; i++) {
      paginationHTML += `
        <li><a href="#" class="${i === currentPage ? 'act' : ''}" data-page="${i}">${i}</a></li>
      `;
    }

    paginationHTML += `
      <li><a href="#" class="next"><i class="ri-arrow-right-s-line arrow"></i></a></li>
      <li><a href="#" class="last"><i class="ri-arrow-right-double-line arrow"></i></a></li>
    `;

    $('#pagination').html(paginationHTML);

    $('#pagination').off('click').on('click', 'a', function (e) {
      e.preventDefault();
      const $this = $(this);
      const target = $this.attr('class');
      const page = parseInt($this.data('page'));

      if (target.includes('first')) currentPage = 1;
      else if (target.includes('prev') && startPage > 1) currentPage = startPage - 1;
      else if (target.includes('next') && endPage < totalPages) currentPage = endPage + 1;
      else if (target.includes('last')) currentPage = totalPages;
      else if (!isNaN(page)) currentPage = page;

      renderItem();
      renderPagination();
    });
  }

  // 동적 이벤트 바인딩: 그리드 모드 하트
  $(document).on('click', '.wishlist-icon', function () {
    const itemId = $(this).data('item-id');
    handleWishlistToggle(itemId, $(this).find('i'));
  });

  // 리스트 모드 하트
  $(document).on('click', '.wishlist-btn', function () {
    const itemId = $(this).data('item-id');
    handleWishlistToggle(itemId, $(this).find('i'));
  });

  // 실제 찜 토글 처리
  function handleWishlistToggle(itemId, $icon) {
    if (!id || !itemId) {
      alert("로그인이 필요한 기능입니다.");
      return;
    }
    const isLiked = $icon.hasClass("colorHeart");
    const url = isLiked ? '/api/wishlist/delete' : '/api/wishlist';
    fetch(url, {
      method: 'POST',
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: id, itemId })
    }).then(res => {
      if (!res.ok) throw new Error();
      $icon.toggleClass("colorHeart", !isLiked);
    }).catch(() => alert("처리 실패"));
  }


  // 렌더링 함수 (카드 출력)
  function renderItem(cate) {
    currentCategory = cate;
    const filteredItems = cate === 'ALL' ? currentSortedItems : currentSortedItems.filter(item => item.category === cate);
    $('.total-itemcount').text(filteredItems.length);

    const start = (currentPage - 1) * itemsPerPage;
    const end = start + itemsPerPage;
    const itemsToRender = filteredItems.slice(start, end);
    const isListView = $('#row').hasClass('list-view');
    const defaultImg = '/images/productImage/product/default.jpg';

  

    const fetchPromises = itemsToRender.map(item =>
      fetch(`/api/images/item/${item.id}/main`)
        .then(res => res.ok ? res.json() : null)
        .then(img => {
          const imgSrc = (img?.imageUrl && img.imageUrl.trim() !== '')
            ? img.imageUrl
            : (img?.filename && img.filename.trim() !== ''
              ? `/uploads/${img.filename}`
              : defaultImg);
          return { ...item, imgSrc };
        })
        .catch(() => ({ ...item, imgSrc: defaultImg }))
    );

    Promise.all(fetchPromises).then(results => {
      $('#row').empty();

      results.forEach(item => {
        const card = `
<div class="${isListView ? 'imagelist-box' : 'col-md-3 col-12 imagelist-box'}" data-item-id="${item.id}">
  <div class="imgbox">
    <a href="/user/itempage?id=${item.id}" class="imginner">
      <img src="${item.imgSrc}" alt="${item.title}">
    </a>
    ${!isListView ? `
      <div class="wishlist-icon" data-item-id="${item.id}">
        <i class="ri-heart-fill ${wishedItemIds.has(item.id) ? 'colorHeart' : ''}"></i>
      </div>
    ` : ''}
  </div>
  <div class="textbox">
    <p class="pd-desc">${item.title}</p>
    <p class="pd-price"><span class="price">${item.startPrice?.toLocaleString() ?? '0'}</span> 원</p>
    <p class="pd-infor">
      <span>입찰 </span>${item.bidCount || 0}<span>회</span>
      <span class="wall"> I </span> 
      <i class="ri-timer-line timer"></i> 
      <span class="remain-time" data-end="${item.auctionEndDatetime}">계산중...</span>
    </p>
    <p class="pd-seller">판매자 : ${item.userId}</p>
  </div>
  ${isListView ? `
    <div class="actionbox">
      <a href="/user/itempage?id=${item.id}" class="detail-btn">상세보기</a>
      <button class="wishlist-btn" type="button" data-item-id="${item.id}">
        <i class="ri-heart-3-fill ${wishedItemIds.has(item.id) ? 'colorHeart' : ''}"></i> 관심상품 등록
      </button>
    </div>
  ` : ''}
</div>`;
        $('#row').append(card);
      });

      startCountdown();
    });
  }

  // 검색 시에도 진행중 상품 필터 유지
  $('.searchtext').on('keyup', function () {
    const keyword = $(this).val().trim().toLowerCase();
    const now = new Date().getTime();

    const filtered = allItems.filter(item => {
      return item.title.toLowerCase().includes(keyword)
        && new Date(item.auctionEndDatetime).getTime() > now;
    });

    currentSortedItems = filtered;
    currentPage = 1;
    renderItem("ALL");
    renderPagination();
  });



  // 실시간 카운트다운 (일/시간 단위)
  function startCountdown() {
  $(".remain-time").each(function () {
    const $this = $(this);
    const endTimeStr = $this.data("end");
    const endTime = new Date(endTimeStr).getTime();

    function update() {
      const now = new Date().getTime();
      const diff = endTime - now;

      if (diff <= 0) {
        $this.text("입찰 마감");
        return;
      }

      const totalHours = Math.floor(diff / (1000 * 60 * 60));
      const totalMinutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
      const day = Math.floor(totalHours / 24);
      const hour = totalHours % 24;

      if (day >= 1) {
        $this.text(`${day}일 ${hour}시간`);
      } else if (totalHours <= 1) {
        $this.html(`<span style="color:#ff0000; font-weight:bold; font-size:18px;">${hour}시간 ${totalMinutes}분</span>`);
        $this.find('span').fadeTo(200, 0.5).fadeTo(200, 1.0);
      } else {
        $this.html(`<span style="color:red; font-weight:bold;">${hour}시간 ${totalMinutes}분</span>`);
        $this.find('span').fadeTo(200, 0.5).fadeTo(200, 1.0);
      }
    }

    update();
    setInterval(update, 1000);
  });
}

});