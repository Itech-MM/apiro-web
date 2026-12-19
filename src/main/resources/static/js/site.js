(function () {
    var root = document.documentElement;
    var toggle = document.getElementById('theme-toggle');

    function currentTheme() {
        return root.getAttribute('data-theme') === 'light' ? 'light' : 'dark';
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
                if (selected && tab.scrollIntoView && window.matchMedia && window.matchMedia('(max-width: 899px)').matches) {
                    tab.scrollIntoView({ behavior: 'smooth', inline: 'center', block: 'nearest' });
                }
                if (selected && shouldFocus) {
                    tab.focus();
                }
            });
            panels.forEach(function (panel) {
                if (panel.getAttribute('data-panel') === tabId) {
                    panel.removeAttribute('hidden');
                    var vid = panel.querySelector('video');
                    if (vid && vid.play && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
                        vid.currentTime = 0;
                        vid.play().catch(function () {});
                    }
                } else {
                    var hiddenVid = panel.querySelector('video');
                    if (hiddenVid && hiddenVid.pause) {
                        hiddenVid.pause();
                    }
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
        if (hash === 'workspace' || hash === 'features' || hash === 'workflows' || hash === 'mocks') {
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

    (function initHeroSpotlights() {
        var container = document.querySelector('[data-hero-spotlights]');
        if (!container) {
            return;
        }
        var reducedMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        var palette = [
            'radial-gradient(circle, rgba(255, 255, 255, 0.98) 0%, rgba(186, 230, 253, 0.72) 24%, rgba(125, 211, 252, 0.18) 52%, rgba(56, 189, 248, 0) 76%)',
            'radial-gradient(circle, rgba(255, 255, 255, 0.96) 0%, rgba(224, 231, 255, 0.68) 24%, rgba(165, 180, 252, 0.16) 52%, rgba(129, 140, 248, 0) 76%)',
            'radial-gradient(circle, rgba(255, 255, 255, 0.95) 0%, rgba(204, 251, 241, 0.64) 24%, rgba(94, 234, 212, 0.15) 52%, rgba(16, 185, 129, 0) 76%)',
            'radial-gradient(circle, rgba(255, 255, 255, 0.96) 0%, rgba(219, 234, 254, 0.68) 24%, rgba(147, 197, 253, 0.16) 52%, rgba(59, 130, 246, 0) 76%)'
        ];
        var specs = [
            { size: 6,  x: 0.08, y: 0.18, minOp: 0.22, maxOp: 0.64 },
            { size: 8,  x: 0.16, y: 0.34, minOp: 0.26, maxOp: 0.70 },
            { size: 5,  x: 0.24, y: 0.14, minOp: 0.22, maxOp: 0.62 },
            { size: 10, x: 0.34, y: 0.22, minOp: 0.30, maxOp: 0.78 },
            { size: 6,  x: 0.44, y: 0.12, minOp: 0.24, maxOp: 0.66 },
            { size: 7,  x: 0.52, y: 0.28, minOp: 0.28, maxOp: 0.74 },
            { size: 9,  x: 0.62, y: 0.16, minOp: 0.30, maxOp: 0.80 },
            { size: 5,  x: 0.70, y: 0.30, minOp: 0.26, maxOp: 0.72 },
            { size: 11, x: 0.78, y: 0.18, minOp: 0.34, maxOp: 0.86 },
            { size: 6,  x: 0.86, y: 0.26, minOp: 0.28, maxOp: 0.74 },
            { size: 8,  x: 0.92, y: 0.42, minOp: 0.28, maxOp: 0.76 },
            { size: 5,  x: 0.82, y: 0.52, minOp: 0.26, maxOp: 0.72 },
            { size: 9,  x: 0.72, y: 0.46, minOp: 0.30, maxOp: 0.80 },
            { size: 7,  x: 0.60, y: 0.58, minOp: 0.26, maxOp: 0.74 },
            { size: 6,  x: 0.50, y: 0.72, minOp: 0.24, maxOp: 0.66 },
            { size: 8,  x: 0.38, y: 0.84, minOp: 0.22, maxOp: 0.64 },
            { size: 5,  x: 0.28, y: 0.68, minOp: 0.20, maxOp: 0.58 },
            { size: 7,  x: 0.18, y: 0.80, minOp: 0.22, maxOp: 0.62 },
            { size: 5,  x: 0.10, y: 0.56, minOp: 0.20, maxOp: 0.56 },
            { size: 9,  x: 0.66, y: 0.78, minOp: 0.28, maxOp: 0.76 }
        ];

        function rand(min, max) {
            return min + Math.random() * (max - min);
        }

        function place(spot, xRatio, yRatio, scale, opacity) {
            var width = container.clientWidth || 1200;
            var height = container.clientHeight || 520;
            var half = spot.size / 2;
            var px = Math.max(half, Math.min(width - half, xRatio * width)) - half;
            var py = Math.max(half, Math.min(height - half, yRatio * height)) - half;
            spot.el.style.transform = 'translate3d(' + px.toFixed(1) + 'px, ' + py.toFixed(1) + 'px, 0) scale(' + scale.toFixed(2) + ')';
            spot.el.style.opacity = opacity.toFixed(2);
        }

        var spots = specs.map(function (spec, index) {
            var el = document.createElement('span');
            el.className = 'hero-spotlight';
            el.style.width = spec.size + 'px';
            el.style.height = spec.size + 'px';
            el.style.background = palette[index % palette.length];
            container.appendChild(el);
            var spot = {
                el: el,
                size: spec.size,
                x: spec.x,
                y: spec.y,
                minOp: spec.minOp,
                maxOp: spec.maxOp,
                timer: null
            };
            place(spot, spot.x, spot.y, 1, (spot.minOp + spot.maxOp) / 2);
            return spot;
        });

        if (reducedMotion) {
            return;
        }

        function step(spot) {
            if (document.hidden) {
                return;
            }
            var durationMs = Math.round(rand(7600, 13600));
            var nextX = Math.max(0.06, Math.min(0.94, spot.x + rand(-0.16, 0.16)));
            var nextY = Math.max(0.08, Math.min(0.90, spot.y + rand(-0.18, 0.18)));
            var nextScale = rand(0.74, 1.24);
            var nextOpacity = rand(spot.minOp, spot.maxOp);

            spot.x = nextX;
            spot.y = nextY;
            spot.el.style.transition = 'transform ' + durationMs + 'ms cubic-bezier(0.37, 0, 0.63, 1), opacity ' + Math.round(durationMs * 0.7) + 'ms ease-in-out';
            place(spot, nextX, nextY, nextScale, nextOpacity);

            spot.timer = window.setTimeout(function () {
                step(spot);
            }, durationMs + Math.round(rand(300, 1400)));
        }

        function startAll() {
            spots.forEach(function (spot) {
                if (spot.timer) {
                    window.clearTimeout(spot.timer);
                }
                spot.timer = window.setTimeout(function () {
                    step(spot);
                }, Math.round(rand(200, 1800)));
            });
        }

        function stopAll() {
            spots.forEach(function (spot) {
                if (spot.timer) {
                    window.clearTimeout(spot.timer);
                    spot.timer = null;
                }
            });
        }

        startAll();

        document.addEventListener('visibilitychange', function () {
            if (document.hidden) {
                stopAll();
            } else {
                startAll();
            }
        });
    })();

    (function initPluginsPage() {
        var page = document.querySelector('.plugins-page');
        if (!page) {
            return;
        }
        var tabs = Array.prototype.slice.call(page.querySelectorAll('[data-plugin-tab]'));
        var panels = Array.prototype.slice.call(page.querySelectorAll('[data-plugin-panel]'));
        if (!tabs.length || !panels.length) {
            return;
        }

        var PAGE_SIZE = 8;
        var visibleLimit = PAGE_SIZE;

        var searchForm = page.querySelector('[data-plugins-search-form]');
        var searchInput = page.querySelector('[data-plugins-search]');
        var clearBtn = page.querySelector('[data-plugins-clear]');
        var resetBtns = Array.prototype.slice.call(page.querySelectorAll('[data-plugins-reset]'));
        var countEl = page.querySelector('[data-plugins-count]');
        var emptyEl = page.querySelector('[data-plugins-empty]');
        var emptyQueryEl = page.querySelector('[data-plugins-empty-query]');
        var detailsEmptyEl = page.querySelector('[data-plugins-details-empty]');
        var moreBtn = page.querySelector('[data-plugins-more]');
        var detailsWrap = page.querySelector('[data-plugins-details]');
        var stackEl = page.querySelector('[data-plugins-stack]');
        var backBtn = page.querySelector('[data-plugins-back]');
        var mobileMq = window.matchMedia ? window.matchMedia('(max-width: 959px)') : null;

        var initialParams = null;
        try {
            initialParams = new URL(window.location.href).searchParams;
        } catch (e) {}
        var hasInitialPluginParam = Boolean(initialParams && initialParams.get('plugin'));

        var activeId = null;
        tabs.forEach(function (tab) {
            if (tab.classList.contains('is-active')) {
                activeId = tab.getAttribute('data-plugin-tab');
            }
        });
        if (!activeId) {
            activeId = tabs[0].getAttribute('data-plugin-tab');
        }

        // Ensure initially active plugin (?plugin=...) is within the visible slice on load
        var initialIndex = tabs.findIndex(function (t) {
            return t.getAttribute('data-plugin-tab') === activeId;
        });
        if (initialIndex >= visibleLimit) {
            visibleLimit = Math.ceil((initialIndex + 1) / PAGE_SIZE) * PAGE_SIZE;
        }

        page.querySelectorAll('[data-direct-url]').forEach(function (el) {
            var path = el.getAttribute('data-direct-path') || el.textContent || '';
            try {
                el.textContent = new URL(path, window.location.origin).toString();
            } catch (e) {}
        });

        page.querySelectorAll('[data-copy-url]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var bar = btn.closest('.plugin-direct-bar');
                var codeEl = bar ? bar.querySelector('[data-direct-url]') : null;
                var text = codeEl ? (codeEl.textContent || '').trim() : '';
                if (!text || !navigator.clipboard) {
                    return;
                }
                navigator.clipboard.writeText(text).then(function () {
                    btn.textContent = 'Copied';
                    btn.classList.add('copied');
                    window.setTimeout(function () {
                        btn.textContent = 'Copy link';
                        btn.classList.remove('copied');
                    }, 1600);
                }).catch(function () {});
            });
        });

        page.querySelectorAll('[data-icon-surface-toggle]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var card = btn.closest('.plugin-preview-card');
                var grid = card ? card.querySelector('.plugin-icons-grid') : null;
                if (!card || !grid) {
                    return;
                }
                var current = card.getAttribute('data-preview-surface') || 'dark';
                var next = current === 'dark' ? 'light' : 'dark';
                card.setAttribute('data-preview-surface', next);
                btn.textContent = next === 'dark' ? 'Switch to Light preview' : 'Switch to Dark preview';

                var bg = grid.getAttribute('data-' + next + '-surface');
                var border = grid.getAttribute('data-' + next + '-border');
                var color = grid.getAttribute('data-' + next + '-color');
                var label = grid.getAttribute('data-' + next + '-label');
                grid.querySelectorAll('.plugin-icon-tile').forEach(function (tile) {
                    if (bg) { tile.style.background = bg; }
                    if (border) { tile.style.borderColor = border; }
                    var svg = tile.querySelector('.plugin-icon-svg');
                    var nameEl = tile.querySelector('.plugin-icon-name');
                    if (svg && color) { svg.style.color = color; }
                    if (nameEl && label) { nameEl.style.color = label; }
                });
            });
        });

        function syncUrl(pluginId, query) {
            if (!window.history || !window.history.replaceState) {
                return;
            }
            try {
                var url = new URL(window.location.href);
                if (pluginId) {
                    url.searchParams.set('plugin', pluginId);
                } else {
                    url.searchParams.delete('plugin');
                }
                if (query) {
                    url.searchParams.set('q', query);
                } else {
                    url.searchParams.delete('q');
                }
                window.history.replaceState({}, '', url.pathname + url.search + url.hash);
            } catch (e) {}
        }

        function activate(pluginId, doSyncUrl) {
            activeId = pluginId;
            tabs.forEach(function (tab) {
                var match = tab.getAttribute('data-plugin-tab') === pluginId;
                tab.classList.toggle('is-active', match);
                tab.setAttribute('aria-selected', match ? 'true' : 'false');
            });
            panels.forEach(function (panel) {
                var match = pluginId !== null && panel.getAttribute('data-plugin-panel') === pluginId;
                panel.hidden = !match;
            });
            if (detailsEmptyEl) {
                detailsEmptyEl.hidden = pluginId !== null;
            }
            if (doSyncUrl) {
                var q = searchInput ? (searchInput.value || '').trim() : '';
                syncUrl(pluginId, q);
            }
        }

        function applyFilter(doSyncUrl) {
            var rawQuery = searchInput ? (searchInput.value || '').trim() : '';
            var terms = rawQuery ? rawQuery.toLowerCase().split(/\s+/).filter(Boolean) : [];
            var hasQuery = terms.length > 0;

            var matched = tabs.filter(function (tab) {
                if (!hasQuery) {
                    return true;
                }
                var haystack = (tab.getAttribute('data-plugin-search') || '').toLowerCase();
                return terms.every(function (term) {
                    return haystack.indexOf(term) !== -1;
                });
            });

            var shownCount = 0;
            var activeStillMatches = false;
            var matchedSet = new Set(matched);

            tabs.forEach(function (tab) {
                var isMatch = matchedSet.has(tab);
                var withinLimit = shownCount < visibleLimit;
                var show = isMatch && withinLimit;
                tab.hidden = !show;
                if (show) {
                    shownCount++;
                }
                if (isMatch && tab.getAttribute('data-plugin-tab') === activeId) {
                    activeStillMatches = true;
                }
            });

            if (clearBtn) {
                clearBtn.hidden = !hasQuery;
            }
            resetBtns.forEach(function (btn) {
                if (btn.classList.contains('plugins-reset-link')) {
                    btn.hidden = !hasQuery;
                }
            });

            if (countEl) {
                var total = tabs.length;
                if (matched.length === 0) {
                    countEl.textContent = '0 of ' + total + ' plugins';
                } else if (hasQuery) {
                    countEl.textContent = 'Showing ' + shownCount + ' of ' + matched.length + ' match' + (matched.length === 1 ? '' : 'es');
                } else {
                    countEl.textContent = 'Showing ' + shownCount + ' of ' + total + ' plugin' + (total === 1 ? '' : 's');
                }
            }

            if (emptyEl) {
                emptyEl.hidden = matched.length > 0;
                if (emptyQueryEl) {
                    emptyQueryEl.textContent = rawQuery;
                }
            }

            if (moreBtn) {
                var remaining = matched.length - shownCount;
                if (remaining > 0) {
                    var nextBatch = Math.min(PAGE_SIZE, remaining);
                    moreBtn.textContent = 'Show ' + nextBatch + ' more (' + remaining + ' left)';
                    moreBtn.hidden = false;
                } else if (matched.length > PAGE_SIZE && visibleLimit > PAGE_SIZE) {
                    moreBtn.textContent = 'Show fewer plugins';
                    moreBtn.hidden = false;
                } else {
                    moreBtn.hidden = true;
                }
            }

            if (matched.length === 0) {
                activate(null, false);
            } else if (!activeStillMatches) {
                activate(matched[0].getAttribute('data-plugin-tab'), false);
            } else {
                activate(activeId, false);
            }

            if (doSyncUrl) {
                syncUrl(matched.length ? activeId : null, rawQuery);
            }
        }

        if (searchForm) {
            searchForm.addEventListener('submit', function (event) {
                event.preventDefault();
                visibleLimit = PAGE_SIZE;
                applyFilter(true);
            });
        }

        if (searchInput) {
            searchInput.addEventListener('input', function () {
                visibleLimit = PAGE_SIZE;
                applyFilter(true);
            });
            searchInput.addEventListener('keydown', function (event) {
                if (event.key === 'Escape' && searchInput.value) {
                    searchInput.value = '';
                    visibleLimit = PAGE_SIZE;
                    applyFilter(true);
                }
            });
        }

        function resetSearch() {
            if (searchInput) {
                searchInput.value = '';
                searchInput.focus();
            }
            visibleLimit = PAGE_SIZE;
            applyFilter(true);
        }

        if (clearBtn) {
            clearBtn.addEventListener('click', resetSearch);
        }
        resetBtns.forEach(function (btn) {
            btn.addEventListener('click', resetSearch);
        });

        if (moreBtn) {
            moreBtn.addEventListener('click', function () {
                var rawQuery = searchInput ? (searchInput.value || '').trim() : '';
                var terms = rawQuery ? rawQuery.toLowerCase().split(/\s+/).filter(Boolean) : [];
                var matchedCount = tabs.filter(function (tab) {
                    if (!terms.length) {
                        return true;
                    }
                    var haystack = (tab.getAttribute('data-plugin-search') || '').toLowerCase();
                    return terms.every(function (term) {
                        return haystack.indexOf(term) !== -1;
                    });
                }).length;
                if (visibleLimit < matchedCount) {
                    visibleLimit += PAGE_SIZE;
                } else {
                    visibleLimit = PAGE_SIZE;
                }
                applyFilter(false);
            });
        }

        document.addEventListener('keydown', function (event) {
            if (!searchInput || event.key !== '/' || event.ctrlKey || event.metaKey || event.altKey) {
                return;
            }
            var tag = event.target && event.target.tagName ? event.target.tagName.toLowerCase() : '';
            if (tag === 'input' || tag === 'textarea' || tag === 'select' || (event.target && event.target.isContentEditable)) {
                return;
            }
            event.preventDefault();
            searchInput.focus();
            searchInput.select();
        });

        function isMobileLayout() {
            return Boolean(mobileMq && mobileMq.matches);
        }

        function setMobileView(view, shouldScroll) {
            if (!stackEl) {
                return;
            }
            var nextView = view === 'detail' ? 'detail' : 'list';
            stackEl.setAttribute('data-mobile-view', nextView);
            page.classList.toggle('is-plugin-detail', nextView === 'detail' && isMobileLayout());
            if (shouldScroll && isMobileLayout()) {
                window.scrollTo({ top: 0, behavior: 'smooth' });
            }
        }

        function syncMobileStateFromUrl(fallbackView) {
            var currentPlugin = null;
            try {
                currentPlugin = new URL(window.location.href).searchParams.get('plugin');
            } catch (e) {}
            if (currentPlugin) {
                var exists = tabs.some(function (t) {
                    return t.getAttribute('data-plugin-tab') === currentPlugin;
                });
                if (exists) {
                    activate(currentPlugin, false);
                    setMobileView('detail', false);
                    return;
                }
            }
            setMobileView(fallbackView || 'list', false);
        }

        if (backBtn) {
            backBtn.addEventListener('click', function () {
                var q = searchInput ? (searchInput.value || '').trim() : '';
                if (window.history && window.history.pushState) {
                    try {
                        var url = new URL(window.location.href);
                        url.searchParams.delete('plugin');
                        if (q) {
                            url.searchParams.set('q', q);
                        } else {
                            url.searchParams.delete('q');
                        }
                        window.history.pushState({ pluginsView: 'list' }, '', url.pathname + url.search + url.hash);
                    } catch (e) {}
                }
                setMobileView('list', true);
            });
        }

        tabs.forEach(function (tab) {
            tab.addEventListener('click', function () {
                var id = tab.getAttribute('data-plugin-tab');
                if (!id) {
                    return;
                }
                if (isMobileLayout()) {
                    activate(id, false);
                    var q = searchInput ? (searchInput.value || '').trim() : '';
                    if (window.history && window.history.pushState) {
                        try {
                            var url = new URL(window.location.href);
                            url.searchParams.set('plugin', id);
                            if (q) {
                                url.searchParams.set('q', q);
                            } else {
                                url.searchParams.delete('q');
                            }
                            window.history.pushState({ pluginsView: 'detail', plugin: id }, '', url.pathname + url.search + url.hash);
                        } catch (e) {}
                    }
                    setMobileView('detail', true);
                } else {
                    activate(id, true);
                }
            });
        });

        window.addEventListener('popstate', function () {
            syncMobileStateFromUrl('list');
        });

        if (mobileMq) {
            var onLayoutChange = function () {
                if (!isMobileLayout()) {
                    page.classList.remove('is-plugin-detail');
                } else {
                    var view = stackEl ? stackEl.getAttribute('data-mobile-view') : 'list';
                    page.classList.toggle('is-plugin-detail', view === 'detail');
                }
            };
            if (mobileMq.addEventListener) {
                mobileMq.addEventListener('change', onLayoutChange);
            } else if (mobileMq.addListener) {
                mobileMq.addListener(onLayoutChange);
            }
        }

        applyFilter(false);
        setMobileView(hasInitialPluginParam ? 'detail' : 'list', false);
    })();

    (function initHeroSizing() {
        var header = document.querySelector('.site-header');
        if (!header) {
            return;
        }
        function syncHeaderHeight() {
            var h = Math.ceil(header.getBoundingClientRect().height);
            if (h > 0) {
                document.documentElement.style.setProperty('--header-h', h + 'px');
            }
        }
        syncHeaderHeight();
        window.addEventListener('resize', syncHeaderHeight);
    })();

    (function initHeroBackgroundVideo() {
        var bgVideo = document.querySelector('.hero-bg-video');
        if (!bgVideo) {
            return;
        }
        var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        if (reduceMotion) {
            bgVideo.removeAttribute('autoplay');
            bgVideo.pause();
            return;
        }
        document.addEventListener('visibilitychange', function () {
            if (document.hidden) {
                bgVideo.pause();
            } else {
                bgVideo.play().catch(function () {});
            }
        });
    })();

    (function initMobileNav() {
        var header = document.querySelector('.site-header');
        var button = document.getElementById('nav-toggle');
        var menu = document.getElementById('mobile-nav');
        if (!button || !menu) {
            return;
        }

        function setOpen(open) {
            button.setAttribute('aria-expanded', open ? 'true' : 'false');
            button.setAttribute('aria-label', open ? 'Close navigation menu' : 'Open navigation menu');
            menu.hidden = !open;
        }

        button.addEventListener('click', function () {
            setOpen(menu.hidden);
        });

        menu.querySelectorAll('a').forEach(function (link) {
            link.addEventListener('click', function () {
                setOpen(false);
            });
        });

        document.addEventListener('click', function (event) {
            if (!menu.hidden && header && !header.contains(event.target)) {
                setOpen(false);
            }
        });

        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape' && !menu.hidden) {
                setOpen(false);
                button.focus();
            }
        });

        if (window.matchMedia) {
            var desktopMq = window.matchMedia('(min-width: 761px)');
            var onChange = function (e) {
                if (e.matches) {
                    setOpen(false);
                }
            };
            if (desktopMq.addEventListener) {
                desktopMq.addEventListener('change', onChange);
            } else if (desktopMq.addListener) {
                desktopMq.addListener(onChange);
            }
        }
    })();
})();
