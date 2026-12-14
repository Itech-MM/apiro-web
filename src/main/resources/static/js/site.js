(function () {
    var root = document.documentElement;
    var toggle = document.getElementById('theme-toggle');

    function currentTheme() {
        return root.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
    }

    function syncToggleLabel() {
        if (!toggle) {
            return;
        }
        var theme = currentTheme();
        toggle.setAttribute('aria-pressed', theme === 'dark' ? 'true' : 'false');
        toggle.setAttribute('title', theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme');
    }

    if (toggle) {
        syncToggleLabel();
        toggle.addEventListener('click', function () {
            var next = currentTheme() === 'dark' ? 'light' : 'dark';
            root.setAttribute('data-theme', next);
            try {
                localStorage.setItem('apiro-theme', next);
            } catch (e) {}
            syncToggleLabel();
        });
    }

    function initTabGroup(groupName) {
        var tablist = document.querySelector('[data-tabs="' + groupName + '"]');
        if (!tablist) {
            return null;
        }
        var tabs = Array.prototype.slice.call(tablist.querySelectorAll('[role="tab"]'));
        var scope = tablist.closest('section, .cli-terminal') || document;
        var panels = Array.prototype.slice.call(scope.querySelectorAll('[data-panel]'));

        function activate(tabId, shouldFocus) {
            tabs.forEach(function (tab) {
                var selected = tab.getAttribute('data-tab') === tabId;
                tab.setAttribute('aria-selected', selected ? 'true' : 'false');
                tab.setAttribute('tabindex', selected ? '0' : '-1');
                if (selected && shouldFocus) {
                    tab.focus();
                }
            });
            panels.forEach(function (panel) {
                if (panel.getAttribute('data-panel') === tabId) {
                    panel.removeAttribute('hidden');
                } else {
                    panel.setAttribute('hidden', '');
                }
            });
        }

        tabs.forEach(function (tab, index) {
            tab.addEventListener('click', function () {
                activate(tab.getAttribute('data-tab'), false);
            });
            tab.addEventListener('keydown', function (event) {
                var nextIndex = null;
                if (event.key === 'ArrowRight') {
                    nextIndex = (index + 1) % tabs.length;
                } else if (event.key === 'ArrowLeft') {
                    nextIndex = (index - 1 + tabs.length) % tabs.length;
                }
                if (nextIndex !== null) {
                    event.preventDefault();
                    activate(tabs[nextIndex].getAttribute('data-tab'), true);
                }
            });
        });

        return activate;
    }

    var activateWorkbench = initTabGroup('workbench');
    initTabGroup('cli');

    function syncWorkbenchHash() {
        if (!activateWorkbench) {
            return;
        }
        var hash = window.location.hash.replace('#', '');
        if (hash === 'features' || hash === 'workflows' || hash === 'mocks') {
            activateWorkbench(hash, false);
        }
    }

    syncWorkbenchHash();
    window.addEventListener('hashchange', syncWorkbenchHash);

    function appendToken(parent, text, cls) {
        if (!text) {
            return;
        }
        if (!cls) {
            parent.appendChild(document.createTextNode(text));
            return;
        }
        var span = document.createElement('span');
        span.className = cls;
        span.textContent = text;
        parent.appendChild(span);
    }

    function formatTerminalLine(parent, line) {
        if (line.indexOf('$ ') === 0) {
            appendToken(parent, '$ ', 'tok-prompt');
            var parts = line.slice(2).split(/(\s+)/);
            parts.forEach(function (part) {
                if (/^--?[a-zA-Z0-9-]+$/.test(part)) {
                    appendToken(parent, part, 'tok-flag');
                } else if (/^".*"$/.test(part)) {
                    appendToken(parent, part, 'tok-str');
                } else if (/^\s+$/.test(part)) {
                    appendToken(parent, part, null);
                } else {
                    appendToken(parent, part, 'tok-cmd');
                }
            });
            return;
        }
        if (/\[(PASSED|on )\]/i.test(line) || /^Scenario passed/.test(line) || /^HTTP 2\d\d/.test(line) || /^Mock server listening/.test(line)) {
            var badgeMatch = line.match(/^(\s*)(\[(?:PASSED|on )\])(.*)$/);
            if (badgeMatch) {
                appendToken(parent, badgeMatch[1], null);
                appendToken(parent, badgeMatch[2], 'tok-ok');
                appendToken(parent, badgeMatch[3], null);
            } else {
                appendToken(parent, line, 'tok-ok');
            }
            return;
        }
        if (/\[(WARN|SKIPPED)\]/.test(line)) {
            var warnMatch = line.match(/^(\s*)(\[(?:WARN|SKIPPED)\])(.*)$/);
            if (warnMatch) {
                appendToken(parent, warnMatch[1], null);
                appendToken(parent, warnMatch[2], 'tok-warn');
                appendToken(parent, warnMatch[3], null);
            } else {
                appendToken(parent, line, 'tok-warn');
            }
            return;
        }
        if (/\[(ERROR|FAILED|off)\]/.test(line) || /^Summary:/.test(line)) {
            var errMatch = line.match(/^(\s*)(\[(?:ERROR|FAILED|off)\])(.*)$/);
            if (errMatch) {
                appendToken(parent, errMatch[1], null);
                appendToken(parent, errMatch[2], errMatch[2] === '[off]' ? 'tok-muted' : 'tok-err');
                appendToken(parent, errMatch[3], null);
            } else {
                appendToken(parent, line, 'tok-warn');
            }
            return;
        }
        var jsonMatch = line.match(/^(\s*)("[^"]+")(:\s*)(.*)$/);
        if (jsonMatch) {
            appendToken(parent, jsonMatch[1], null);
            appendToken(parent, jsonMatch[2], 'tok-key');
            appendToken(parent, jsonMatch[3], null);
            var val = jsonMatch[4];
            if (/^"/.test(val)) {
                appendToken(parent, val, 'tok-str');
            } else if (/^(true|false|null|[0-9.-]+)/.test(val)) {
                appendToken(parent, val, 'tok-num');
            } else {
                appendToken(parent, val, null);
            }
            return;
        }
        if (/^\s+Fix:/.test(line)) {
            var fixMatch = line.match(/^(\s+Fix:\s*)(.*)$/);
            appendToken(parent, fixMatch[1], 'tok-prompt');
            appendToken(parent, fixMatch[2], 'tok-cmd');
            return;
        }
        if (/^(Project:|Environments|Scenarios|Requests|Running scenario:|Doctor:|Loaded |Watching )/.test(line)) {
            appendToken(parent, line, 'tok-muted');
            return;
        }
        appendToken(parent, line, null);
    }

    document.querySelectorAll('code.language-terminal').forEach(function (codeEl) {
        var raw = (codeEl.textContent || '').replace(/\n$/, '');
        var lines = raw.split('\n');
        codeEl.textContent = '';
        lines.forEach(function (line, index) {
            formatTerminalLine(codeEl, line);
            if (index < lines.length - 1) {
                codeEl.appendChild(document.createTextNode('\n'));
            }
        });
    });

    var blocks = document.querySelectorAll('.doc pre, .steps pre, .cli-pane pre');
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
