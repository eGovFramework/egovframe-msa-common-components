// CSRF 토큰 자동 첨부 (XHR·jQuery·fetch 헤더, POST form 히든 필드)
(function () {
    const SAFE_METHODS = /^(GET|HEAD|OPTIONS|TRACE)$/i;

    function meta(name) {
        const el = document.querySelector('meta[name="' + name + '"]');
        return el ? el.getAttribute('content') : null;
    }

    function isSameOrigin(url) {
        try {
            return new URL(url, window.location.href).origin === window.location.origin;
        } catch (e) {
            return false;
        }
    }

    const originalOpen = XMLHttpRequest.prototype.open;
    const originalSend = XMLHttpRequest.prototype.send;
    XMLHttpRequest.prototype.open = function (method, url) {
        this._csrfRequired = !SAFE_METHODS.test(method) && isSameOrigin(url);
        return originalOpen.apply(this, arguments);
    };
    XMLHttpRequest.prototype.send = function () {
        const token = meta('_csrf');
        if (this._csrfRequired && token) {
            this.setRequestHeader(meta('_csrf_header'), token);
        }
        return originalSend.apply(this, arguments);
    };

    if (window.fetch) {
        const originalFetch = window.fetch;
        window.fetch = function (input, init) {
            init = init || {};
            const method = init.method || (input instanceof Request ? input.method : 'GET');
            const url = input instanceof Request ? input.url : input;
            const token = meta('_csrf');
            if (token && !SAFE_METHODS.test(method) && isSameOrigin(url)) {
                const headers = new Headers(init.headers || (input instanceof Request ? input.headers : undefined));
                headers.set(meta('_csrf_header'), token);
                init.headers = headers;
            }
            return originalFetch.call(this, input, init);
        };
    }

    function appendToken(form) {
        const token = meta('_csrf');
        const name = meta('_csrf_parameter');
        if (!token || !name || (form.method || '').toUpperCase() !== 'POST' || !isSameOrigin(form.action)) {
            return;
        }
        let input = form.querySelector('input[name="' + name + '"]');
        if (!input) {
            input = document.createElement('input');
            input.type = 'hidden';
            input.name = name;
            form.appendChild(input);
        }
        input.value = token;
    }

    const originalSubmit = HTMLFormElement.prototype.submit;
    HTMLFormElement.prototype.submit = function () {
        appendToken(this);
        return originalSubmit.apply(this, arguments);
    };
    document.addEventListener('submit', function (event) {
        appendToken(event.target);
    }, true);
})();
