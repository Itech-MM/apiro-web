(function () {
    var root = document.documentElement;
    var toggle = document.getElementById('theme-toggle');

    function currentTheme() {
        var explicit = root.getAttribute('data-theme');
        if (explicit === 'light' || explicit === 'dark') {
            return explicit;
        }
        return window.matchMedia && window.matchMedia('(prefers-color-scheme: light)').matches
            ? 'light'
            : 'dark';
    }

    function syncToggleLabel() {
        if (!toggle) {
            return;
        }
        var theme = currentTheme();
        toggle.setAttribute('aria-pressed', theme === 'light' ? 'true' : 'false');
        toggle.setAttribute('title', theme === 'light' ? 'Switch to dark theme' : 'Switch to light theme');
    }

    if (toggle) {
        syncToggleLabel();
        toggle.addEventListener('click', function () {
            var next = currentTheme() === 'light' ? 'dark' : 'light';
            root.setAttribute('data-theme', next);
            try {
                localStorage.setItem('apiro-theme', next);
            } catch (e) {}
            syncToggleLabel();
        });
    }

    var blocks = document.querySelectorAll('.doc pre, .steps pre');
    blocks.forEach(function (pre) {
        var code = pre.querySelector('code');
        if (!code || !navigator.clipboard) {
            return;
        }
        var wrap = document.createElement('div');
        wrap.className = 'code-block';
        pre.parentNode.insertBefore(wrap, pre);
        wrap.appendChild(pre);

        var button = document.createElement('button');
        button.type = 'button';
        button.className = 'copy-code';
        button.textContent = 'Copy';
        button.setAttribute('aria-label', 'Copy code snippet');
        button.addEventListener('click', function () {
            navigator.clipboard.writeText(code.textContent || '').then(function () {
                button.textContent = 'Copied';
                button.classList.add('copied');
                window.setTimeout(function () {
                    button.textContent = 'Copy';
                    button.classList.remove('copied');
                }, 1600);
            }).catch(function () {});
        });
        wrap.appendChild(button);
    });

    var switcher = document.querySelector('.docs-switch');
    if (switcher) {
        document.addEventListener('click', function (event) {
            if (!switcher.contains(event.target)) {
                switcher.open = false;
            }
        });
        switcher.addEventListener('keydown', function (event) {
            if (event.key === 'Escape' && switcher.open) {
                switcher.open = false;
                switcher.querySelector('summary').focus();
            }
        });
    }

    var links = document.querySelectorAll('a[href]');
    links.forEach(function (link) {
        var href = link.getAttribute('href') || '';
        if (!href || href.charAt(0) === '#') {
            return;
        }
        var isDownload = link.hasAttribute('download')
            || /\/releases\/download\//i.test(href)
            || /\.(deb|rpm|dmg|pkg|msi|exe|tar\.gz|zip)(\?.*)?$/i.test(href);
        if (isDownload) {
            link.removeAttribute('target');
            return;
        }
        try {
            var parsed = new URL(link.href, window.location.href);
            if (parsed.origin !== window.location.origin) {
                link.setAttribute('target', '_blank');
                link.setAttribute('rel', 'noopener noreferrer');
            }
        } catch (e) {}
    });
})();
