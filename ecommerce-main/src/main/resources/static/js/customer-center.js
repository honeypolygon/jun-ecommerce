$(document).ready(function () {
  const itemsPerPage = 10;
  let currentPage = 1;
  let allInquiries = [
    { id: 1, title: "배송이 너무 늦어요", viewCount: 12, date: "2025-06-10" },
    { id: 2, title: "상품 상태가 다릅니다", viewCount: 8, date: "2025-06-11" },
    { id: 3, title: "환불은 언제 되나요?", viewCount: 5, date: "2025-06-12" },
    { id: 4, title: "입찰 오류 문의", viewCount: 14, date: "2025-06-13" },
    { id: 5, title: "회원정보 수정이 안 돼요", viewCount: 3, date: "2025-06-14" },
    { id: 6, title: "기타문의 드립니다", viewCount: 1, date: "2025-06-15" },
    { id: 7, title: "배송 조회가 되지 않아요", viewCount: 7, date: "2025-06-16" },
    { id: 8, title: "결제 오류 발생", viewCount: 4, date: "2025-06-17" },
    { id: 9, title: "상품 등록이 안 돼요", viewCount: 6, date: "2025-06-18" },
    { id: 10, title: "찜한 상품이 사라졌어요", viewCount: 2, date: "2025-06-19" },
    { id: 11, title: "마이페이지 접속 오류", viewCount: 9, date: "2025-06-20" },
    { id: 12, title: "상품 문의 등록이 안 됩니다", viewCount: 11, date: "2025-06-21" },
    { id: 13, title: "리뷰가 작성되지 않아요", viewCount: 5, date: "2025-06-22" },
    { id: 14, title: "회원탈퇴가 안 돼요", viewCount: 3, date: "2025-06-23" },
    { id: 15, title: "모바일에서 화면이 깨져요", viewCount: 10, date: "2025-06-24" }
  ];
  let filteredInquiries = [...allInquiries];

  function renderTable(page) {
    currentPage = page;
    const start = (page - 1) * itemsPerPage;
    const end = start + itemsPerPage;
    const currentItems = filteredInquiries.slice(start, end);

    const tbody = $("tbody");
    tbody.empty();

    if (currentItems.length === 0) {
      tbody.append(`<tr><td colspan="4">문의 내역이 없습니다.</td></tr>`);
      return;
    }

    currentItems.forEach((item, i) => {
      tbody.append(`
        <tr>
          <td>${start + i + 1}</td>
          <td>${item.title}</td>
          <td>${item.viewCount}</td>
          <td>${item.date}</td>
        </tr>
      `);
    });

    renderPagination();
  }

  function renderPagination() {
    const totalPages = Math.ceil(filteredInquiries.length / itemsPerPage);
    const pageBlockSize = 5;
    const currentBlock = Math.floor((currentPage - 1) / pageBlockSize);
    const startPage = currentBlock * pageBlockSize + 1;
    const endPage = Math.min(startPage + pageBlockSize - 1, totalPages);

    let html = `
      <li><a href="#" class="first">«</a></li>
      <li><a href="#" class="prev">‹</a></li>
    `;

    for (let i = startPage; i <= endPage; i++) {
      html += `<li><a href="#" class="${i === currentPage ? 'act' : ''}" data-page="${i}">${i}</a></li>`;
    }

    html += `
      <li><a href="#" class="next">›</a></li>
      <li><a href="#" class="last">»</a></li>
    `;

    $("#pagination").html(html);

    $("#pagination").off("click").on("click", "a", function (e) {
      e.preventDefault();
      const target = $(this).attr("class");
      const page = parseInt($(this).data("page"));

      if (target.includes("first")) renderTable(1);
      else if (target.includes("prev") && startPage > 1) renderTable(startPage - 1);
      else if (target.includes("next") && endPage < totalPages) renderTable(endPage + 1);
      else if (target.includes("last")) renderTable(totalPages);
      else if (!isNaN(page)) renderTable(page);
    });
  }

  // 검색
  $("#searchBtn").on("click", function () {
    const keyword = $("#searchInput").val().toLowerCase();
    filteredInquiries = allInquiries.filter(item =>
      item.title.toLowerCase().includes(keyword)
    );
    renderTable(1);
  });

  renderTable(1);
});