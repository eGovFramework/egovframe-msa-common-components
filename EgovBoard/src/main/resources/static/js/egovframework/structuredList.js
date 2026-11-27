/*
 * KRDS 구조화 목록 : PC 는 표형(.egov-list-table), 모바일(767px 이하)은 기본형(.egov-list)
 *
 * 각 목록 화면은 기존처럼 tbody 에 행(tr)을 그리고, 이 스크립트가 행이 바뀔 때마다
 * 바로 뒤의 ul.egov-list 에 카드(li.structured-item)를 만든다.
 *  - 첫 칸 체크박스·번호 → card-top, 링크가 있는 첫 칸 → 제목(c-tit), 나머지 칸 → key/value
 *  - 표는 내용 기준 폭으로 배분하고 넘치면 가로 스크롤한다(egovframe.css).
 *  - 카드의 링크·버튼 클릭은 원본 행 요소의 click() 으로, 입력 요소는 원본 값과 양방향 동기화한다.
 *    (복제 요소의 id/name 은 제거하므로 폼 전송·선택자에 영향을 주지 않는다)
 */
(function () {
    'use strict';

    var CLICKABLE = 'a, button, [onclick], [role="button"], .krds-btn';
    var FIELD = 'input, select, textarea';

    function text(el) {
        return (el.textContent || '').replace(/\s+/g, ' ').trim();
    }

    function headerTexts(table) {
        var ths = table.querySelectorAll('thead tr:last-child th');
        return Array.prototype.map.call(ths, function (th) {
            return text(th);
        });
    }

    function isCheckCell(td) {
        var fields = td.querySelectorAll('input:not([type="hidden"])');
        return fields.length === 1 && fields[0].type === 'checkbox' && text(td) === '';
    }

    function isNumberCell(td) {
        return td.children.length === 0 && /^\d+$/.test(text(td));
    }

    function stripIds(el) {
        [el].concat(Array.prototype.slice.call(el.querySelectorAll('*'))).forEach(function (node) {
            node.removeAttribute('id');
            node.removeAttribute('name');
            if (node.tagName === 'LABEL') node.removeAttribute('for');
        });
    }

    /* 원본 셀의 내용을 복제하고, 동작은 원본 요소로 위임한다. */
    function cloneCell(td) {
        var frag = document.createElement('span');
        Array.prototype.forEach.call(td.childNodes, function (n) {
            frag.appendChild(n.cloneNode(true));
        });

        var origFields = td.querySelectorAll(FIELD);
        var copyFields = frag.querySelectorAll(FIELD);
        Array.prototype.forEach.call(copyFields, function (copy, i) {
            var orig = origFields[i];
            if (!orig) return;
            copy.removeAttribute('onclick');
            copy.removeAttribute('onchange');
            if (orig.type === 'checkbox' || orig.type === 'radio') {
                copy.checked = orig.checked;
            } else {
                copy.value = orig.value;
            }
            copy.addEventListener('change', function (e) {
                e.stopPropagation();
                if (orig.type === 'checkbox' || orig.type === 'radio') {
                    if (orig.checked !== copy.checked) orig.click();
                } else {
                    orig.value = copy.value;
                    orig.dispatchEvent(new Event('change', {bubbles: true}));
                    if (window.jQuery) window.jQuery(orig).trigger('change');
                }
            });
            copy.addEventListener('click', function (e) {
                e.stopPropagation();
            });
            orig._egovListCopy = copy;
        });

        var origClicks = td.querySelectorAll(CLICKABLE);
        var copyClicks = frag.querySelectorAll(CLICKABLE);
        Array.prototype.forEach.call(copyClicks, function (copy, i) {
            var orig = origClicks[i];
            if (!orig || copy.matches(FIELD)) return;
            copy.removeAttribute('onclick');
            copy.addEventListener('click', function (e) {
                e.preventDefault();
                e.stopPropagation();
                orig.click();
            });
        });

        stripIds(frag);
        return frag;
    }

    function el(tag, className, child) {
        var node = document.createElement(tag);
        if (className) node.className = className;
        if (child) node.appendChild(child);
        return node;
    }

    function buildItem(tr, headers) {
        var cells = Array.prototype.slice.call(tr.children);
        var li = el('li', 'structured-item');
        var inner = el('div', 'in');
        var top = el('div', 'card-top');
        var body = el('div', 'card-body');
        var cont = el('div', 'c-text');

        var rest = [];
        cells.forEach(function (td, i) {
            if (rest.length === 0 && isCheckCell(td)) {
                top.appendChild(el('span', 'list-check', cloneCell(td)));
            } else if (rest.length === 0 && isNumberCell(td)) {
                var no = el('span', 'list-no');
                var label = el('span', 'sr-only');
                label.textContent = headers[i] || 'No';
                no.appendChild(label);
                no.appendChild(cloneCell(td));
                top.appendChild(no);
            } else {
                rest.push({td: td, key: headers[i] || ''});
            }
        });

        var titleIdx = rest.findIndex(function (c) {
            return c.td.querySelector(CLICKABLE) && !c.td.querySelector(FIELD);
        });
        if (titleIdx < 0) titleIdx = 0;

        rest.forEach(function (c, i) {
            if (i === titleIdx) {
                var tit = el('p', 'c-tit');
                tit.appendChild(el('span', 'span', cloneCell(c.td)));
                cont.insertBefore(tit, cont.firstChild);
                return;
            }
            var p = el('p', 'c-date');
            var key = el('strong', 'key');
            key.textContent = c.key;
            p.appendChild(key);
            p.appendChild(el('span', 'value', cloneCell(c.td)));
            cont.appendChild(p);
        });

        if (top.childNodes.length) inner.appendChild(top);
        body.appendChild(cont);
        inner.appendChild(body);
        li.appendChild(inner);
        return li;
    }

    function render(wrap) {
        var table = wrap.querySelector('table');
        var list = wrap.nextElementSibling;
        if (!table || !list || !list.classList.contains('egov-list')) return;

        var headers = headerTexts(table);
        var rows = table.querySelectorAll('tbody > tr');
        // 공백 없는 짧은 값(ID, 날짜 등)은 좁은 표에서도 줄바꿈하지 않도록 표시 (egovframe.css 컨테이너 쿼리)
        table.querySelectorAll('tbody td').forEach(function (td) {
            var t = text(td);
            td.classList.toggle('egov-nowrap', t !== '' && !/\s/.test(t) && t.length <= 30);
        });
        list.innerHTML = '';
        Array.prototype.forEach.call(rows, function (tr) {
            if (tr.children.length === 1 && tr.children[0].colSpan > 1) {
                var empty = el('li', 'egov-list-empty');
                empty.appendChild(cloneCell(tr.children[0]));
                list.appendChild(empty);
            } else if (tr.children.length) {
                list.appendChild(buildItem(tr, headers));
            }
        });
    }

    function watch(wrap) {
        if (wrap._egovListWatched) return;
        wrap._egovListWatched = true;
        var tbody = wrap.querySelector('tbody');
        if (!tbody) return;

        var pending = false;
        var schedule = function () {
            if (pending) return;
            pending = true;
            setTimeout(function () {
                pending = false;
                render(wrap);
            }, 0);
        };
        new MutationObserver(schedule).observe(tbody, {childList: true, subtree: true, characterData: true});

        // 전체선택 등 스크립트로 바뀐 원본 체크 상태를 카드에 반영
        wrap.addEventListener('change', function (e) {
            var copy = e.target._egovListCopy;
            if (copy) copy.checked = e.target.checked;
        });
        wrap.addEventListener('click', function () {
            setTimeout(function () {
                wrap.querySelectorAll(FIELD).forEach(function (orig) {
                    if (orig._egovListCopy && (orig.type === 'checkbox' || orig.type === 'radio')) {
                        orig._egovListCopy.checked = orig.checked;
                    }
                });
            }, 0);
        });
        render(wrap);
    }

    function init(root) {
        (root || document).querySelectorAll('.egov-list-table').forEach(watch);
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () {
            init();
        });
    } else {
        init();
    }

    // 모달로 불러오는 목록(팝업) 대응
    new MutationObserver(function (mutations) {
        mutations.forEach(function (m) {
            m.addedNodes.forEach(function (n) {
                if (n.nodeType !== 1) return;
                if (n.classList.contains('egov-list-table')) watch(n);
                else if (n.querySelector('.egov-list-table')) init(n);
            });
        });
    }).observe(document.documentElement, {childList: true, subtree: true});

    window.egovStructuredList = {init: init};
})();
