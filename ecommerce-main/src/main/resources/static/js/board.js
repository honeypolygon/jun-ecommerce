$(document).ready(function () {
  let posts = []; // 전체 게시글 데이터
  let currentPage = 1;
  const postsPerPage = 10;

  // 게시글 데이터 로드
  fetch("/api/board")
    .then(res => res.json())
    .then(data => {
      console.log("불러온 게시글", data);
      posts = data;
      renderPosts();
      renderPagination();
    })
    .catch(err => console.error("불러오기 실패", err));

  function renderPosts() {
    const start = (currentPage - 1) * postsPerPage;
    const end = start + postsPerPage;
    const postsToRender = posts.slice(start, end);

    $('#postTable tbody').empty();

    postsToRender.forEach(post => {
      $('#postTable tbody').append(`
        <tr>
          <td>${post.id}</td>
          <td class="title">${post.title}</td>
          <td>${post.viewCount}</td>
          <td>${new Date(post.createDtm).toLocaleDateString()}</td>
        </tr>
      `);
    });
  }

  function renderPagination() {
    const totalPages = Math.ceil(posts.length / postsPerPage);
    const pageBlockSize = 5;
    const currentBlock = Math.floor((currentPage - 1) / pageBlockSize);
    const startPage = currentBlock * pageBlockSize + 1;
    const endPage = Math.min(startPage + pageBlockSize - 1, totalPages);

    let html = `
      <li><a href="#" class="first">&laquo;</a></li>
      <li><a href="#" class="prev">&lsaquo;</a></li>
    `;

    for (let i = startPage; i <= endPage; i++) {
      html += `<li><a href="#" class="${i === currentPage ? 'act' : ''}" data-page="${i}">${i}</a></li>`;
    }

    html += `
      <li><a href="#" class="next">&rsaquo;</a></li>
      <li><a href="#" class="last">&raquo;</a></li>
    `;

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

      renderPosts();
      renderPagination();
    });
  }

  // 검색 기능
  $('#searchBtn').on('click', function () {
    const keyword = $('#searchInput').val().trim().toLowerCase();

    fetch("/api/board")
      .then(res => res.json())
      .then(data => {
        posts = data.filter(p => p.title.toLowerCase().includes(keyword));
        currentPage = 1;
        renderPosts();
        renderPagination();
      })
      .catch(err => console.error("검색 실패", err));
  });
});