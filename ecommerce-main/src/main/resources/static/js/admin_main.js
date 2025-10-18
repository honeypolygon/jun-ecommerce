
/*                     접수대장                      */

function searchProduct() {
    var frm = document.getElementById("productListForm");
    frm.method = "POST";
    frm.action = "/admin/pdctmng/productlist";
    frm.submit();
}

// 접수대장 기간검색 초기화
function resetDate() {
    $("#datePicker1").val("");
    $("#datePicker2").val("");
}


// 접수대장 검색테이블 초기화
function searchPdctListReset() {
    // 진행구분 초기화
    $("input[name='searchProgress']").removeAttr("chekced");
    $("input[name='searchProgress']")[0].checked = true;

    // 기간 검색 - selectbox 초기화
    $("#searchDate").val("receiptDate");

    // 기간 검색 - startDate, endDate 초기화
    $("#datePicker1").val("");
    $("#datePicker2").val("");

    // 카테고리 초기화
    $("#cate1").val("");
    const cate2 = document.getElementById("cate2");
    const cate3 = document.getElementById("cate3");
    cate2.innerHTML = "<option value=''>전체</option>";
    cate3.innerHTML = "<option value=''>전체</option>";

    // 검색어 - selectbox 초기화
    $("#searchKey").val("");
    // 검색어 - input 초기화
    $("#searchWord").val("");
}

// 접수대장 리스트 전체선택 및 해제
function allSecelted() {
    let isChecked = $("#allCheck").prop("checked");
    if(isChecked) $("input[name='allCheck']").prop("checked", true);
    else $("input[name='allCheck']").prop("checked", false);
}

function goProductView(pdctId) {
    var frm = document.getElementById("productListForm");
    frm.method = "POST";
    frm.action = "/admin/pdctmng/productview/" + pdctId;
    frm.submit();
}

function goProductList() {
    var frm = document.getElementById("productViewForm");
    frm.action = "/admin/pdctmng/productlist";
    frm.submit();
}

// 접수대장 view
function changeTotalBidPrice(val) {
    const numberRegex = /^[0-9]*$/;
    
    let commPrice = 0;
    let taxPrice = 0;
    let totalPrice = 0;

    if(val.length == 0) {
        $("#commPrice").text("0");
        $("#taxPrice").text("0");
        $("#totalPrice").text("0");
    }

    if(val.length > 0) {
        if(numberRegex.test(val)) {
            // 9.9% 수수로 1의 자리에서 반올림
            commPrice = Math.floor(val * 0.099);
            totalPrice = Number(val) + Number(commPrice);
            
            $("#commPrice").text(priceRegex(commPrice));
            $("#taxPrice").text(taxPrice);
            $("#totalPrice").text(priceRegex(totalPrice));
        } else {
            alert("숫자만 입력가능합니다.");
            $("#totalPrice").val("");
        }
    }

}

function chagneBidPrice(bidPrice, idx) {
    let commPrice = Math.floor(bidPrice * 0.099);
    let totalPrice = Number(bidPrice) + Number(commPrice);
    let regexPrice = priceRegex(totalPrice);
    
    $("#totalPrice_" + idx).text(regexPrice);
}

function priceRegex(price) {
    return price.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
}

// 접수대장 view : 정산서 팝업
function openReceipt(popkind) {
    /*
        < popkind 종류 >
        sucBid : 낙찰정산서
        exProduct : 출품정산서
        ? : 경매정산서

    */
    var productSeq = $("#productSeq").val();
    var popupWidth = 735;
    var popupHeight = 1010;
    
    var popupLeft = Math.ceil(window.screenX + (window.outerWidth/2) - (popupWidth/2));
    var popupTop = Math.ceil(window.screenY + (window.outerHeight/2) - (popupHeight/2));

    var option = "width=" + popupWidth + ", height=" + popupHeight + ", left="+  popupLeft  + ", top=" + popupTop+ ", toolbars=no, resizable=no, scrollbars=no";


    // window.open("/admin/pdctmng/receiptpopup/" + popkind + "/" + productSeq, popkind, option);
    window.open("/admin/pdctmng/receiptpopup/" + popkind + "/" + productSeq, popkind, option);

}

// 접수대장 상세화면 - 입찰자명단 삭제
function changeUseYn(productSeq, userSeq) {
    if(confirm("삭제하시겠습니까?")) {
        $.ajax({
            url: '/admin/pdctmng/changebiduseruseyn'
            , type: 'POST'
            , data: {"productSeq" : productSeq, "userSeq" : userSeq}
            , success: function(res) {
                // console.log(res.size);
                // $("#bidUserRankView").replaceWith(bidMap);
                if(res == "success") {
                    alert("삭제되었습니다.");

                    $.ajax({
                        url: '/admin/pdctmng/selectbiduserlistfragment'
                        , type: 'GET'
                        , data: {"productSeq" : productSeq}
                        , dataType: 'html'
                        , success: function(res) {
                            if(res) {
                                $("#bidUserRankView").replaceWith(res);
                            } else {
                                $("#bidUserRankView").html(`
                                        <tr>
                                            <td colspan="8">데이터가 없습니다.</td>
                                        </tr>
                                    `);
                            }
                        }
                        , error: function(res) {
                            alert("입찰자명단 리스트 갱신에 실패했습니다.");
                        }
                    });
                }
            }
            , error: function(res) {
                alert("서버 요청중 에러가 발생했습니다.\n관리자에게 문의주세요.");
            }
        });
    }
}

// 접수대장 상세화면 - 메모저장
function saveProductMemo(productSeq) {
    let memo = $("#memo").val();

    $.ajax({
        url: '/admin/pdctmng/saveproductmemo'
        , type: 'POST'
        , data: {"productSeq" : productSeq, "memo" : memo}
        , success: function(res) {
            if(res == "success") {
                refreshProductMemo(productSeq);
                $("#memo").val("");
            }
        }
        , error: function(res) {
            alert("서버 요청중 에러가 발생했습니다.\n관리자에게 문의하세요.");
        }
    });
}

// 접수대장 상세화면 - 메모삭제
function deleteMemo(productSeq, memoId) {
    $.ajax({
        url: '/admin/pdctmng/deleteproductmemo'
        , type: 'POST'
        , data: {"memoId" : memoId}
        , success: function(res) {
            if(res == "success") {
                refreshProductMemo(productSeq);
            }
        }
        , error: function(res) {
            alert("서버 요청중 에러가 발생했습니다.\n관리자에게 문의하세요.");
        }
    });
}

// 접수대장 상세화면 - 메모 저장, 삭제 후 fragment 불러오기
function refreshProductMemo(productSeq) {
    $.ajax({
        url: '/admin/pdctmng/selectproductmemofragment'
        , type: 'GET'
        , data : {"productSeq" : productSeq}
        , dataType: 'html'
        , success: function(res) {
            if(res) {
                $("#productMemoView").replaceWith(res);
            }
        }
        , error: function(res) {
            alert("메모 리스트 갱신에 실패했습니다.");
        }
    });
}

// 접수대장 상세화면 - 이미지 보기
function showThisPicture(srcVal, altVal, idx) {
$("#mainPic").attr("src", srcVal);
$("#mainPic").attr("alt", altVal);

$(".pdctSubPic").removeClass("active");
$("#subPic_" + idx).addClass("active");
}

function changePicture(picBtn, listSize) {
    // 현재 선택된(active 클래스를 가진) 이미지 정보가져오기
    let mainPicId = $(".pdct-sub-pic").find(".active").attr("id");
    let mainPicIdx = mainPicId.split("_")[1];   // 이미지 인덱스

    let newMainPicIdx = 0;
    
    let imgUrl = "";
    let imgAlt = "";
    
    if(picBtn == 'prev') {
        newMainPicIdx = Number(mainPicIdx) - 1;
        newMainPicIdx = (newMainPicIdx == -1) ? listSize - 1 : newMainPicIdx;
    } else {    // next 버튼일 경우
        newMainPicIdx = Number(mainPicIdx) + 1;
        newMainPicIdx = (newMainPicIdx == listSize) ? 0 : newMainPicIdx;
    }
    
    imgUrl = $("#subPic_" + newMainPicIdx).attr("src");
    imgAlt = $("#subPic_" + newMainPicIdx).attr("alt");

    $("#mainPic").attr("src", imgUrl);
    $("#mainPic").attr("alt", imgAlt);

    $(".pdctSubPic").removeClass("active");
    $("#subPic_" + newMainPicIdx).addClass("active");

}

// 접수대장 상세화면 - 입찰하기
function bidProduct() {
    let startPrice = $("#start_price").val();

    let productSeq = $("#productSeq").val();
    let bidPrice = $("#bidPrice").val().replaceAll(",", "");
    let commPrice = $("#commPrice").text().replaceAll(",", "");
    let taxPrice = $("#taxPrice").text().replaceAll(",", "");
    let totalPrice = $("#totalPrice").text().replaceAll(",", "");

    if(Number(startPrice) > Number(bidPrice)) {
        alert("최소입찰금액은 " + priceRegex(startPrice) + "원입니다.");
        return;
    }

    if(confirm("입찰하시겠습니까?")) {
        $.ajax({
            url: '/admin/pdctmng/saveadminbidproduct'
            , type: 'POST'
            , data: {
                productSeq : productSeq
                , bidPrice : bidPrice
                , commPrice : commPrice
                , taxPrice : taxPrice
                , totalPrice : totalPrice
            }
            , success: function(res) {
                if(res == "success") {
                    alert("입찰에 성공했습니다.");

                    $("#bidPrice").val("");
                    $("#commPrice").text("");
                    $("#taxPrice").text("");
                    $("#totalPrice").text("");

                    changeBidUserFragment(productSeq);
                } else if(res == "fail") {
                    alert("입찰에 실패했습니다.");
                } else if(res == "NOT LOGIN INFO") {
                    alert("로그인 정보가 없습니다.");
                }
            }
            , error: function(res) {
                alert("서버 요청 중 에러가 발생했습니다.");
            }
        });
    }
}

function changeSucBidUser() {
    let checkedRadio = $("input:radio[name='sucBidRaio']:checked").val();
    let sucBidId = $("#sucBidId_" + checkedRadio).val();
    let bidSeq = $("#bidSeq_" + checkedRadio).val();
    let userId = $("#userId_" + checkedRadio).val();
    let productSeq = $("#productSeq").val();

    $.ajax({
        url: '/admin/pdctmng/changesucbiduser'
        , type: 'POST'
        , data: {
            "sucBidId" : sucBidId
            , "bidSeq" : bidSeq
            , "productSeq" : productSeq
            , "userId" : userId}
        , success: function(res) {
            alert(res);
        }
        , error: function(res) {
            alert("서버 요청 중 에러가 발생했습니다.");
        }
    });
}

function changeBidUserFragment(productSeq) {
    $.ajax({
        url: '/admin/bidmng/selectbiduserlistfragment'
        , type: 'GET'
        , data: {"productSeq" : productSeq}
        , dataType: 'html'
        , success: function(res) {
            if(res) {
                $("#bidUserRankView").replaceWith(res);
            } else {
                $("#bidUserRankView").html(`
                        <tr>
                            <td colspan="8">데이터가 없습니다.</td>
                        </tr>
                    `);
            }
        }
        , error: function(res) {
            alert("입찰자명단 리스트 갱신에 실패했습니다.");
        }
    });
}

function saveBidUserInfo() {
    let tbodyRow = $("#bidUserRankList > tbody tr").length;

    let memoMap = new Map();
        let infoArr = [];

    let bidSeq = 0;
    let totalPrice = 0;
    let bidPrice = 0;
    let commPrice = 0;
    let taxPrice = 0;
    let memo = "";

    
    for(let i=0; i < tbodyRow; i++) {
        bidSeq = $("#bidSeq_" + i).val();
        totalPrice = $("#totalPrice_" + i).text();
        bidPrice = $("#bidPrice_" + i).val();
        commPrice = Math.floor(bidPrice * 0.099);
        memo = $("#bidMemo_" + i).val();

        totalPrice = totalPrice.replaceAll(",", "");

        infoArr.push({
            idx: i
            , bidSeq: bidSeq
            , totalPrice: totalPrice
            , bidPrice: bidPrice
            , commPrice: commPrice
            , taxPrice: taxPrice
            , bidMemo: memo
        });

    }
    
    $.ajax({
        url: '/admin/pdctmng/savebiduserInfo'
        , type: 'POST'
        , data: {infoArr : JSON.stringify(infoArr)}
        , success: function(res) {
            alert(res);
        }
        , error: function(res) {
            alert("서버 요청 중 에러가 발생했습니다.");
        }
    });
}

function saveSucBidMemo(bidSeq, productSeq) {

    let bidMemo = $("#sucBidMemo").val();

    $.ajax({
        url: '/admin/pdctmng/savesucbidmemo'
        , type: 'POST'
        , data: {
            bidSeq : bidSeq
            , productSeq : productSeq
            , bidMemo : bidMemo}
        , success: function(res) {
            alert(res);
        }
        , error: function(res) {
            alert("서버 요청 중 에러가 발생했습니다.");
        }
    });
}

function goProductEdit() {
    let productSeq = $("#productSeq").val();

    let frm = document.getElementById("productViewForm");
    frm.method = "POST";
    frm.action = "/admin/pdctmng/editproductinfo/" + productSeq;
    frm.submit();

}

function changeFeeReponsibility(val) {
    if(val == '선택부담') {
        $("#feeDiv1").css("display", "block");
        $("#feeDiv2").css("display", "none");
    } else if(val == '착불만 가능') {
        $("#feeDiv1").css("display", "none");
        $("#feeDiv2").css("display", "block");
    } else {
        $("#feeDiv1").css("display", "none");
        $("#feeDiv2").css("display", "none");
    }
}

function updateProductInfo() {
    let category1 = $("#category1 option:selected").text();
    let category2 = $("#category2 option:selected").text();
    let category3 = $("#category3 option:selected").text();
    let categoryId = $("#category3").val();

    $("#categoryPath").val(category1 + " > " + category2 + " > " + category3);
    $("#categoryId").val(categoryId);

    let auctionStartDate = $("#datePicker1").val();
    let auctionStartHour = $("#start-hour").val();
    let auctionStartMin = $("#start-minute").val();

    let auctionEndDate = $("#datePicker2").val();
    let auctionEndHour = $("#end-hour").val();
    let auctionEndMin = $("#end-minute").val();

    let auctionStartDatetime = auctionStartDate + " " + auctionStartHour + ":" + auctionStartMin + ":00";
    let auctionEndDatetime = auctionEndDate + " " + auctionEndHour + ":" + auctionEndMin + ":00";
    
    $("#auctionStartDatetime").val(auctionStartDatetime);
    $("#auctionEndDatetime").val(auctionEndDatetime);

    let frm = document.getElementById("editProductInfoForm");
    frm.method = "POST";
    frm.action = "/admin/pdctmng/updateproductinfo";
    frm.submit();

}

// 물품문의 리스트
function searchInquiryListReset() {

    // 접속일자 초기화
    $("#datePicker1").val("");
    $("#datePicker2").val("");

    // 카테고리 초기화
    $("#cate1").val("");
    const cate2 = document.getElementById("cate2");
    const cate3 = document.getElementById("cate3");
    cate2.innerHTML = "<option value=''>전체</option>";
    cate3.innerHTML = "<option value=''>전체</option>";

    // 검색키, 검색어 초기화
    $("#searchKey").val("");
    $("#searchWord").val("");
}

function searchInquiry() {
    let frm = document.getElementById("inquiryListForm");
    frm.method = "POST";
    frm.action = "/admin/pdctmng/productinquirylist";
    frm.submit();
}

function saveInquiryReply(inquirySeq) {
    let idx = $("#modalInquiryId_" + inquirySeq).val();
    let replyContent = $("#replyContent_" + idx).val();

    $.ajax({
        url: '/admin/pdctmng/saveinquiryreply'
        , type: 'POST'
        , data: {"id" : idx, "replyContent" : replyContent}
        , success: function(res) {
            if(res == "success") {
                alert("저장되었습니다.");

                changeInquiryReplyView(inquirySeq);
            } else {
                alert("저장에 실패했습니다.");
            }
        }
        , error: function(res) {
            alert("서버 요청 중 에러가 발생했습니다.");
        }
    });

}

function changeInquiryReplyView(inquirySeq) {
    $.ajax({
        url: '/admin/pdctmng/selectreplyfragment'
        , type: 'GET'
        , dataType: 'html'
        , data: { "inquirySeq" : inquirySeq }
        , success: function(res) {
            $("#popup-content-" + inquirySeq).replaceWith(res);
            $("#replyContent_" + inquirySeq).val("");
        }
        , error: function(res) {
            alert("fragement 수정에 실패했습니다.");
        }
    });
}

function deleteReply(inquirySeq, replyId) {
    $.ajax({
        url: '/admin/pdctmng/deleteinquiryreply'
        , type: 'POST'
        , data: { "replyId" : replyId }
        , success: function(res) {
            if(res == 'success') {
                alert("삭제되었습니다.");

                changeInquiryReplyView(inquirySeq);
            } else {
                alert("삭제에 실패했습니다.");
            }
        }
        , error: function(res) {
            alert("서버 요청중 에러가 발생했습니다.");
        }
    });

}

/*                            접수대장 END                            */

/*                            입찰현황 START                            */

function searchBidList() {
    let frm = document.getElementById("adminBidListForm");
    frm.method = "POST";
    frm.action = "/admin/bidmng/bidlist";
    frm.submit();
}

function resetBidSearch() {
    // 카테고리 초기화
    $("#cate1").val("");
    const cate2 = document.getElementById("cate2");
    const cate3 = document.getElementById("cate3");
    cate2.innerHTML = "<option value=''>전체</option>";
    cate3.innerHTML = "<option value=''>전체</option>";

    setToday();

    $("#searchWord").val("");
}

function setToday() {
    let today = new Date();
    let year = today.getFullYear();
    let month = (today.getMonth() + 1).toString().padStart(2, 0);
    let day = (today.getDate()).toString().padStart(2, 0);

    // $("#datePicker1").val(year + "-" + month + "-" + day + " 00:00:00");
    // $("#datePicker2").val(year + "-" + month + "-" + day + " 00:00:00");
    $("#datePicker1").val(year + "-" + month + "-" + day);
    $("#datePicker2").val(year + "-" + month + "-" + day);

    // $(".flatpickr-hour").val("00");
    // $(".flatpickr-minute").val("00");
}

// function checkNum(val, gubun) {
//     const numberRegex = /^[0-9]{0, 2}$/;

//     if(!numberRegex.test(val)) {
//         alert("24시간제로 입력가능합니다.");
//         $("#endHour" + gubun).val("");
//     }
// }

function goProductView2(id) {
    var frm = document.getElementById("adminBidListForm");
    frm.method = "POST";
    frm.action = "/admin/bidmng/bidproductview/" + id;
    frm.submit();
}

function saveBidMemo(productSeq) {
    let memo = $("#memo").val();

    $.ajax({
        url: '/admin/bidmng/savebidmemo'
        , type: 'POST'
        , data: {"productSeq" : productSeq, "memo" : memo}
        , success: function(res) {
            if(res == "success") {
                refreshBidMemo(productSeq);
                $("#memo").val("");
            }
        }
        , error: function(res) {
            alert("서버 요청중 에러가 발생했습니다.\n관리자에게 문의하세요.");
        }
    });
}

function deleteBidMemo(productSeq, memoId) {
    $.ajax({
        url: '/admin/pdctmng/deleteproductmemo'
        , type: 'POST'
        , data: {"memoId" : memoId}
        , success: function(res) {
            if(res == "success") {
                refreshBidMemo(productSeq);
            }
        }
        , error: function(res) {
            alert("서버 요청중 에러가 발생했습니다.\n관리자에게 문의하세요.");
        }
    });
}

// 입찰현황 상세화면 - 메모 저장, 삭제 후 fragment 불러오기
function refreshBidMemo(productSeq) {
    $.ajax({
        url: '/admin/bidmng/selectbidmemofragment'
        , type: 'GET'
        , data : {"productSeq" : productSeq}
        , dataType: 'html'
        , success: function(res) {
            if(res) {
                $("#bidMemoView").replaceWith(res);
            }
        }
        , error: function(res) {
            alert("메모 리스트 갱신에 실패했습니다.");
        }
    });
}

// 접수대장 상세화면 - 입찰하기
function bid_bidProduct() {
    let startPrice = $("#start_price").val();

    let productSeq = $("#productSeq").val();
    let bidPrice = $("#bidPrice").val().replaceAll(",", "");
    let commPrice = $("#commPrice").text().replaceAll(",", "");
    let taxPrice = $("#taxPrice").text().replaceAll(",", "");
    let totalPrice = $("#totalPrice").text().replaceAll(",", "");

    if(Number(startPrice) > Number(bidPrice)) {
        alert("최소입찰금액은 " + priceRegex(startPrice) + "원입니다.");
        return;
    }

    if(confirm("입찰하시겠습니까?")) {
        $.ajax({
            url: '/admin/bidmng/saveadminbidproduct'
            , type: 'POST'
            , data: {
                productSeq : productSeq
                , bidPrice : bidPrice
                , commPrice : commPrice
                , taxPrice : taxPrice
                , totalPrice : totalPrice
            }
            , success: function(res) {
                if(res == "success") {
                    alert("입찰에 성공했습니다.");

                    $("#bidPrice").val("");
                    $("#commPrice").text("");
                    $("#taxPrice").text("");
                    $("#totalPrice").text("");

                    changeBidUserFragment(productSeq);
                } else if(res == "fail") {
                    alert("입찰에 실패했습니다.");
                } else if(res == "NOT LOGIN INFO") {
                    alert("로그인 정보가 없습니다.");
                }
            }
            , error: function(res) {
                alert("서버 요청 중 에러가 발생했습니다.");
            }
        });
    }
}

function bid_saveBidUserInfo() {
    let tbodyRow = $("#bidUserRankList > tbody tr").length;

    let memoMap = new Map();
        let infoArr = [];

    let bidSeq = 0;
    let totalPrice = 0;
    let bidPrice = 0;
    let commPrice = 0;
    let taxPrice = 0;
    let memo = "";

    
    for(let i=0; i < tbodyRow; i++) {
        bidSeq = $("#bidSeq_" + i).val();
        totalPrice = $("#totalPrice_" + i).text();
        bidPrice = $("#bidPrice_" + i).val();
        commPrice = Math.floor(bidPrice * 0.099);
        memo = $("#bidMemo_" + i).val();

        totalPrice = totalPrice.replaceAll(",", "");

        infoArr.push({
            idx: i
            , bidSeq: bidSeq
            , totalPrice: totalPrice
            , bidPrice: bidPrice
            , commPrice: commPrice
            , taxPrice: taxPrice
            , bidMemo: memo
        });

    }
    
    $.ajax({
        url: '/admin/bidmng/savebiduserInfo'
        , type: 'POST'
        , data: {infoArr : JSON.stringify(infoArr)}
        , success: function(res) {
            alert(res);
        }
        , error: function(res) {
            alert("서버 요청 중 에러가 발생했습니다.");
        }
    });
}

function bid_changeSucBidUser() {
    let checkedRadio = $("input:radio[name='sucBidRaio']:checked").val();
    let sucBidId = $("#sucBidId_" + checkedRadio).val();
    let bidSeq = $("#bidSeq_" + checkedRadio).val();
    let userId = $("#userId_" + checkedRadio).val();
    let productSeq = $("#productSeq").val();

    $.ajax({
        url: '/admin/bidmng/changesucbiduser'
        , type: 'POST'
        , data: {
            "sucBidId" : sucBidId
            , "bidSeq" : bidSeq
            , "productSeq" : productSeq
            , "userId" : userId}
        , success: function(res) {
            alert(res);
        }
        , error: function(res) {
            alert("서버 요청 중 에러가 발생했습니다.");
        }
    });
}

function bid_saveSucBidMemo(bidSeq, productSeq) {

    let bidMemo = $("#sucBidMemo").val();

    $.ajax({
        url: '/admin/bidmng/savesucbidmemo'
        , type: 'POST'
        , data: {
            bidSeq : bidSeq
            , productSeq : productSeq
            , bidMemo : bidMemo}
        , success: function(res) {
            alert(res);
        }
        , error: function(res) {
            alert("서버 요청 중 에러가 발생했습니다.");
        }
    });
}

function goBidList() {
    let frm = document.getElementById("bidProductViewForm");
    frm.method = "POST";
    frm.action = "/admin/bidmng/bidlist";
    frm.submit();
}

// 입찰현황 상세화면 - 입찰자명단 삭제
function changeBidUseYn(productSeq, userSeq) {
    if(confirm("삭제하시겠습니까?")) {
        $.ajax({
            url: '/admin/bidmng/changebiduseruseyn'
            , type: 'POST'
            , data: {"productSeq" : productSeq, "userSeq" : userSeq}
            , success: function(res) {
                // console.log(res.size);
                // $("#bidUserRankView").replaceWith(bidMap);
                if(res == "success") {
                    alert("삭제되었습니다.");

                    changeBidUserFragment(productSeq);
                }
            }
            , error: function(res) {
                alert("서버 요청중 에러가 발생했습니다.\n관리자에게 문의주세요.");
            }
        });
    }
}

/*                            입찰현황 END                            */

/*                            낙찰대장 START                            */

function resetSucBidSearch() {
    // 카테고리 초기화
    $("#cate1").val("");
    const cate2 = document.getElementById("cate2");
    const cate3 = document.getElementById("cate3");
    cate2.innerHTML = "<option value=''>전체</option>";
    cate3.innerHTML = "<option value=''>전체</option>";

    // 낙찰일자 초기화
    $("#datePicker1").val("");
    $("#datePicker2").val("");

    // 검색어 초기화
    $("#searchWord").val("");
}

function searchSucBidList() {
    var frm = document.getElementById("sucBidListForm");
    frm.method = "POST";
    frm.action = "/admin/sucbidmng/sucbidlist";
    frm.submit();
}

/*                            낙찰대장 END                            */

/*                            회원관리 - 회원관리 리스트 start                            */

// 회원관리 리스트 검색테이블 초기화
function searchUserReset() {
    // 회원여부 초기화
    $("input[name='searchUserYn']").prop("checked", false);
    $("#userYn").prop("checked", true);
    
    //  회원유형 초기화
    $("input[name='searchUserRole']").prop("checked", false);
    $("#userRole").prop("checked", true);
    
    // 검색어 selectbox 및 input 초기화
    $("#searchKey").val("");
    $("#searchWord").val("");
}

function searchUser() { // 검색 테이블
    $("#offset").val(0);    // offset을 0으로 설정함으로써 1번 게시글 부터 조회함
    $("#currentPage").val(1);   // selectbox 선택시 현재페이지를 1로 세팅
    
    var frm = document.getElementById("userSearchForm");
    frm.action = "/admin/usermng/userinfolist";
    frm.submit();
}
/*                            회원관리 - 회원관리 리스트 end                            */

/*                            회원관리 - 회원관리리스트 상세 start                            */
function firstTelChange(firstTelVal) {
    
    if(firstTelVal == "") {
        $("#tel_1_input").show();
        $("#tel_1_input").focus();
    } else {
        $("#tel_1_input").val("");
        $("#tel_1_input").hide();
    }
}

function resetUserPassword() {
    if(confirm("비밀번호를 초기화하시겠습니까?")) {
        let id = $("#id").val();
    
        $.ajax({
            url: '/admin/usermng/updateuserpassword'
            , type: 'POST'
            , data: {id : id}
            , success: function(res) {
                if(res.result > 0) {
                    alert("초기화된 비밀번호는 " + res.password + " 입니다.\n\n※ 초기화된 비밀번호는 초기화 직후 한 번만 보여집니다.");
                    $("#userPass").val(res.password);
                } else {
                    alert("비밀번호 초기화를 실패했습니다.");
                }
            }
            , error: function(res){
                alert("서버 요청중 에러가 발생했습니다.\n시스템담당자한테 문의하세요.");
            }
        });
    }
    
}

function changeUserRole(selectUserRole) {
    if(selectUserRole == '') {
        $("input[name='userYn']").attr("checked", false);
        $("#userYn_N").prop("checked", true);
    }
}

function updateUserInfo() {
    if(confirm("회원정보를 수정하시겠습니까?")) {
        var userEmail = $("#email_1").val() + "@" + $("#email_2").val();
        var userTel = $("#tel_1").val() + "-" + $("#tel_2").val() + "-" + $("#tel_3").val();

        var userRole = $("#userRole").val();
        var userYn = $("input:radio[name='userYn']:checked").val();

        if(userRole == '' && userYn == 'Y') {
            alert("탈퇴회원의 회원여부는 N입니다.");
            return;
        }

        $("#userEmail").val(userEmail);
        $("#userTel").val(userTel);

        $.ajax({
            url: '/admin/usermng/updateuserinfo'
            , type: 'POST'
            , data: $("#userInfoEditForm").serialize()
            , success: function(res) {
                if(res.msg == "success") {
                    alert("수정되었습니다.");

                    let user = res.userInfo;
                    $("#userName").val(user.userName);
                    $("#userBirth").val(user.userBirth);
                    $("#userEmail").val(user.userEmail);
                    $("#userTel").val(user.userTel);
                    $("#address").val(user.address);
                    $("#zipCode").val(user.zipCode);
                    $("#detailAddress").val(user.detailAddress);
                    $("#extraAddress").val(user.extraAddress);
                    $("input[name='privacyYn']").val(user.privacyYn);
                    $("input[name='receiveYn']").val(user.receiveYn);
                    $("input[name='userYn']").val(user.userYn);
                    $("#userRole").val(user.userRole);
                } else {
                    alert("수정에 실패했습니다.\n관리자에게 문의하세요.");
                }
            }
            , error: function(res) {
                alert("서버요청 중 에러가 발생했습니다.\n관리자에게 문의하세요.");
            }
        });

    }
}
/*                            회원관리 - 회원관리리스트 상세 end                            */


/*                     회원관리 - 로그인이력 리스트                     */

// 접속일자 오늘 날짜로 세팅
function setTodayDate() {
    var date = new Date();
    var todayDate = date.getFullYear() + "-" + ("0" + (date.getMonth() + 1)).slice(-2) + "-" + ("0" + date.getDate()).slice(-2);

    $("#datePicker1").val(todayDate);
    $("#datePicker2").val(todayDate);
}

// datepicker 어제날짜 버튼
function setYesterDayDate() {
    var date = new Date();
    var yesterDayDate = date.getFullYear() + "-" + ("0" + (date.getMonth() + 1)).slice(-2) + "-" + ("0" + (date.getDate() - 1)).slice(-2);

    $("#datePicker1").val(yesterDayDate);
    $("#datePicker2").val(yesterDayDate);
}

// 검색테이블 초기화
function searchHistoryListReset() {

    // 접속 브라우저 라디오버튼 초기화
    $("input[name='searchLoginBrowser'").attr("checked", false);
    $("#checked_0").prop("checked", true);

    // 접속일자 초기화
    $("#datePicker1").val("");
    $("#datePicker2").val("");

    // 검색어 selectbox 초기화
    $("#searchKey").val("");

    // 검색어 input 초기화
    $("#searchWord").val("");
}

// 로그인이력 리스트 검색
function searchLoginHistoryList() {

    $("#offset").val(0);    // offset을 0으로 설정함으로써 1번 게시글 부터 조회함
    $("#currentPage").val(1);   // selectbox 선택시 현재페이지를 1로 세팅

    var frm = document.getElementById("loginHistoryForm");
    
    frm.method = "post";
    frm.action = "/admin/usermng/userloginhistorylist";
    frm.submit();
}


/*                          메뉴관리 - 메뉴관리 리스트 start                             */
function updateMenu(func) {
    var id = $("#id").val();

    if(confirm("수정하시겠습니까?")) {
        $.ajax({
            url: "/admin/menumng/updatemenuinfo/" + id
            , type: "POST"
            , data: $("#menuInfoForm").serialize()
            , success: function(res) {
                alert(res);

                location.reload();
            }
            , error: function(res) {
                alert("서버요청 중 에러가 발생했습니다.\n관리자에게 문의주세요.");
            }
        });
    }
    
}

function deleteMenu(id) {
    if(confirm("선택한 메뉴를 정말로 삭제하시겠습니까?\n(DB가 삭제되므로 신중히 생각해주세요)")) {
        var id = $("#id").val();
        var tree = $('#menuTree').jstree(true);
        var selected = tree.get_selected();
        var nodeId = selected[0];

        $.ajax({
            url: '/admin/menumng/deletemenu'
            , type: 'POST'
            , data: {id : id}
            , success: function(res) {
                alert(res);
                tree.delete_node(nodeId);
                $('#menuInfoForm')[0].reset();

                $('#fullPath').val('');
                $('#id').val('');
                $('#menuName').val('');
                $('#mapUrl').val('');
                $('#sourceUrl').val('');
                $('#parentId').val('');
                $('#depth').val('');
                $('#sortOrder').val('');
                $("input[name='useYn']").attr("checked", false);
                $('#useYn_Y').prop("checked", true);
                $('#createDtm').val('');
                $('#updateDtm').val('');
            }
            , error: function(res) {
                alert(res);
            }
        });
    }
    
}

function changeUseRole(val,useRoleGubun) {
    let checkedFalse = (useRoleGubun == 'A') ? 'U' : 'A';
    
    $("#useRole" + checkedFalse).closest("label").removeClass("active");
    $("#useRole" + useRoleGubun).closest("label").addClass("active");
    let useRole = $("input[name='useRole']:checked").val();

    $('#menuTree').jstree(true).settings.core.data = {
        url: '/admin/menumng/menujson',
        dataType: 'json',
        data: { useRole: useRole }  // 서버로 useRole 파라미터 전달
    };
    
    $('#menuTree').jstree(true).refresh();  // 트리 갱신

    $('#menuInfoForm')[0].reset();

    $('#fullPath').val('');
    $('#id').val('');
    $('#menuName').val('');
    $('#mapUrl').val('');
    $('#sourceUrl').val('');
    $('#parentId').val('');
    $('#depth').val('');
    $('#sortOrder').val('');
    $("input[name='useYn']").attr("checked", false);
    $('#useYn_Y').prop("checked", true);
    $('#createDtm').val('');
    $('#updateDtm').val('');
}
/*                          메뉴관리 - 메뉴관리 리스트 end                             */


/*                          메뉴관리 - 메뉴접근이력 리스트 start                             */

// 메뉴 접근이력 검색조건 초기화
function searchMenuAccessListReset() {
    
    // 접근 브라우저 초기화
    $("input[name='searchAccessBrowser']").attr("checked", false);
    $("#checked_0").prop("checked", true);
    
    // 접근일자 초기화
    $("#datePicker1").val("");
    $("#datePicker2").val("");
    
    // Url 라디오 버튼 초기화
    $("input[name='urlKind']").attr("checked", false);
    $("#mapUrl").prop("checked", true);
    
    // URL input 초기화
    $("#searchUrlInput").val("");
    
    // 접근메뉴구분 radio 초기화
    $("input[name='searchUseRole']").attr("checekd", false);
    $("#roleChecked_0").prop("checked", true);
    
    // 검색어 selectbox 초기와
    $("#searchKey").val("");
    
    // 검색어 input 초기화
    $("#searchWord").val("");
}

// 메뉴 접근이력 리스트 검색
function searchMenuAccessList() {
    
    $("#offset").val(0);    // offset을 0으로 설정함으로써 1번 게시글 부터 조회함
    $("#currentPage").val(1);   // selectbox 선택시 현재페이지를 1로 세팅
    
    var frm = document.getElementById("menuAccessListForm");
    
    frm.method = "post";
    frm.action = "/admin/menumng/menuaccesslist";
    frm.submit();
}
/*                          메뉴관리 - 메뉴접근이력 리스트 end                             */

/*                          환경설정 start                             */
function registerPopup() {

    var frm = document.getElementById("registerPopupForm");
    frm.method = "POST";
    frm.action = "/admin/settingmng/insertpopupinfo";
    frm.submit();
}

function updatePopup() {
    
    if(confirm("수정하시겠습니까?")) {

        var frm = $("#updatePopupForm")[0];
        var formData = new FormData(frm);

        // 팝업 이미지 변경했는가 체크
        const file = $("#attachFile")[0].files[0];
        if (file) formData.set("isImgUpdate", "imgUpdate");
        // append로 할 경우엔 [ ,imgUpdate ] 와 같이 넘어갈 수 있으므로 set

        $.ajax({
            url: '/admin/settingmng/updatepopupinfo'
            , type: 'POST'
            , enctype:'multipart/form-data'
            , data: formData
            , dataType: 'json'
            , processData: false
            , contentType: false
            , cache: false
            , success: function(res) {
                alert(res.msg);
                var data = res.popupInfo;

                $("#popName").val(data.popName);
                $("#width").val(data.width);
                $("#height").val(data.height);
                $("#left").val(data.left);
                $("#top").val(data.top);
                $("#attachFile").val("");
                $("#popupFileName").text(data.fileName);
                $("#popupImg").attr("src", data.filePath);
                $("#linkUrl").val(data.linkUrl);
                $("#startDtm").val(data.startDtm);
                $("#endDtm").val(data.endDtm);
                $("#useYn").val(data.useYn);
                $("#scrollYn").val(data.scrollYn);
                $("#blankYn").val(data.blankYn);
                $("#oneDayYn").val(data.oneDayYn);
                $("#closeYn").val(data.closeYn);

                $("#isImgUpdate").val("");  // 구분값 초기화

            }
            , error: function(res) {
                alert("서버요청 중 에러가 발생했습니다.\n관리자에게 문의주세요.");
            }
        });
    }
}

function popupAllChecked() {
    var allCheckBox = $("#allCheck_0").is(":checked");
    var isChecked = false;

    isChecked = (allCheckBox) ? true : false;
    $("input[name='allCheck']").prop("checked", isChecked);
}

function deletePopup() {
    var popupArr = [];

    var checkedData = $("input[name='allCheck']:checked");
    if(checkedData.length == 0) {
        alert("삭제할 데이터가 없습니다.");
        return;
    }
    $("input[name='allCheck']:checked").each(function(e) {
        popupArr.push($(this).val());
    });

    if(confirm("정말로 삭제하시겠습니까?\nDB에서 완전히 삭제되므로 복구할 수 없습니다.\n신중히 선택해주세요.")) {
        $.ajax({
            url: '/admin/settingmng/deletepopup'    // 데이터 삭제
            , type: 'POST'
            , data: {popupArr : popupArr}
            , success: function(res) {

                if(res == "success") {
                    alert("삭제 성공했습니다.");

                    $.ajax({
                        url: '/admin/settingmng/selectpopuplistfragment'    // 리스트 갱신
                        , type: 'GET'
                        , dataType: 'html'
                        , success: function (res) {
                            if(res) {
                                $("#popupList").replaceWith(res);
                            } else {
                                $("#popupList").html(`<tr>
                                                        <td colspan="13">데이터가 없습니다.</td> 
                                                    </tr>`);
                            }

                            $("#allCheck_0").prop("checked", false);
                        }
                        , error: function () {
                            alert("리스트 갱신에 실패했습니다.");
                        }
                    });
                }

            }
            , error: function(res) {

            }
        });
    }
}

function saveBanner() {
    var flag = "I";
    var frm;
    var formData;

    const file = $("#attachFile")[0].files[0];
    const fileName = $(".selectedImg").text();

    if(file == undefined && fileName == "") {
        alert("선택된 파일이 없습니다.");
        return;
    } else if(fileName != "") {
        flag = "U";

        frm = $("#bannerInfoForm")[0];
        formData = new FormData(frm);

        if(file != undefined) formData.set("isImgUpdate", "imgUpdate");
    }
    
    if(flag == "I") {   // 신규 등록시 배너 최대 개수 체크 및 저장
        var listSize = $(".bannerList table").find("tr:last").find("td:first").text();
        if(listSize >= 5) {
            alert("배너이미지 등록 최대 갯수는 5개입니다.");
            return;
        }
        
        if(confirm("저장하시겠습니까?")) {
            var frm = document.getElementById("bannerInfoForm");
            frm.method = "POST";
            frm.action = "/admin/settingmng/insertbannerinfo";
            frm.submit();
        }
    } else {    // 배너 수정시
        if(confirm("수정하시겠습니까?")) {

            $.ajax({
                url: '/admin/settingmng/updatebannerinfo'
                , type: 'POST'
                , enctype:'multipart/form-data'
                , data: formData
                , dataType: 'json'
                , processData: false
                , contentType: false
                , cache: false
                , success: function(res) {
                    if(res.msg == "success") {
                        alert("수정되었습니다.");

                        $.ajax({
                            url: '/admin/settingmng/selectbannerlistfragment'
                            , type: 'GET'
                            , dataType: 'html'
                            , success: function(res) {
                                if(res) {
                                    $("#changeView").replaceWith(res);
                                } else {
                                    $("#changeView").html(`
                                            <tr>
                                                <td colspan="5">데이터가 없습니다.</td>
                                            </tr>
                                        `);
                                }
                            }
                            , error: function(res) {
                                alert("리스트 갱신에 실패했습니다.");
                            }
                        });

                    resetBannerInfo();

                    } else {
                        alert("수정에 실패했습니다.");
                    }
                }
                , error: function(res) {
                    alert("서버요청중 에러가 발생했습니다.\n관리자에게 문의주세요.");
                }
            });
        }
    }
}

function updateBanner(bannerId) {
    var useYn = $("#useYn_" + bannerId).text();
    var sortOrder = $("#sortOrder_" + bannerId).text();
    var fileName = $("#fileName_" + bannerId).val();
    var filePath = $("#filePath_" + bannerId).val();
    var linkUrl = $("#linkUrl_" + bannerId).val();
    var attachId = $("#attachId_" + bannerId).val();

    $("#id").val(bannerId);

    $("input[name='useYn']").attr("checked", false);
    $("#useYn_" + useYn).prop("checked", true);

    $("input[name='sortOrder']").attr("checked", false);
    $("#sortOrder" + sortOrder).prop("checked", true);

    $(".selectedImg").text(fileName);
    $("#linkUrl").val(linkUrl);

    $(".bannerImageDiv img").attr("src", filePath);

    $("#attachId").val(attachId);

    $("#bannerSaveBtn").text("수정하기");
}

function resetBannerInfo() {
    $("input[name='useYn']").attr("checked", false);
    $("#useYn_Y").prop("checked", true);

    $("input[name='sortOrder']").attr("checked", false);
    $("#sortOrder1").prop("checked", true);

    $("#attachFile").val("");

    $(".selectedImg").text("");
    $("#linkUrl").val("");

    $(".bannerImageDiv img").attr("src", "");
    $("#attachId").val("");
    $("#bannerSaveBtn").text("저장하기");
}

function deleteBanner(bannerId, attachId) {
    var tableRow = $("#bannerInfoTable > tbody tr").length;

    if(tableRow == 1) {
        alert("배너는 최소 하나가 있어야합니다.");
        return;
    }

    if(confirm("정말로 삭제하시겠습니까?\nDB에서 완전히 삭제되므로 복구할 수 없습니다.\n신중히 선택해주세요.")) {
        $.ajax({
            url: '/admin/settingmng/deletebanner'
            , type: 'POST'
            , data: {id : bannerId, attachId : attachId}
            , success: function(res) {
                if(res.msg == "success") {
                    alert("삭제되었습니다.");

                    $.ajax({
                        url: '/admin/settingmng/selectbannerlistfragment'
                        , type: 'GET'
                        , dataType: 'html'
                        , success: function(res) {
                            if(res) {
                                $("#changeView").replaceWith(res);
                            } else {
                                $("#changeView").html(`
                                        <tr>
                                            <td colspan="5">데이터가 없습니다.</td>
                                        </tr>
                                    `);
                            }
                        }
                        , error: function(res) {
                            alert("리스트 갱신에 실패했습니다.");
                        }
                    });
                    resetBannerInfo();
                } else {
                    alert("삭제 실패했습니다.");
                }
            }
            , error: function(res) {
                alert("서버요청중 에러가 발생했습니다.\n관리자에게 문의주세요.");
            }
        });
    }
}
/*                          환경설정 end                             */



/*                                공통                                     */

function goListPageChange(pageNum, menuName) { // 페이지 이동
    
    /*
    -------------------- 공통사용 -----------------------
        userInfoList : 회원관리 - 회원관리리스트
        userLoginHistoryList : 회원관리 - 로그인이력 리스트
        menuAccessList : 메뉴관리 - 메뉴접근이력 리스트
    ----------------------------------------------------
    */

    $("#currentPage").val(pageNum); // 페이지 이동 시 선택한 페이지를 currentPage에 세팅

    var frm = document.forms[0]; // document의 첫번째 form 을 지정 (search 테이블)

    frm.submit();
}

function goSubPageChange(pageNum, menuName) { // 서브 페이지 이동
    
    /*
    -------------------- 공통사용 -----------------------
        userInfoEdit : 회원관리 - 회원관리리스트 - 상세페이지
    ----------------------------------------------------
    */

    var searchDTO = {
        subCurrentPage: pageNum
        , subMaxPage_10: 10
        , subPageSize: 10
        , offset: (pageNum - 1) * 10
    };

    var id = $("#id").val();

    $.ajax({
        url: '/admin/usermng/usersubpaging/' + id
        , type: 'GET'
        , data: searchDTO
        , success: function(response) {
            // 데이터 갱신
            updatePopupContent(response);
            updatePagination(response.pagination);
        }
        , error: function(xhr, status, error) {
            console.error("데이터를 불러오는 데 실패했습니다.");
        }
    });
}

// 팝업 내 데이터를 업데이트
function updatePopupContent(response) {
    var htmlContent = '';
    
    // 로그인 이력 목록을 HTML로 생성
    response.loginHistoryList.forEach(function(loginData) {
        htmlContent += `<tr>
                            <td>${loginData.rnum}</td>
                            <td>${loginData.loginIp}</td>
                            <td>${loginData.loginBrowser}</td>
                            <td>${loginData.loginDtm}</td>
                        </tr>`;
    });

    // 팝업 내용 갱신
    $('#popup-content').html(htmlContent); 
}

// 페이징 정보 갱신 함수
function updatePagination(pagination) {
    var paginationHtml = '';
    var totalPages = pagination.totalPages;
    var subCurrentPage = pagination.subCurrentPage;
    var startPage = pagination.start;
    var endPage = pagination.end;

    // 맨 첫 페이지와 이전 페이지 버튼
    paginationHtml += `<li class="page-item ${subCurrentPage === 1 ? 'disabled' : ''}">
                            <a href="#" class="page-link" onclick="goSubPageChange(1)"><<</a>
                        </li>
                        <li class="page-item ${subCurrentPage === 1 ? 'disabled' : ''}">
                            <a href="#" class="page-link" onclick="goSubPageChange(${subCurrentPage - 1})"><</a>
                        </li>`;

    // 페이지 번호 버튼
    for (var i = startPage; i <= endPage; i++) {
        paginationHtml += `<li class="page-item ${subCurrentPage === i ? 'active' : ''}">
                                <a href="#" class="page-link" onclick="goSubPageChange(${i})">${i}</a>
                            </li>`;
    }

    // 다음 페이지와 마지막 페이지 버튼
    paginationHtml += `<li class="page-item ${subCurrentPage === totalPages ? 'disabled' : ''}">
                            <a href="#" class="page-link" onclick="goSubPageChange(${subCurrentPage + 1})">></a>
                        </li>
                        <li class="page-item ${subCurrentPage === totalPages ? 'disabled' : ''}">
                            <a href="#" class="page-link" onclick="goSubPageChange(${totalPages})">>></a>
                        </li>`;

    // 페이징 버튼을 해당 컨테이너에 업데이트
    $('#pagination-container').html(paginationHtml);
}

function formatDate(date) {
    
    var d = new Date(date),
    
    month = '' + (d.getMonth() + 1) , 
    day = '' + d.getDate(), 
    year = d.getFullYear(),
    hour = '' + d.getHours(),
    minute = '' + d.getMinutes(),
    second = '' + d.getSeconds();
    
    if (month.length < 2) month = '0' + month; 
    if (day.length < 2) day = '0' + day; 
    if (hour.length < 2) hour = '0' + hour; 
    if (minute.length < 2) minute = '0' + minute; 
    if (second.length < 2) second = '0' + second; 
    
    return [year, month, day].join('-') + ' ' + [hour, minute, second].join(':');
  
  }

// 관리자 리스트 엑셀다운로드 공통
function excelDownload(formName, docKind) {
    /*
        --------------- docKind ---------------
        userInfoList : 회원관리리스트
        loginHistoryList : 로그인이력 리스트
        menuAccessList : 메뉴접근이력 리스트
        ---------------------------------------
    */

    var totalCount = $("#totalCount").val();
    if(totalCount == 0) {
        alert("데이터가 없습니다.");
        return;
    }

    var thArr = []; // th 항목 배열
    var tr = $("#excelList tr:eq(0)").children();

    var startIdx = 0;
    
    // 인덱스 0은 체크박스이므로 1부터 시작
    if(docKind == 'userInfoList') startIdx = 1;
    
    for(let i=startIdx; i<tr.size(); i++) { 
        thArr.push(tr.eq(i).text()); // 배열에 th 항목 push
    }

    $("#excelName").val(docKind);
    $("#header").val(thArr);

    var frm = document.getElementById(formName);
    frm.method = "post";
    frm.action = "/admin/exceldownload";
    frm.submit();
}

function updateCompInfo() {

    if(confirm("수정하시겠습니까?")) {
        $.ajax({
            url: "/admin/settingmng/updatecompanyinfo"
            , type: "POST"
            , data: $("#companyInfoForm").serialize()
            , dataType: 'text'
            , success: function(res) {
                if(res == "success") {
                    alert("수정되었습니다.");
                    changeCompanyViewFragment();
                } else {
                    alert("수정에 실패했습니다.");
                }
            }
            , error: function(res) {
                alert(res);
            }
        });
    }
}

function changeCompanyViewFragment() {
    $.ajax({
        url: '/admin/settingmng/changecompanyinfofragment'
        , type: 'GET'
        , dataType: 'html'
        , success: function(res) {
            console.log(res);
            $("#companyInfoView").replaceWith(res);
        }
        , error: function(res) {

        }
    });
}