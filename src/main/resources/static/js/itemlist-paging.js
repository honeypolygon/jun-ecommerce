$(document).ready(function(){
    let currentPage = 1;
    const itemsPerPage = 20;
    const pagesPerGroup = 5;
    
    function renderPagination(totalItems) {
        const totalPages = Math.ceil(totalItems / itemsPerPage);
        const currentGroup = Math.ceil(currentPage / pagesPerGroup);
        const startPage = (currentGroup - 1) * pagesPerGroup + 1;
        let endPage = startPage + pagesPerGroup - 1;
        if (endPage > totalPages) endPage = totalPages;
    
        let paginationHTML = "";
    
        paginationHTML += `<li><a href="#" class="first"><i class="ri-arrow-left-double-line arrow"></i></a></li>`;
        paginationHTML += `<li><a href="#" class="prev"><i class="ri-arrow-left-s-line arrow"></i></a></li>`;
    
        for (let i = startPage; i <= endPage; i++) {
            paginationHTML += `<li><a href="#" class="${i === currentPage ? "act" : ""}">${i}</a></li>`;
        }
    
        paginationHTML += `<li><a href="#" class="next"><i class="ri-arrow-right-s-line arrow"></i></a></li>`;
        paginationHTML += `<li><a href="#" class="last"><i class="ri-arrow-right-double-line arrow"></i></a></li>`;
    
        $(".paging").html(paginationHTML);
    
        // 페이지 버튼 클릭 이벤트
        $(".paging a").off("click").on("click", function (e) {
            e.preventDefault();
            const text = $(this).text();
    
            if ($(this).hasClass("first")) currentPage = 1;
            else if ($(this).hasClass("prev")) currentPage = Math.max(1, startPage - 1);
            else if ($(this).hasClass("next")) currentPage = Math.min(totalPages, endPage + 1);
            else if ($(this).hasClass("last")) currentPage = totalPages;
            else currentPage = parseInt(text);
    
            showPage();
        });
    }
    
    function showPage() {
        const startIndex = (currentPage - 1) * itemsPerPage;
        const endIndex = startIndex + itemsPerPage;
        const itemsToShow = allItems.slice(startIndex, endIndex);
    
        let tags = "";
        $.each(itemsToShow, (index, item) => {
            tags += `
                <div class="col-md-3 col-12 imagelist-box">
                    <div class="imgbox">
                        <a href="main.html" class="imginner">
                            <img src="../images/productImage/product/${item.img}" alt="${item.img}">
                        </a>
                    </div>
                    <div class="heart-icon" data-liked="false"><i class="ri-heart-fill"></i></div>
                    <div class="textbox">
                        <div class="btnbox my-2"></div>
                        <p class="pd-desc my-2"><a href="main.html">${item.desc}</a></p>
                        <p class="pd-price my-2"><span class="price">${item.Price}</span> ${item.Won}</p>
                        <p class="pd-infor">${item.bid} <span class="wall"> I</span> <i class="ri-timer-line timer"></i> <span>${item.Closedate}</span> ${item.Closetime}</p>
                        <p class="pd-seller">판매자 : ${item.seller}</p>
                    </div>
                </div>
            `;
        });
    
        $('#row').html(tags);
    
        $(".heart-icon > i").click(function (e) {
            e.preventDefault();
            $(this).toggleClass("colorHeart");
        });
    
        renderPagination(allItems.length);
    }
    
    // allItems가 로드된 이후 실행되도록 타이머 또는 이벤트 사용
    const interval = setInterval(() => {
        if (typeof allItems !== "undefined") {
            clearInterval(interval);
            showPage(); // 첫 로드 시 첫 페이지 출력
        }
    }, 100);
  });