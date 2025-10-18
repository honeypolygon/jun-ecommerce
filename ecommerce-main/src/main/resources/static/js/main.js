document.addEventListener("DOMContentLoaded", function () {
  const topBtn = document.getElementById("topbtn");
  const floatingMenu = document.querySelector(".floating-menu");

  // top scroll btn
  topBtn.addEventListener("click", function (e) {
    e.preventDefault();
    window.scrollTo({
      top: 0,
      behavior: "smooth"
    });
  });

  // floating menu
  function toggleFloatingMenu() {
    if (window.innerWidth < 992) {
      if (floatingMenu) floatingMenu.style.display = "none";
      if (topBtn) topBtn.style.display = "none";
    } else {
      if (floatingMenu) floatingMenu.style.display = "block";
      if (topBtn) topBtn.style.display = "block";
    }
  }

  toggleFloatingMenu(); // Initial check
  window.addEventListener("resize", toggleFloatingMenu); // Check on resize
});
