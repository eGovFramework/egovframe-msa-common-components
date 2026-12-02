const contextPath = $('#contextPathHolder').attr('data-contextPath') ? $('#contextPathHolder').attr('data-contextPath') : '';

function notNullCheck(value) {
    return !(value === '' || value == null || (typeof value == 'object' && !Object.keys(value).length));
}

// 키보드 접근성
document.addEventListener("keydown", function (event) {
    if (event.key === "Enter") {
        const targetElement = event.target;
        if (targetElement.hasAttribute("onclick")) {
            targetElement.onclick();
        }
    }
});

// 반응형: 1024px 미만에서 좌측 내비게이션(LNB)을 오프캔버스 드로어로 여닫기
const lnbMobileToggle = {
    init() {
        this.toggleBtn = document.getElementById("lnb-mobile-toggle");
        this.lnb = document.getElementById("krds-side-navigation");
        this.backdrop = document.getElementById("lnb-mobile-backdrop");
        if (!this.toggleBtn || !this.lnb || !this.backdrop) return;

        this.toggleBtn.addEventListener("click", () => {
            this.lnb.classList.contains("is-active") ? this.close() : this.open();
        });
        this.backdrop.addEventListener("click", () => this.close());
        document.addEventListener("keyup", (event) => {
            if (event.key === "Escape" && this.lnb.classList.contains("is-active")) this.close();
        });
        window.addEventListener("resize", () => {
            if (window.innerWidth >= 1024) this.close();
        });
    },
    open() {
        this.lnb.classList.add("is-active");
        this.backdrop.classList.add("is-active");
        document.body.classList.add("is-lnb-open");
        this.toggleBtn.setAttribute("aria-expanded", "true");
        if (typeof common !== "undefined" && common.focusTrap) common.focusTrap(this.lnb);
    },
    close() {
        this.lnb.classList.remove("is-active");
        this.backdrop.classList.remove("is-active");
        document.body.classList.remove("is-lnb-open");
        this.toggleBtn.setAttribute("aria-expanded", "false");
    },
};

document.addEventListener("DOMContentLoaded", () => lnbMobileToggle.init());