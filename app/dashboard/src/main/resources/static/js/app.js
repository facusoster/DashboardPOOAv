/* ==========================================================================
   Dashboard de Monitoreo — Navegación responsive
   Interacción exclusiva del sidebar: abrir/cerrar, foco, Escape y backdrop.
   No contiene lógica de negocio ni acceso a datos.
   ========================================================================== */

(function () {
    "use strict";

    function initNavigation() {
        var sidebar = document.getElementById("app-sidebar");
        var toggle = document.getElementById("nav-toggle");
        var backdrop = document.querySelector("[data-nav-close]");
        var toggleText = toggle
            ? toggle.querySelector(".app-topbar__toggle-text")
            : null;

        if (!sidebar || !toggle) {
            return;
        }

        var media = window.matchMedia("(max-width: 960px)");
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

        function setOpen(open, focusToggle) {
            isOpen = open;

            sidebar.classList.toggle("is-open", open);
            document.body.classList.toggle("nav-open", open);

            toggle.setAttribute("aria-expanded", String(open));
            toggle.setAttribute(
                "aria-label",
                open ? "Cerrar navegación" : "Abrir navegación"
            );

            if (toggleText) {
                toggleText.textContent = open ? "CERRAR" : "MENÚ";
            }

            if (backdrop) {
                backdrop.hidden = !open;
            }

            if (open) {
                var target = firstFocusable();
                if (target) {
                    target.focus();
                }
            } else if (focusToggle) {
                toggle.focus();
            }
        }

        function openNavigation() {
            setOpen(true, false);
        }

        function closeNavigation(focusToggle) {
            setOpen(false, focusToggle);
        }

        toggle.addEventListener("click", function () {
            if (!media.matches) {
                return;
            }

            if (isOpen) {
                closeNavigation(true);
            } else {
                openNavigation();
            }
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
            if (!media.matches && isOpen) {
                closeNavigation(false);
            }
        }

        if (typeof media.addEventListener === "function") {
            media.addEventListener("change", handleViewportChange);
        } else if (typeof media.addListener === "function") {
            media.addListener(handleViewportChange);
        }

        setOpen(false, false);
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initNavigation);
    } else {
        initNavigation();
    }
})();
