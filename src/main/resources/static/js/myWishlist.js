$(document).ready(function () {
  let userId = null;
  let wishlistItems = [];
  const itemsPerPage = 10;
  let currentPage = 1;

  // 로그인 유저 정보 가져오기
  fetch('/api/user/me')
    .then(res => res.json())
    .then(data => {
      if (data.authenticated) {
        userId = data.id;
        console.log("로그인한 사용자 ID:", userId);
        loadWishlist(userId);
      } else {
        alert("로그인이 필요합니다.");
      }
    })
    .catch(err => console.error("유저 정보 조회 실패:", err));

  // 관심물품 목록 전체 불러오기
  function loadWishlist(userId) {
    fetch(`/api/wishlist/wishlist/${userId}`)
      .then(res => res.json())
      .then(items => {
        wishlistItems = items || [];
        renderWishlistPage(1);
      })
      .catch(err => console.error("관심물품 불러오기 실패:", err));
  }

  // 페이지별 관심물품 렌더링
  function renderWishlistPage(page) {
    currentPage = page;
    const start = (page - 1) * itemsPerPage;
    const currentItems = wishlistItems.slice(start, start + itemsPerPage);
    const tbody = $('#ongoingBidsTable tbody');
    tbody.empty();

    if (currentItems.length === 0) {
      tbody.append('<tr><td colspan="4">관심 등록한 상품이 없습니다.</td></tr>');
      return;
    }

    currentItems.forEach((item, index) => {
      const priceStr = item.currentPrice != null ? item.currentPrice.toLocaleString() + " 원" : "-";
      const createDateStr = item.createDtm != null
        ? item.createDtm.replace('T', ' ').substring(0, 16)
        : "-";

      const row = `
        <tr>
          <td>${start + index + 1}</td>
          <td>${item.title}</td>
          <td>${priceStr}</td>
          <td>${createDateStr}</td>
        </tr>
      `;
      tbody.append(row);
    });

    renderPagination({
      wrapperId: "wishlistPagination",
      currentPage: page,
      itemsPerPage,
      totalItems: wishlistItems.length,
      onPageChange: renderWishlistPage
    });
  }

  // 블럭형 페이지네이션
  function renderPagination({ wrapperId, currentPage, itemsPerPage, totalItems, onPageChange }) {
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

    $(`#${wrapperId}`).html(paginationHTML);

    $(`#${wrapperId}`).off('click').on('click', 'a', function (e) {
      e.preventDefault();
      const target = $(this).attr('class');
      const page = parseInt($(this).data('page'));
      let newPage = currentPage;

      if (target.includes('first')) newPage = 1;
      else if (target.includes('prev') && startPage > 1) newPage = startPage - 1;
      else if (target.includes('next') && endPage < totalPages) newPage = endPage + 1;
      else if (target.includes('last')) newPage = totalPages;
      else if (!isNaN(page)) newPage = page;

      onPageChange(newPage);
    });
  }
});