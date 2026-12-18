/* ==========================================================================
   Dashboard de Monitoreo

   Funcionalidades:
   - Navegación responsive.
   - Sidebar y preferencias del usuario.
   - Tarjetas de aplicaciones.
   - Rankings.
   - Modal de detalle.
   - Actualización automática mediante SSE.

   La actualización del dashboard se produce cuando
   finaliza un ciclo completo del scheduler.
   ========================================================================== */

(function () {
    "use strict";

    function initNavigation() {
        var sidebar = document.getElementById("app-sidebar");
        var toggle = document.getElementById("nav-toggle");
        var backdrop = document.querySelector("[data-nav-close]");
        var toggleText = toggle
            ? toggle.querySelector(".app-navbar__toggle-text")
            : null;

        if (!sidebar || !toggle) {
            return;
        }

        var media = window.matchMedia("(max-width: 960px)");
        var storageKey = "dashboard.sidebarCollapsed";
        var isOpen = false;

        var focusableSelector = [
            "a[href]",
            "button:not([disabled])",
            "input:not([disabled])",
            "select:not([disabled])",
            "textarea:not([disabled])",
            "[tabindex]:not([tabindex='-1'])"
        ].join(",");

        function firstFocusable() {
            return sidebar.querySelector(focusableSelector);
        }

        function isCollapsed() {
            return document.documentElement.classList.contains(
                "sidebar-collapsed"
            );
        }

        function readCollapsed() {
            try {
                return window.localStorage.getItem(storageKey) === "true";
            } catch (error) {
                return false;
            }
        }

        function saveCollapsed(collapsed) {
            try {
                window.localStorage.setItem(
                    storageKey,
                    collapsed ? "true" : "false"
                );
            } catch (error) {
                // La preferencia no se persiste si storage no está disponible.
            }
        }

        function updateToggle() {
            if (media.matches) {
                toggle.setAttribute("aria-expanded", String(isOpen));
                toggle.setAttribute(
                    "aria-label",
                    isOpen ? "Cerrar navegación" : "Abrir navegación"
                );

                if (toggleText) {
                    toggleText.textContent = isOpen ? "CERRAR" : "MENÚ";
                }

                return;
            }

            var collapsed = isCollapsed();

            toggle.setAttribute("aria-expanded", String(!collapsed));
            toggle.setAttribute(
                "aria-label",
                collapsed ? "Expandir navegación" : "Contraer navegación"
            );

            if (toggleText) {
                toggleText.textContent = collapsed ? "EXPANDIR" : "CONTRAER";
            }
        }

        function setCollapsed(collapsed, persist) {
            document.documentElement.classList.toggle(
                "sidebar-collapsed",
                collapsed
            );

            if (persist) {
                saveCollapsed(collapsed);
            }

            updateToggle();
        }

        function setOpen(open, focusToggle) {
            isOpen = open;

            sidebar.classList.toggle("is-open", open);
            document.body.classList.toggle("nav-open", open);

            if (backdrop) {
                backdrop.hidden = !open;
            }

            updateToggle();

            if (open) {
                var target = firstFocusable();

                if (target) {
                    target.focus();
                }
            } else if (focusToggle) {
                toggle.focus();
            }
        }

        function closeNavigation(focusToggle) {
            setOpen(false, focusToggle);
        }

        toggle.addEventListener("click", function () {
            if (media.matches) {
                if (isOpen) {
                    closeNavigation(true);
                } else {
                    setOpen(true, false);
                }

                return;
            }

            setCollapsed(!isCollapsed(), true);
        });

        if (backdrop) {
            backdrop.addEventListener("click", function () {
                closeNavigation(true);
            });
        }

        sidebar.addEventListener("click", function (event) {
            var link = event.target.closest("a[href]");

            if (link && media.matches) {
                closeNavigation(false);
            }
        });

        document.addEventListener("keydown", function (event) {
            if (!isOpen) {
                return;
            }

            if (event.key === "Escape") {
                event.preventDefault();
                closeNavigation(true);
            }
        });

        function handleViewportChange() {
            if (isOpen) {
                closeNavigation(false);
            }

            updateToggle();
        }

        if (typeof media.addEventListener === "function") {
            media.addEventListener("change", handleViewportChange);
        } else if (typeof media.addListener === "function") {
            media.addListener(handleViewportChange);
        }

        setCollapsed(readCollapsed(), false);

        if (media.matches) {
            setOpen(false, false);
        }
    }

    function initDashboardCards() {
        var grid = document.getElementById("application-card-grid");
        var hideAllButton = document.getElementById("hide-all-cards");
        var showAllButton = document.getElementById("show-all-cards");
        var hiddenContainer = document.getElementById("hidden-cards");
        var hiddenActions = document.getElementById("hidden-card-actions");

        if (!grid) {
            return;
        }

        var storageKey = "dashboard.hiddenApplicationCards";

        var cards = Array.prototype.slice.call(
            grid.querySelectorAll(".app-card[data-application-id]")
        );

        var hiddenIds = loadHiddenIds();

        function loadHiddenIds() {
            try {
                var stored = JSON.parse(
                    window.localStorage.getItem(storageKey) || "[]"
                );

                if (!Array.isArray(stored)) {
                    return [];
                }

                return stored
                    .map(function (value) {
                        return String(value);
                    })
                    .filter(function (id, index, ids) {
                        return ids.indexOf(id) === index;
                    });
            } catch (error) {
                return [];
            }
        }

        function saveHiddenIds() {
            try {
                window.localStorage.setItem(
                    storageKey,
                    JSON.stringify(hiddenIds)
                );
            } catch (error) {
                // La presentación continúa disponible.
            }
        }

        function cardName(card) {
            var title = card.querySelector(".app-card__title");

            return title
                ? title.textContent.trim()
                : "Aplicación";
        }

        function activeCards() {
            var active = [];

            cards.forEach(function (card) {
                var id = String(
                    card.getAttribute("data-application-id") || ""
                );

                if (id) {
                    active.push(id);
                }
            });

            return active;
        }

        function cleanHiddenIds() {
            var ids = activeCards();

            hiddenIds = hiddenIds.filter(function (id) {
                return ids.indexOf(id) !== -1;
            });

            saveHiddenIds();
        }

        function addRestoreButton(card) {
            var id = String(
                card.getAttribute("data-application-id") || ""
            );

            if (!id || !hiddenActions) {
                return;
            }

            var button = document.createElement("button");

            button.type = "button";
            button.className =
                "button button--secondary button--small";

            button.textContent = "Mostrar " + cardName(card);
            button.setAttribute("data-restore-id", id);

            button.addEventListener("click", function () {
                hiddenIds = hiddenIds.filter(function (hiddenId) {
                    return hiddenId !== id;
                });

                card.classList.remove("is-hidden");
                card.setAttribute("aria-hidden", "false");

                saveHiddenIds();
                renderHiddenCards();

                var detailButton = card.querySelector(".card-detail");

                if (detailButton) {
                    detailButton.focus();
                }
            });

            hiddenActions.appendChild(button);
        }

        function renderHiddenCards() {
            if (!hiddenContainer || !hiddenActions) {
                return;
            }

            hiddenActions.textContent = "";

            var count = 0;

            cards.forEach(function (card) {
                var id = String(
                    card.getAttribute("data-application-id") || ""
                );

                var isHidden = hiddenIds.indexOf(id) !== -1;

                card.classList.toggle("is-hidden", isHidden);
                card.setAttribute(
                    "aria-hidden",
                    isHidden ? "true" : "false"
                );

                if (isHidden) {
                    count += 1;
                    addRestoreButton(card);
                }
            });

            hiddenContainer.hidden = count === 0;

            if (showAllButton) {
                showAllButton.disabled = count === 0;
            }

            if (hideAllButton) {
                hideAllButton.disabled = count === cards.length;
            }
        }

        cleanHiddenIds();

        cards.forEach(function (card) {
            var hide = card.querySelector(".card-hide");
            var detailButton = card.querySelector(".card-detail");

            if (detailButton) {
                detailButton.addEventListener("click", function () {
                    window.openDetailModalBridge(
                        detailButton.getAttribute("data-detail-url"),
                        detailButton
                    );
                });
            }

            if (hide) {
                hide.addEventListener("click", function () {
                    var id = String(
                        card.getAttribute("data-application-id") || ""
                    );

                    if (!id) {
                        return;
                    }

                    if (hiddenIds.indexOf(id) === -1) {
                        hiddenIds.push(id);
                    }

                    saveHiddenIds();
                    renderHiddenCards();

                    if (showAllButton) {
                        showAllButton.focus();
                    }
                });
            }
        });

        if (hideAllButton) {
            hideAllButton.addEventListener("click", function () {
                hiddenIds = activeCards();

                saveHiddenIds();
                renderHiddenCards();

                if (showAllButton) {
                    showAllButton.focus();
                }
            });
        }

        if (showAllButton) {
            showAllButton.addEventListener("click", function () {
                hiddenIds = [];

                saveHiddenIds();
                renderHiddenCards();

                var firstCard = cards.find(function (card) {
                    return !card.classList.contains("is-hidden");
                });

                if (firstCard) {
                    var detailButton =
                        firstCard.querySelector(".card-detail");

                    if (detailButton) {
                        detailButton.focus();
                    }
                }
            });
        }

        renderHiddenCards();
    }

    function initRankingBars() {
        var rankings = document.querySelectorAll(
            "[data-score-ranking], [data-performance-ranking]"
        );

        Array.prototype.forEach.call(rankings, function (ranking) {
            var items = Array.prototype.slice.call(
                ranking.querySelectorAll(
                    ".bar-list__item[data-bar-value]"
                )
            );

            var values = items.map(function (item) {
                var value = parseFloat(
                    item.getAttribute("data-bar-value")
                );

                return isFinite(value)
                    ? Math.max(0, value)
                    : 0;
            });

            var maximum = values.reduce(function (largest, value) {
                return Math.max(largest, value);
            }, 0);

            items.forEach(function (item, index) {
                var bar = item.querySelector("[data-ascii-bar]");

                if (!bar) {
                    return;
                }

                var complete = maximum > 0
                    ? Math.round(values[index] * 20 / maximum)
                    : 0;

                complete = Math.max(0, Math.min(20, complete));

                bar.textContent =
                    new Array(complete + 1).join("█")
                    + new Array(20 - complete + 1).join("░");
            });
        });
    }

    function initDetailModal() {
        var modal = document.getElementById("detail-modal");
        var closeButton = document.getElementById("detail-modal-close");
        var title = document.getElementById("detail-modal-title");
        var body = document.getElementById("detail-modal-body");

        if (!modal || !closeButton || !title || !body) {
            return;
        }

        var previousFocus = null;

        function closeModal() {
            modal.hidden = true;
            document.body.classList.remove("detail-modal-open");

            if (
                previousFocus
                && typeof previousFocus.focus === "function"
            ) {
                previousFocus.focus();
            }
        }

        closeButton.addEventListener("click", closeModal);

        var backdrop = modal.querySelector("[data-detail-close]");

        if (backdrop) {
            backdrop.addEventListener("click", closeModal);
        }

        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && !modal.hidden) {
                event.preventDefault();
                closeModal();
            }
        });

        modal.openDetail = function (url, trigger) {
            previousFocus = trigger || document.activeElement;

            title.textContent = "Cargando…";
            body.textContent = "Cargando detalle…";

            modal.hidden = false;
            document.body.classList.add("detail-modal-open");

            closeButton.focus();

            fetch(url, {
                headers: {
                    "Accept": "text/html"
                },
                credentials: "same-origin"
            })
            .then(function (response) {
                if (!response.ok) {
                    throw new Error("Detalle no disponible");
                }

                return response.text();
            })
            .then(function (html) {
                var parser = new DOMParser();
                var page = parser.parseFromString(
                    html,
                    "text/html"
                );

                var name =
                    page.querySelector(".detail-name")
                    || page.querySelector(".page-header__title");

                title.textContent = name
                    ? name.textContent.trim()
                    : "Aplicación";

                var statusElement =
                    page.querySelector(
                        ".detail-heading-status .status-badge"
                    )
                    || page.querySelector(
                        ".detail-metric--status .status-badge"
                    )
                    || page.querySelector(".status-badge");

                var statusText = statusElement
                    ? statusElement.textContent.trim()
                    : "Sin estado";

                var healthElement = page.querySelector(
                    ".detail-metric--health .detail-metric__value"
                );

                var data = {
                    healthScore: healthElement
                        ? healthElement.textContent.trim()
                        : null
                };

                var metricCards = Array.prototype.slice.call(
                    page.querySelectorAll(".detail-metric-card")
                );

                metricCards.forEach(function (card) {
                    var labelElement = card.querySelector("dt");
                    var valueElement = card.querySelector("dd");

                    if (!labelElement || !valueElement) {
                        return;
                    }

                    var label = labelElement.textContent
                        .replace(/\s+/g, " ")
                        .trim();

                    var value = valueElement.textContent
                        .replace(/\s+/g, " ")
                        .trim();

                    if (/Última respuesta/i.test(label)) {
                        data.lastResponse = value;
                    } else if (/Criticidad/i.test(label)) {
                        data.criticality = value;
                    } else if (/Ejecuciones analizadas/i.test(label)) {
                        data.executions = value;
                    } else if (/Umbral dinámico/i.test(label)) {
                        data.threshold = value;
                    }
                });

                var records = Array.prototype.slice.call(
                    page.querySelectorAll(".detail-record")
                );

                records.forEach(function (record) {
                    var labelElement = record.querySelector("dt");
                    var valueElement = record.querySelector("dd");

                    if (!labelElement || !valueElement) {
                        return;
                    }

                    var label = labelElement.textContent
                        .replace(/\s+/g, " ")
                        .trim();

                    var value = valueElement.textContent
                        .replace(/\s+/g, " ")
                        .trim();

                    if (
                        /Criticidad/i.test(label)
                        && !data.criticality
                    ) {
                        data.criticality = value;
                    }
                });

                body.innerHTML = "";

                var statusBlock = document.createElement("div");
                statusBlock.className = "detail-modal__metric";

                var statusLabelElement =
                    document.createElement("span");

                statusLabelElement.className =
                    "detail-modal__metric-label";

                statusLabelElement.textContent = "Estado";

                var statusBadge =
                    document.createElement("span");

                statusBadge.className = statusElement
                    ? statusElement.className
                    : "status-badge status-badge--unknown";

                statusBadge.textContent = statusText;

                statusBlock.appendChild(statusLabelElement);
                statusBlock.appendChild(statusBadge);

                var metrics = document.createElement("div");
                metrics.className = "detail-modal__metrics";

                [
                    ["Puntaje de salud", data.healthScore],
                    ["Última respuesta", data.lastResponse],
                    ["Criticidad", data.criticality],
                    ["Ejecuciones analizadas", data.executions],
                    ["Umbral dinámico", data.threshold]
                ].forEach(function (entry) {
                    if (!entry[1]) {
                        return;
                    }

                    var metric = document.createElement("div");
                    metric.className = "detail-modal__metric";

                    var label = document.createElement("span");
                    label.className = "detail-modal__metric-label";
                    label.textContent = entry[0];

                    var value = document.createElement("strong");
                    value.className = "detail-modal__metric-value";
                    value.textContent = entry[1];

                    metric.appendChild(label);
                    metric.appendChild(value);
                    metrics.appendChild(metric);
                });

                body.appendChild(statusBlock);
                body.appendChild(metrics);
            })
            .catch(function () {
                title.textContent = "Detalle no disponible";
                body.innerHTML = "";

                var error = document.createElement("p");
                error.className = "detail-modal__error";
                error.textContent =
                    "No se pudo cargar el detalle de esta aplicación.";

                body.appendChild(error);
            });
        };

        window.openDetailModal = modal.openDetail;
    }

    window.openDetailModalBridge = function (url, trigger) {
        if (typeof window.openDetailModal === "function") {
            window.openDetailModal(url, trigger);
        }
    };

    /*
     * ==============================================================
     * ACTUALIZACION AUTOMATICA DEL DASHBOARD MEDIANTE SSE
     * ==============================================================
     *
     * El navegador escucha el evento enviado por Spring Boot
     * cuando finaliza el ciclo completo de monitoreo.
     *
     * No se utiliza un temporizador de actualización.
     */

    function initDashboardSSE() {

        /*
         * Activar SSE solamente en el dashboard principal.
         *
         * Evita recargar formularios, historiales u otras pantallas
         * mientras el usuario está trabajando.
         */

        var dashboard = document.querySelector(
            ".dashboard-summary"
        );

        if (!dashboard) {
            return;
        }

        /*
         * Comprobar compatibilidad del navegador.
         */

        if (typeof window.EventSource === "undefined") {
            console.warn(
                "El navegador no soporta Server-Sent Events"
            );

            return;
        }

        /*
         * Establecer conexión con Spring Boot.
         */

        var eventSource = new EventSource(
            "/dashboard/events"
        );

        var refreshing = false;

        /*
         * Confirmación de conexión.
         */

        eventSource.addEventListener(
            "connected",
            function () {

                console.info(
                    "Dashboard conectado al sistema SSE"
                );
            }
        );

        /*
         * Evento publicado al finalizar el scheduler.
         */

        eventSource.addEventListener(
            "monitoring-cycle-completed",
            function (event) {

                if (refreshing) {
                    return;
                }

                refreshing = true;

                console.info(
                    "Ciclo de monitoreo finalizado:",
                    event.data
                );

                /*
                 * Cerrar la conexión antes de recargar.
                 * Evita mantener conexiones innecesarias.
                 */

                eventSource.close();

                /*
                 * Recargar el dashboard.
                 *
                 * Thymeleaf vuelve a consultar:
                 * - Estados.
                 * - Métricas.
                 * - Rankings.
                 * - Tarjetas.
                 * - Health Score.
                 */

                window.location.reload();
            }
        );

        /*
         * Si la conexión se interrumpe,
         * EventSource intenta reconectarse automáticamente.
         */

        eventSource.addEventListener(
            "error",
            function () {

                console.warn(
                    "Conexión SSE interrumpida. Esperando reconexión."
                );
            }
        );

        /*
         * Liberar la conexión cuando el usuario
         * abandona el dashboard.
         */

        window.addEventListener(
            "pagehide",
            function () {
                eventSource.close();
            }
        );
    }

    /*
     * ==============================================================
     * INICIALIZACION GENERAL
     * ==============================================================
     */

    function initializeApplication() {
        initNavigation();
        initRankingBars();
        initDetailModal();
        initDashboardCards();

        // Actualización automática del dashboard principal.
        initDashboardSSE();
    }

    if (document.readyState === "loading") {

        document.addEventListener(
            "DOMContentLoaded",
            initializeApplication
        );

    } else {

        initializeApplication();
    }

})();