$(document).ready(function () {
  let id = null;
  const itemsPerPage = 5;

  let ongoingBids = [], endedBids = [], winningBids = [];
  let ongoingCurrentPage = 1, endedCurrentPage = 1, winningCurrentPage = 1;

  fetch('/api/user/me')
    .then(res => res.json())
    .then(data => {
      if (data.authenticated) {
        id = data.id;
        loadUserInfo();
        loadOngoingBids();
        loadWinningBids();
        loadEndedBids();
      } else {
        alert("로그인이 필요합니다.");
      }
    });

  function renderPagination(wrapperId, currentPage, totalItems, itemsPerPage, onPageChange) {
    const $wrapper = $(`#${wrapperId}`);
    const totalPages = Math.ceil(totalItems / itemsPerPage);
    const pageBlockSize = 5;
    const currentBlock = Math.floor((currentPage - 1) / pageBlockSize);
    const startPage = currentBlock * pageBlockSize + 1;
    const endPage = Math.min(startPage + pageBlockSize - 1, totalPages);

    let paginationHTML = `
      <li><a href="#" class="first">&laquo;</a></li>
      <li><a href="#" class="prev">&lsaquo;</a></li>
    `;

    for (let i = startPage; i <= endPage; i++) {
      paginationHTML += `
        <li><a href="#" class="${i === currentPage ? 'act' : ''}" data-page="${i}">${i}</a></li>
      `;
    }

    paginationHTML += `
      <li><a href="#" class="next">&rsaquo;</a></li>
      <li><a href="#" class="last">&raquo;</a></li>
    `;

    $wrapper.html(paginationHTML);

    $wrapper.off('click').on('click', 'a', function (e) {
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

  function loadOngoingBids() {
    fetch(`/api/mypage/mybids?userId=${id}`)
      .then(res => res.json())
      .then(bids => {
        ongoingBids = getLatestUniqueBids(bids, "ONGOING");
        renderOngoingPage(1);
      });
  }

  function renderOngoingPage(page) {
    ongoingCurrentPage = page;
    const start = (page - 1) * itemsPerPage;
    const current = ongoingBids.slice(start, start + itemsPerPage);
    let html = "";
    current.forEach((bid, i) => {
      html += `
        <tr>
          <td>${start + i + 1}</td>
          <td>${bid.title}</td>
          <td>${bid.bidPrice.toLocaleString()} 원</td>
          <td>${formatDateTime(bid.bidDtm)}</td>
        </tr>`;
    });
    $("#ongoingBidsTable tbody").html(html);
    renderPagination("ongoingBidsPagination", page, ongoingBids.length, itemsPerPage, renderOngoingPage);
  }

  function loadWinningBids() {
    fetch(`/api/mypage/winningBids?userId=${id}`)
      .then(res => res.json())
      .then(bids => {
        winningBids = getLatestUniqueBids(bids);
        renderWinningPage(1);
      });
  }

  function renderWinningPage(page) {
    winningCurrentPage = page;
    const start = (page - 1) * itemsPerPage;
    const current = winningBids.slice(start, start + itemsPerPage);
    let html = "";
    current.forEach((bid, i) => {
      html += `
        <tr>
          <td>${start + i + 1}</td>
          <td>${bid.title}</td>
          <td>${bid.bidPrice.toLocaleString()} 원</td>
          <td>${formatDateTime(bid.bidDtm)}</td>
        </tr>`;
    });
    $("#winningBidsTable tbody").html(html);
    renderPagination("winningBidsPagination", page, winningBids.length, itemsPerPage, renderWinningPage);
  }

  function loadEndedBids() {
    fetch(`/api/mypage/endedBids?userId=${id}`)
      .then(res => res.json())
      .then(bids => {
        endedBids = getLatestUniqueBids(bids);
        renderEndedPage(1);
      });
  }

  function renderEndedPage(page) {
    endedCurrentPage = page;
    const start = (page - 1) * itemsPerPage;
    const current = endedBids.slice(start, start + itemsPerPage);
    let html = "";
    current.forEach((bid, i) => {
      html += `
        <tr>
          <td>${start + i + 1}</td>
          <td>${bid.title}</td>
          <td>${bid.bidPrice.toLocaleString()} 원</td>
          <td>${formatDateTime(bid.bidDtm)}</td>
        </tr>`;
    });
    $("#endedBidsTable tbody").html(html);
    renderPagination("endedBidsPagination", page, endedBids.length, itemsPerPage, renderEndedPage);
  }

  function getLatestUniqueBids(bids, filterStatus) {
    const map = new Map();
    bids.forEach(bid => {
      if (!filterStatus || bid.bidStatus === filterStatus) {
        const existing = map.get(bid.productSeq);
        if (!existing || new Date(bid.bidDtm) > new Date(existing.bidDtm)) {
          map.set(bid.productSeq, bid);
        }
      }
    });
    return Array.from(map.values());
  }

  function formatDateTime(dateStr) {
    const date = new Date(dateStr);
    const yyyy = date.getFullYear();
    const MM = ('0' + (date.getMonth() + 1)).slice(-2);
    const dd = ('0' + date.getDate()).slice(-2);
    const HH = ('0' + date.getHours()).slice(-2);
    const mm = ('0' + date.getMinutes()).slice(-2);
    return `${yyyy}-${MM}-${dd} ${HH}:${mm}`;
  }

  function loadUserInfo() {
    fetch(`/api/mypage/userInfo?userId=${id}`)
      .then(res => res.json())
      .then(user => {
        $("#userId").text(user.userId);
        $("#createDtm").text(new Date(user.createDtm).toLocaleDateString());
      });
  }
});