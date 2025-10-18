$(function () {
  let itemsPerPage = 20;
  let currentPage = 1;
  let allItems = [];
  let currentSortedItems = [];
  let loginUserId = null;
  let id = null;

  // 로그인 사용자 정보 로딩
  fetch('/api/user/me')
    .then(res => res.json())
    .then(data => {
      if (data.authenticated) {
        loginUserId = data.userId;
        id = data.id;
      }
    })
    .catch(() => { });

  // 지난 경매 + summary 데이터 로딩
  $.getJSON("/api/auctions/past", function (rs) {
    allItems = rs.map(item => ({
      ...item,
      startPrice: item.finalPrice,
      auctionEndDatetime: item.endDtm
    }));

    // summary 정보 추가 fetch
    fetch("/api/items/summary")
      .then(res => res.json())
      .then(summaryList => {
        const summaryMap = new Map(summaryList.map(item => [item.id, item]));
        allItems.forEach(item => {
          const summary = summaryMap.get(item.id);
          if (summary) {
            item.bidCount = summary.bidCount;
            item.finalPrice = summary.highestBidPrice ?? item.finalPrice;
            item.startPrice = item.finalPrice;
          }
        });

        currentSortedItems = [...allItems];
        $('#selector').val('인기경매순').trigger('change');
      })
      .catch(() => {
        currentSortedItems = [...allItems];
        $('#selector').val('인기경매순').trigger('change');
      });
  });

  // 정렬
  $('#selector').on('change', function () {
    const selected = $(this).val();
    if (selected === '인기경매순') {
      currentSortedItems.sort((a, b) => (b.bidCount || 0) - (a.bidCount || 0));
    } else if (selected === '높은가격순') {
      currentSortedItems.sort((a, b) => b.startPrice - a.startPrice);
    } else if (selected === '낮은가격순') {
      currentSortedItems.sort((a, b) => a.startPrice - b.startPrice);
    }

    currentPage = 1;
    renderItem();
    renderPagination();
  });

  // 페이지당 개수
  $('#itemsPerPageSelector').on('change', function () {
    itemsPerPage = parseInt($(this).val());
    currentPage = 1;
    renderItem();
    renderPagination();
  });

  // 뷰타입 전환
  $('.list-btn').on('click', function (e) {
    e.preventDefault();
    const viewType = $(this).data('view');
    $('.list-btn').removeClass('act fill');
    $(this).addClass('act fill');
    $('#row').toggleClass('list-view', viewType === 'list');
    $('#row').toggleClass('grid-view', viewType !== 'list');
    renderItem();
  });

  // 렌더링 함수
  function renderItem() {
    const start = (currentPage - 1) * itemsPerPage;
    const end = start + itemsPerPage;
    const itemsToRender = currentSortedItems.slice(start, end);
    const isListView = $('#row').hasClass('list-view');
    const defaultImg = '/images/productImage/product/default.jpg';

    $('.total-itemcount').text(currentSortedItems.length);
    $('#row').empty();

    const fetchPromises = itemsToRender.map(item =>
      fetch(`/api/images/item/${item.id}/main`)
        .then(res => res.ok ? res.json() : null)
        .then(img => ({
          ...item,
          imgSrc: img?.imageUrl ? img.imageUrl : defaultImg
        }))
        .catch(() => ({
          ...item,
          imgSrc: defaultImg
        }))
    );

    Promise.all(fetchPromises).then(results => {
      results.forEach(item => {
        const card = `
          <div class="${isListView ? 'imagelist-box' : 'col-md-3 col-12 imagelist-box'}" data-item-id="${item.id}">
            <div class="imgbox">
              <a href="/user/itempage?id=${item.id}" class="imginner">
                <img src="${item.imgSrc}" alt="${item.title}">
              </a>
            </div>
            <div class="textbox">
              <p class="pd-desc">${item.title}</p>
              <p class="pd-price"><strong>낙찰가:</strong> <span class="price">${item.startPrice?.toLocaleString() ?? '0'}</span> 원</p>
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
              </div>` : ''}
          </div>
        `;
        $('#row').append(card);
      });
      startCountdown();
    });
  }

  // 카운트다운
  function startCountdown() {
    $(".remain-time").each(function () {
      const $this = $(this);
      const endTime = new Date($this.data("end")).getTime();

      function update() {
        const now = new Date().getTime();
        const diff = endTime - now;

        if (diff <= 0) {
          $this.addClass("text-red").text("입찰 마감");
          clearInterval($this.data("timer"));
          return;
        }

        const day = Math.floor(diff / (1000 * 60 * 60 * 24));
        const hour = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
        $this.text(`${day}일 ${hour}시간`);
      }

      update();
      const timerId = setInterval(update, 1000);
      $this.data("timer", timerId);
    });
  }

  // 검색 필터 (디바운싱 적용)
  let searchTimer;
  $('.searchtext').on('keyup', function () {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(function () {
      const keyword = $('.searchtext').val().trim().toLowerCase();
      const filtered = allItems.filter(item => item.title.toLowerCase().includes(keyword));
      currentSortedItems = filtered;
      currentPage = 1;
      renderItem();
      renderPagination();
    }, 300);
  });

  // 페이지네이션
  function renderPagination() {
    const totalItems = currentSortedItems.length;
    const totalPages = Math.ceil(totalItems / itemsPerPage);
    const pageBlockSize = 5;
    const currentBlock = Math.floor((currentPage - 1) / pageBlockSize);
    const startPage = currentBlock * pageBlockSize + 1;
    const endPage = Math.min(startPage + pageBlockSize - 1, totalPages);

    let html = `
      <li><a href="#" class="first"><i class="ri-arrow-left-double-line arrow"></i></a></li>
      <li><a href="#" class="prev"><i class="ri-arrow-left-s-line arrow"></i></a></li>`;

    for (let i = startPage; i <= endPage; i++) {
      html += `<li><a href="#" class="${i === currentPage ? 'act' : ''}" data-page="${i}">${i}</a></li>`;
    }

    html += `
      <li><a href="#" class="next"><i class="ri-arrow-right-s-line arrow"></i></a></li>
      <li><a href="#" class="last"><i class="ri-arrow-right-double-line arrow"></i></a></li>`;

    $('#pagination').html(html);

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
});