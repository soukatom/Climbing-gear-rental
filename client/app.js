import {
    api,
    setCredentials,
    getStoredCredentials,
    clearCredentials,
    getSavedUser,
    saveUser,
} from "./api.js";

const EQUIPMENT_TYPES = {
    SHOES: "Lezečky",
    ROPE: "Lano",
    BELAY_DEVICE: "Jistítko",
    CARABINER: "Karabina",
    HARNESS: "Sedák",
    HELMET: "Helma",
    QUICKDRAW: "Expreska",
    FERRATA_SET: "Ferratový set",
    CRASH_PAD: "Bouldermatka",
    CHALK_BAG: "Pytlík na maglajz",
};

const BRANDS = {
    PETZL: "Petzl",
    BLACK_DIAMOND: "Black Diamond",
    LA_SPORTIVA: "La Sportiva",
    OCUN: "Ocún",
    SINGING_ROCK: "Singing Rock",
    TENDON: "Tendon",
    EDELRID: "Edelrid",
    MAMMUT: "Mammut",
    SCARPA: "Scarpa",
    BEAL: "Beal",
};

const PARAM_PRESETS = [
    "velikost",
    "délka (m)",
    "průměr (mm)",
    "hmotnost (g)",
    "barva",
    "nosnost (kN)",
    "typ uzávěru",
    "certifikace",
];

const DEFAULT_PARAMS_BY_TYPE = {
    SHOES: ["velikost"],
    ROPE: ["délka (m)", "průměr (mm)"],
    HARNESS: ["velikost"],
    HELMET: ["velikost", "barva"],
    CARABINER: ["typ uzávěru", "nosnost (kN)"],
    QUICKDRAW: ["délka (m)", "nosnost (kN)"],
    CRASH_PAD: ["velikost", "hmotnost (g)"],
};

const VALID_VIEWS = ["equipment", "reserve", "rentals", "users", "account"];

const state = {
    currentUser: getSavedUser(),
    currentView: "equipment",
    equipment: [],
    rentals: [],
    users: [],
    rentalScope: sessionStorage.getItem("craggear_rental_scope") === "all" ? "all" : "mine",
    cart: [],
};

// --- Role & UI Helpers ---

function isLoggedIn() {
    return Boolean(state.currentUser);
}

function isAdmin() {
    return Boolean(state.currentUser && state.currentUser.role === "ROLE_ADMIN");
}

function isStaff() {
    return Boolean(
        state.currentUser &&
            (state.currentUser.role === "ROLE_ADMIN" ||
                state.currentUser.role === "ROLE_EMPLOYEE")
    );
}

function formatRoleLabel(role) {
    return role ? role.replace("ROLE_", "") : "";
}

function showToast(message, isError = false) {
    const container = document.getElementById("toastContainer");
    const toast = document.createElement("div");
    toast.className = `toast${isError ? " error" : ""}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 4200);
}

function formatDateTime(iso) {
    if (!iso) return "—";
    return new Date(iso).toLocaleString("cs-CZ", {
        dateStyle: "medium",
        timeStyle: "short",
    });
}

function toInputDateTime(date) {
    const pad = (n) => String(n).padStart(2, "0");
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

function populateSelect(selectEl, map, includeAllLabel = null) {
    selectEl.innerHTML = "";
    if (includeAllLabel) {
        const opt = document.createElement("option");
        opt.value = "";
        opt.textContent = includeAllLabel;
        selectEl.appendChild(opt);
    }
    for (const [key, label] of Object.entries(map)) {
        const opt = document.createElement("option");
        opt.value = key;
        opt.textContent = label;
        selectEl.appendChild(opt);
    }
}

function openModal(id) {
    document.getElementById(id).classList.remove("hidden");
}

function closeModal(id) {
    document.getElementById(id).classList.add("hidden");
}

// --- Structured Equipment Parameter Rows ---

function addParamRow(key = "", value = "") {
    const container = document.getElementById("paramRows");
    const row = document.createElement("div");
    row.className = "param-row";

    const isPreset = !key || PARAM_PRESETS.includes(key);
    const select = document.createElement("select");
    select.className = "param-key-select";
    for (const preset of PARAM_PRESETS) {
        const opt = document.createElement("option");
        opt.value = preset;
        opt.textContent = preset.charAt(0).toUpperCase() + preset.slice(1);
        select.appendChild(opt);
    }
    const customOpt = document.createElement("option");
    customOpt.value = "__custom__";
    customOpt.textContent = "Vlastní atribut...";
    select.appendChild(customOpt);

    const customKeyInput = document.createElement("input");
    customKeyInput.type = "text";
    customKeyInput.className = "param-custom-key hidden";
    customKeyInput.placeholder = "Název atributu";

    if (isPreset) {
        select.value = key || PARAM_PRESETS[0];
    } else {
        select.value = "__custom__";
        customKeyInput.value = key;
        customKeyInput.classList.remove("hidden");
        row.classList.add("custom-key");
    }

    select.addEventListener("change", () => {
        const isCustom = select.value === "__custom__";
        customKeyInput.classList.toggle("hidden", !isCustom);
        row.classList.toggle("custom-key", isCustom);
        if (isCustom) customKeyInput.focus();
    });

    const valInput = document.createElement("input");
    valInput.type = "text";
    valInput.className = "param-val-input";
    valInput.placeholder = "Hodnota (např. 42, 60, černá)";
    valInput.value = value !== null && value !== undefined ? String(value) : "";

    const removeBtn = document.createElement("button");
    removeBtn.type = "button";
    removeBtn.className = "btn btn-danger btn-sm";
    removeBtn.textContent = "−";
    removeBtn.title = "Odebrat atribut";
    removeBtn.addEventListener("click", () => row.remove());

    row.append(select, customKeyInput, valInput, removeBtn);
    container.appendChild(row);
}

function collectParamsFromRows() {
    const result = {};
    document.querySelectorAll("#paramRows .param-row").forEach((row) => {
        const select = row.querySelector(".param-key-select");
        const customInput = row.querySelector(".param-custom-key");
        const valInput = row.querySelector(".param-val-input");
        const key = (select.value === "__custom__" ? customInput.value : select.value).trim();
        const val = valInput.value.trim();
        if (key && val) {
            result[key] = val;
        }
    });
    return Object.keys(result).length > 0 ? result : null;
}

function fillDefaultParamRowsForType(type) {
    const container = document.getElementById("paramRows");
    container.innerHTML = "";
    const defaults = DEFAULT_PARAMS_BY_TYPE[type] || ["velikost"];
    defaults.forEach((key) => addParamRow(key, ""));
}

// --- Navigation & Auth UI ---

function resolveAllowedView(viewName) {
    if (!VALID_VIEWS.includes(viewName)) return "equipment";
    if (viewName === "users" && !isStaff()) return "equipment";
    if ((viewName === "reserve" || viewName === "rentals" || viewName === "account") && !isLoggedIn()) {
        return "equipment";
    }
    return viewName;
}

function switchView(viewName, { pushHash = true } = {}) {
    const targetView = resolveAllowedView(viewName);
    state.currentView = targetView;
    sessionStorage.setItem("craggear_view", targetView);

    const targetHash = `#${targetView}`;
    if (window.location.hash !== targetHash) {
        if (pushHash) {
            window.location.hash = targetHash;
        } else {
            history.replaceState(null, "", targetHash);
        }
    }

    document.querySelectorAll(".nav-tab").forEach((btn) => {
        btn.classList.toggle("active", btn.dataset.view === targetView);
    });
    const accountBtn = document.getElementById("openAccountBtn");
    if (accountBtn) {
        accountBtn.classList.toggle("active", targetView === "account");
    }
    document.querySelectorAll(".view").forEach((sec) => {
        sec.classList.toggle("active", sec.id === `view-${targetView}`);
    });

    if (targetView === "equipment") loadEquipment();
    if (targetView === "reserve") renderReserveView();
    if (targetView === "rentals") loadRentals();
    if (targetView === "users") loadUsers();
    if (targetView === "account") renderAccountView();
}

function syncRentalScopeButtons() {
    document.querySelectorAll("#rentalScopeToggle .seg-btn").forEach((btn) => {
        btn.classList.toggle("active", btn.dataset.scope === state.rentalScope);
    });
}

function renderAuthArea() {
    const authArea = document.getElementById("authArea");
    const addEqBtn = document.getElementById("openAddEquipmentBtn");
    const reserveTab = document.getElementById("navReserveTab");
    const rentalsTab = document.getElementById("navRentalsTab");
    const usersTab = document.getElementById("navUsersTab");
    const scopeToggle = document.getElementById("rentalScopeToggle");
    const rentalsSubtitle = document.getElementById("rentalsSubtitle");
    const loggedIn = isLoggedIn();
    const staff = isStaff();

    reserveTab.classList.toggle("hidden", !loggedIn);
    rentalsTab.classList.toggle("hidden", !loggedIn);
    usersTab.classList.toggle("hidden", !staff);
    addEqBtn.classList.toggle("hidden", !staff);
    scopeToggle.classList.toggle("hidden", !staff);

    if (rentalsSubtitle) {
        rentalsSubtitle.textContent = staff
            ? "Přehled aktivních a vrácených výpůjček, úprava přiřazeného vybavení a vracení."
            : "Přehled vašich aktivních a vrácených výpůjček.";
    }

    if (!staff) {
        state.rentalScope = "mine";
    }
    syncRentalScopeButtons();

    if (state.currentUser) {
        const roleLabel = formatRoleLabel(state.currentUser.role);
        const isAccountActive = state.currentView === "account" ? " active" : "";
        authArea.innerHTML = `
            <button type="button" class="user-pill user-pill-btn${isAccountActive}" id="openAccountBtn" title="Můj účet">
                <span>${state.currentUser.firstName} ${state.currentUser.lastName}</span>
                <span class="badge badge-accent">${roleLabel}</span>
            </button>
            <button class="btn btn-outline btn-sm" id="logoutBtn">Odhlásit</button>
        `;
        document.getElementById("openAccountBtn").addEventListener("click", () => switchView("account"));
        document.getElementById("logoutBtn").addEventListener("click", () => logout());
    } else {
        authArea.innerHTML = `
            <button class="btn btn-outline" id="openLoginBtn">Přihlásit se</button>
            <button class="btn btn-primary" id="openRegisterBtn">Registrace</button>
        `;
        document.getElementById("openLoginBtn").addEventListener("click", () => {
            document.getElementById("loginPassword").value = "";
            openModal("loginModal");
        });
        document.getElementById("openRegisterBtn").addEventListener("click", () => openModal("registerModal"));
    }
}

function logout(message = "Byli jste odhlášeni.") {
    clearCredentials();
    state.currentUser = null;
    state.rentalScope = "mine";
    state.cart = [];
    renderAuthArea();
    showToast(message);
    switchView("equipment");
}

// --- Equipment View ---

async function loadEquipment() {
    try {
        state.equipment = await api.getEquipment();
        renderEquipment();
    } catch (err) {
        showToast(err.message, true);
    }
}

function renderEquipment() {
    const grid = document.getElementById("equipmentGrid");
    const typeFilter = document.getElementById("filterType").value;
    const brandFilter = document.getElementById("filterBrand").value;
    const search = document.getElementById("filterSearch").value.trim().toLowerCase();
    const staff = isStaff();

    const filtered = state.equipment.filter((eq) => {
        if (typeFilter && eq.type !== typeFilter) return false;
        if (brandFilter && eq.brand !== brandFilter) return false;
        if (search) {
            const hay = `${eq.inventoryNumber} ${eq.condition || ""} ${eq.brand} ${eq.type}`.toLowerCase();
            if (!hay.includes(search)) return false;
        }
        return true;
    });

    if (filtered.length === 0) {
        grid.innerHTML = `<div class="empty-state">Žádné vybavení neodpovídá filtru.</div>`;
        return;
    }

    grid.innerHTML = filtered
        .map((eq) => {
            const params = eq.parameters
                ? Object.entries(eq.parameters)
                      .map(([k, v]) => `<span class="param-pill">${k}: ${v}</span>`)
                      .join("")
                : "";
            const actions = staff
                ? `<div class="eq-actions">
                       <button class="btn btn-outline btn-sm" data-edit-eq="${eq.equipmentId}">Upravit</button>
                       <button class="btn btn-danger btn-sm" data-delete-eq="${eq.equipmentId}">Smazat</button>
                   </div>`
                : "";

            return `
                <article class="card eq-card">
                    <div class="eq-card-top">
                        <div>
                            <div class="eq-title">${BRANDS[eq.brand] || eq.brand}</div>
                            <span class="badge badge-accent">${EQUIPMENT_TYPES[eq.type] || eq.type}</span>
                        </div>
                        <span class="eq-inv">#${eq.inventoryNumber}</span>
                    </div>
                    <div class="eq-meta">
                        <span>Stav: <strong>${eq.condition || "Neuvedeno"}</strong></span>
                        <span>Výroba: ${eq.manufactureDate || "—"} &middot; Nákup: ${eq.purchaseDate || "—"}</span>
                    </div>
                    ${params ? `<div class="param-pills">${params}</div>` : ""}
                    ${actions}
                </article>
            `;
        })
        .join("");

    grid.querySelectorAll("[data-edit-eq]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const eq = state.equipment.find((e) => e.equipmentId === Number(btn.dataset.editEq));
            if (eq) openEquipmentModal(eq);
        });
    });

    grid.querySelectorAll("[data-delete-eq]").forEach((btn) => {
        btn.addEventListener("click", async () => {
            if (!confirm("Opravdu chcete smazat tento kus vybavení?")) return;
            try {
                await api.deleteEquipment(Number(btn.dataset.deleteEq));
                showToast("Vybavení bylo smazáno.");
                loadEquipment();
            } catch (err) {
                showToast(err.message, true);
            }
        });
    });
}

function openEquipmentModal(eq = null) {
    document.getElementById("equipmentModalTitle").textContent = eq ? "Upravit vybavení" : "Přidat vybavení";
    document.getElementById("eqId").value = eq ? eq.equipmentId : "";
    const typeSelect = document.getElementById("eqType");
    typeSelect.value = eq ? eq.type : "SHOES";
    document.getElementById("eqBrand").value = eq ? eq.brand : "LA_SPORTIVA";
    document.getElementById("eqInventoryNumber").value = eq ? eq.inventoryNumber : "";
    document.getElementById("eqCondition").value = eq ? eq.condition || "" : "Výborný";
    document.getElementById("eqManufactureDate").value = eq ? eq.manufactureDate : "";
    document.getElementById("eqPurchaseDate").value = eq ? eq.purchaseDate : "";

    const container = document.getElementById("paramRows");
    container.innerHTML = "";
    if (eq && eq.parameters && Object.keys(eq.parameters).length > 0) {
        Object.entries(eq.parameters).forEach(([k, v]) => addParamRow(k, v));
    } else if (!eq) {
        fillDefaultParamRowsForType(typeSelect.value);
    }

    openModal("equipmentModal");
}

// --- Reserve (New Rental) View ---

function renderReserveView() {
    const notice = document.getElementById("reserveAuthNotice");
    const content = document.getElementById("reserveContent");

    if (!state.currentUser) {
        notice.classList.remove("hidden");
        content.classList.add("hidden");
        return;
    }

    notice.classList.add("hidden");
    content.classList.remove("hidden");
    renderCart();
}

function renderCart() {
    const container = document.getElementById("cartItems");
    if (state.cart.length === 0) {
        container.innerHTML = `<div class="empty-state">Zatím jste nepřidali žádné položky.</div>`;
        return;
    }

    container.innerHTML = state.cart
        .map(
            (item, idx) => `
            <div class="cart-item">
                <span><strong>${item.quantity}&times;</strong> ${EQUIPMENT_TYPES[item.type] || item.type} — ${BRANDS[item.brand] || item.brand}</span>
                <button type="button" class="btn btn-danger btn-sm" data-remove-cart="${idx}">Odebrat</button>
            </div>
        `
        )
        .join("");

    container.querySelectorAll("[data-remove-cart]").forEach((btn) => {
        btn.addEventListener("click", () => {
            state.cart.splice(Number(btn.dataset.removeCart), 1);
            renderCart();
        });
    });
}

// --- Rentals View ---

async function loadRentals() {
    const notice = document.getElementById("rentalsAuthNotice");
    const listEl = document.getElementById("rentalsList");

    if (!state.currentUser) {
        notice.classList.remove("hidden");
        listEl.innerHTML = "";
        return;
    }
    notice.classList.add("hidden");

    try {
        if (isStaff() && state.equipment.length === 0) {
            state.equipment = await api.getEquipment();
        }
        const scope = isStaff() ? state.rentalScope : "mine";
        state.rentals =
            scope === "mine"
                ? await api.getRentalsByUser(state.currentUser.userId)
                : await api.getRentals();
        renderRentals();
    } catch (err) {
        showToast(err.message, true);
    }
}

function renderRentals() {
    const listEl = document.getElementById("rentalsList");
    const staff = isStaff();

    if (state.rentals.length === 0) {
        listEl.innerHTML = `<div class="empty-state">Žádné výpůjčky k zobrazení.</div>`;
        return;
    }

    listEl.innerHTML = state.rentals
        .map((r) => {
            const isClosed = Boolean(r.returnDateTime);
            const assignedIds = new Set((r.equipmentList || []).map((e) => e.equipmentId));
            const addOptions = staff
                ? state.equipment
                      .filter((e) => !assignedIds.has(e.equipmentId))
                      .map(
                          (e) =>
                              `<option value="${e.equipmentId}">#${e.inventoryNumber} ${BRANDS[e.brand] || e.brand} (${EQUIPMENT_TYPES[e.type] || e.type})</option>`
                      )
                      .join("")
                : "";

            const chips = (r.equipmentList || [])
                .map(
                    (e) => `
                    <span class="eq-chip">
                        #${e.inventoryNumber} ${BRANDS[e.brand] || e.brand} (${EQUIPMENT_TYPES[e.type] || e.type})
                        ${
                            !isClosed && staff
                                ? `<button class="chip-remove" title="Odebrat z výpůjčky" data-remove-eq-rental="${r.rentalId}" data-eq-id="${e.equipmentId}">&times;</button>`
                                : ""
                        }
                    </span>
                `
                )
                .join("");

            const staffActions = staff
                ? `<div class="header-actions">
                       ${
                           !isClosed
                               ? `<button class="btn btn-primary btn-sm" data-return-rental="${r.rentalId}">Označit jako vrácené</button>`
                               : ""
                       }
                       <button class="btn btn-danger btn-sm" data-delete-rental="${r.rentalId}">Smazat</button>
                   </div>`
                : "";

            return `
                <article class="card rental-card">
                    <div class="rental-header">
                        <div>
                            <div class="rental-title">
                                Výpůjčka #${r.rentalId}
                                <span class="badge ${isClosed ? "badge-gray" : "badge-accent"}">
                                    ${isClosed ? "Vráceno" : "Aktivní"}
                                </span>
                            </div>
                            <div class="rental-dates">
                                ${formatDateTime(r.fromDateTime)} &rarr; ${formatDateTime(r.toDateTime)}
                                ${isClosed ? ` &middot; Vráceno: ${formatDateTime(r.returnDateTime)}` : ""}
                                ${staff ? ` &middot; Uživatel ID: ${r.userId}` : ""}
                            </div>
                            ${r.info ? `<p class="hint">Poznámka: ${r.info}</p>` : ""}
                        </div>
                        ${staffActions}
                    </div>

                    <div class="rental-equipment-list">
                        ${chips || `<span class="hint">Žádné přiřazené vybavení.</span>`}
                    </div>

                    ${
                        !isClosed && staff && addOptions
                            ? `<div class="rental-footer">
                                   <div class="add-eq-inline">
                                       <select id="addEqSelect-${r.rentalId}">${addOptions}</select>
                                       <button class="btn btn-outline btn-sm" data-add-eq-rental="${r.rentalId}">+ Přidat kus</button>
                                   </div>
                               </div>`
                            : ""
                    }
                </article>
            `;
        })
        .join("");

    listEl.querySelectorAll("[data-return-rental]").forEach((btn) => {
        btn.addEventListener("click", async () => {
            try {
                await api.returnRental(Number(btn.dataset.returnRental));
                showToast("Výpůjčka byla označena jako vrácená.");
                loadRentals();
            } catch (err) {
                showToast(err.message, true);
            }
        });
    });

    listEl.querySelectorAll("[data-delete-rental]").forEach((btn) => {
        btn.addEventListener("click", async () => {
            if (!confirm("Opravdu chcete smazat tuto výpůjčku?")) return;
            try {
                await api.deleteRental(Number(btn.dataset.deleteRental));
                showToast("Výpůjčka byla smazána.");
                loadRentals();
            } catch (err) {
                showToast(err.message, true);
            }
        });
    });

    listEl.querySelectorAll("[data-add-eq-rental]").forEach((btn) => {
        btn.addEventListener("click", async () => {
            const rentalId = Number(btn.dataset.addEqRental);
            const eqId = Number(document.getElementById(`addEqSelect-${rentalId}`).value);
            try {
                await api.addEquipmentToRental(rentalId, eqId);
                showToast("Vybavení přidáno do výpůjčky.");
                loadRentals();
            } catch (err) {
                showToast(err.message, true);
            }
        });
    });

    listEl.querySelectorAll("[data-remove-eq-rental]").forEach((btn) => {
        btn.addEventListener("click", async () => {
            const rentalId = Number(btn.dataset.removeEqRental);
            const eqId = Number(btn.dataset.eqId);
            try {
                await api.removeEquipmentFromRental(rentalId, eqId);
                showToast("Vybavení odebráno z výpůjčky.");
                loadRentals();
            } catch (err) {
                showToast(err.message, true);
            }
        });
    });
}

// --- Users View (Admin & Employee only) ---

async function loadUsers() {
    const notice = document.getElementById("usersAuthNotice");
    const tableWrap = document.getElementById("usersTableWrap");
    const tbody = document.getElementById("usersTableBody");

    if (!isStaff()) {
        notice.classList.remove("hidden");
        tableWrap.classList.add("hidden");
        return;
    }

    notice.classList.add("hidden");
    tableWrap.classList.remove("hidden");

    try {
        const users = await api.getUsers();
        state.users = users;
        tbody.innerHTML = users
            .map((u) => {
                const canManage = isAdmin() || state.currentUser.userId === u.userId;
                return `
                    <tr>
                        <td>${u.userId}</td>
                        <td><strong>${u.firstName} ${u.lastName}</strong></td>
                        <td>${u.email}</td>
                        <td>${u.phone}</td>
                        <td><span class="badge ${u.role === "ROLE_ADMIN" ? "badge-accent" : "badge-gray"}">${formatRoleLabel(u.role)}</span></td>
                        <td>
                            ${
                                canManage
                                    ? `<div class="table-actions">
                                           <button class="btn btn-outline btn-sm" data-edit-user="${u.userId}">Upravit</button>
                                           <button class="btn btn-danger btn-sm" data-delete-user="${u.userId}">Smazat</button>
                                       </div>`
                                    : "—"
                            }
                        </td>
                    </tr>
                `;
            })
            .join("");

        tbody.querySelectorAll("[data-edit-user]").forEach((btn) => {
            btn.addEventListener("click", () => {
                const target = state.users.find((u) => u.userId === Number(btn.dataset.editUser));
                if (target) openEditUserModal(target);
            });
        });

        tbody.querySelectorAll("[data-delete-user]").forEach((btn) => {
            btn.addEventListener("click", async () => {
                const id = Number(btn.dataset.deleteUser);
                if (!confirm("Opravdu chcete smazat tento uživatelský účet?")) return;
                try {
                    await api.deleteUser(id);
                    if (id === state.currentUser.userId) {
                        logout("Váš účet byl smazán.");
                    } else {
                        showToast("Uživatel byl smazán.");
                        loadUsers();
                    }
                } catch (err) {
                    showToast(err.message, true);
                }
            });
        });
    } catch (err) {
        showToast(err.message, true);
    }
}

// --- Account View & User Edit Modal ---

function renderAccountView() {
    const notice = document.getElementById("accountAuthNotice");
    const content = document.getElementById("accountContent");
    const roleBadge = document.getElementById("accountRoleBadge");

    if (!state.currentUser) {
        notice.classList.remove("hidden");
        content.classList.add("hidden");
        roleBadge.textContent = "";
        return;
    }

    notice.classList.add("hidden");
    content.classList.remove("hidden");
    roleBadge.textContent = formatRoleLabel(state.currentUser.role);

    document.getElementById("accFirstName").value = state.currentUser.firstName || "";
    document.getElementById("accLastName").value = state.currentUser.lastName || "";
    document.getElementById("accBirthDate").value = state.currentUser.birthDate || "";
    document.getElementById("accPhone").value = state.currentUser.phone || "";
    document.getElementById("accEmail").value = state.currentUser.email || "";
    document.getElementById("accountPasswordForm").reset();
}

function openEditUserModal(user) {
    document.getElementById("editUserModalTitle").textContent = `Upravit uživatele: ${user.firstName} ${user.lastName}`;
    document.getElementById("editUserId").value = user.userId;
    document.getElementById("editUserFirstName").value = user.firstName || "";
    document.getElementById("editUserLastName").value = user.lastName || "";
    document.getElementById("editUserBirthDate").value = user.birthDate || "";
    document.getElementById("editUserPhone").value = user.phone || "";
    document.getElementById("editUserEmail").value = user.email || "";
    document.getElementById("editUserPasswordForm").reset();
    openModal("editUserModal");
}

function syncOwnCredentialsEmail(newEmail) {
    const creds = getStoredCredentials();
    if (creds && creds.email !== newEmail) {
        setCredentials(newEmail, creds.password);
    }
}

function syncOwnCredentialsPassword(newPassword) {
    const creds = getStoredCredentials();
    if (creds) {
        setCredentials(creds.email, newPassword);
    }
}

// --- Event Listeners & Init ---

function init() {
    // Populate dropdowns
    populateSelect(document.getElementById("filterType"), EQUIPMENT_TYPES, "Všechny typy");
    populateSelect(document.getElementById("filterBrand"), BRANDS, "Všechny značky");
    populateSelect(document.getElementById("itemType"), EQUIPMENT_TYPES);
    populateSelect(document.getElementById("itemBrand"), BRANDS);
    populateSelect(document.getElementById("eqType"), EQUIPMENT_TYPES);
    populateSelect(document.getElementById("eqBrand"), BRANDS);

    // Update suggested parameter rows when changing type while creating new equipment
    document.getElementById("eqType").addEventListener("change", (e) => {
        if (!document.getElementById("eqId").value) {
            fillDefaultParamRowsForType(e.target.value);
        }
    });
    document.getElementById("addParamRowBtn").addEventListener("click", () => addParamRow());

    // Default valid rental dates (tomorrow 10:00 -> day after tomorrow 18:00)
    const from = new Date();
    from.setDate(from.getDate() + 1);
    from.setHours(10, 0, 0, 0);
    const to = new Date(from);
    to.setDate(to.getDate() + 1);
    to.setHours(18, 0, 0, 0);
    document.getElementById("rentalFrom").value = toInputDateTime(from);
    document.getElementById("rentalTo").value = toInputDateTime(to);

    // Navigation
    document.querySelectorAll(".nav-tab").forEach((btn) => {
        btn.addEventListener("click", () => switchView(btn.dataset.view));
    });

    // Close modals
    document.querySelectorAll("[data-close-modal]").forEach((btn) => {
        btn.addEventListener("click", () => closeModal(btn.dataset.closeModal));
    });

    // Filters
    document.getElementById("filterType").addEventListener("change", renderEquipment);
    document.getElementById("filterBrand").addEventListener("change", renderEquipment);
    document.getElementById("filterSearch").addEventListener("input", renderEquipment);
    document.getElementById("refreshEquipmentBtn").addEventListener("click", loadEquipment);
    document.getElementById("refreshRentalsBtn").addEventListener("click", loadRentals);
    document.getElementById("refreshUsersBtn").addEventListener("click", loadUsers);

    // Scope toggle
    document.querySelectorAll("#rentalScopeToggle .seg-btn").forEach((btn) => {
        btn.addEventListener("click", () => {
            state.rentalScope = btn.dataset.scope;
            sessionStorage.setItem("craggear_rental_scope", state.rentalScope);
            syncRentalScopeButtons();
            loadRentals();
        });
    });

    // Hash navigation (Back / Forward)
    window.addEventListener("hashchange", () => {
        const hashView = window.location.hash.replace(/^#/, "");
        if (hashView && hashView !== state.currentView) {
            switchView(hashView, { pushHash: false });
        }
    });

    // Open add equipment
    document.getElementById("openAddEquipmentBtn").addEventListener("click", () => openEquipmentModal());

    // Login form
    document.getElementById("loginForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const email = document.getElementById("loginEmail").value.trim();
        const password = document.getElementById("loginPassword").value;
        setCredentials(email, password);
        try {
            const currentUser = await api.getMe();
            state.currentUser = currentUser;
            saveUser(currentUser);
            closeModal("loginModal");
            e.target.reset();
            renderAuthArea();
            switchView(state.currentView, { pushHash: false });
            showToast(`Vítejte, ${currentUser.firstName}!`);
        } catch (err) {
            clearCredentials();
            showToast(err.status === 401 ? "Neplatný email nebo heslo." : err.message, true);
        }
    });

    // Register form
    document.getElementById("registerForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const dto = {
            firstName: document.getElementById("regFirstName").value.trim(),
            lastName: document.getElementById("regLastName").value.trim(),
            birthDate: document.getElementById("regBirthDate").value,
            phone: document.getElementById("regPhone").value.trim(),
            email: document.getElementById("regEmail").value.trim(),
            password: document.getElementById("regPassword").value,
        };
        try {
            await api.register(dto);
            closeModal("registerModal");
            e.target.reset();
            showToast("Účet byl vytvořen! Nyní se můžete přihlásit.");
            openModal("loginModal");
            document.getElementById("loginEmail").value = dto.email;
            document.getElementById("loginPassword").value = "";
        } catch (err) {
            showToast(err.message, true);
        }
    });

    // Equipment create/edit form
    document.getElementById("equipmentForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const id = document.getElementById("eqId").value;
        const dto = {
            type: document.getElementById("eqType").value,
            brand: document.getElementById("eqBrand").value,
            inventoryNumber: Number(document.getElementById("eqInventoryNumber").value),
            condition: document.getElementById("eqCondition").value.trim(),
            manufactureDate: document.getElementById("eqManufactureDate").value,
            purchaseDate: document.getElementById("eqPurchaseDate").value,
            parameters: collectParamsFromRows(),
        };

        try {
            if (id) {
                await api.updateEquipment(Number(id), dto);
                showToast("Vybavení bylo aktualizováno.");
            } else {
                await api.createEquipment(dto);
                showToast("Nové vybavení bylo přidáno.");
            }
            closeModal("equipmentModal");
            loadEquipment();
        } catch (err) {
            showToast(err.message, true);
        }
    });

    // Add item to reservation cart
    document.getElementById("addItemBtn").addEventListener("click", () => {
        const type = document.getElementById("itemType").value;
        const brand = document.getElementById("itemBrand").value;
        const quantity = Number(document.getElementById("itemQty").value);
        if (quantity <= 0) {
            showToast("Počet musí být alespoň 1.", true);
            return;
        }
        const existing = state.cart.find((i) => i.type === type && i.brand === brand);
        if (existing) {
            existing.quantity += quantity;
        } else {
            state.cart.push({ type, brand, quantity });
        }
        renderCart();
    });

    // Submit rental
    document.getElementById("rentalForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        if (state.cart.length === 0) {
            showToast("Přidejte alespoň jednu položku vybavení.", true);
            return;
        }
        const dto = {
            userId: state.currentUser.userId,
            fromDateTime: document.getElementById("rentalFrom").value,
            toDateTime: document.getElementById("rentalTo").value,
            info: document.getElementById("rentalInfo").value.trim(),
            items: state.cart,
        };
        try {
            const created = await api.createRental(dto);
            state.cart = [];
            renderCart();
            document.getElementById("rentalInfo").value = "";
            const resultEl = document.getElementById("createdRentalResult");
            resultEl.classList.remove("hidden");
            resultEl.innerHTML = `
                <h3>Výpůjčka #${created.rentalId} vytvořena</h3>
                <p>Přiřazené kusy:</p>
                <ul>
                    ${(created.equipmentList || [])
                        .map((eq) => `<li>#${eq.inventoryNumber} ${BRANDS[eq.brand] || eq.brand} (${EQUIPMENT_TYPES[eq.type] || eq.type})</li>`)
                        .join("")}
                </ul>
            `;
            showToast(`Výpůjčka #${created.rentalId} byla úspěšně vytvořena!`);
        } catch (err) {
            showToast(err.message, true);
        }
    });

    // My Account: update profile
    document.getElementById("accountProfileForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        if (!state.currentUser) return;
        const dto = {
            firstName: document.getElementById("accFirstName").value.trim(),
            lastName: document.getElementById("accLastName").value.trim(),
            birthDate: document.getElementById("accBirthDate").value,
            phone: document.getElementById("accPhone").value.trim(),
            email: document.getElementById("accEmail").value.trim(),
        };
        try {
            const updated = await api.updateUser(state.currentUser.userId, dto);
            syncOwnCredentialsEmail(updated.email);
            state.currentUser = updated;
            saveUser(updated);
            renderAuthArea();
            renderAccountView();
            showToast("Údaje účtu byly aktualizovány.");
        } catch (err) {
            showToast(err.message, true);
        }
    });

    // My Account: change password
    document.getElementById("accountPasswordForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        if (!state.currentUser) return;
        const newPassword = document.getElementById("accNewPassword").value;
        const confirmPassword = document.getElementById("accConfirmPassword").value;
        if (newPassword !== confirmPassword) {
            showToast("Zadaná hesla se neshodují.", true);
            return;
        }
        try {
            await api.updateUserPassword(state.currentUser.userId, { password: newPassword });
            syncOwnCredentialsPassword(newPassword);
            e.target.reset();
            showToast("Heslo bylo úspěšně změněno.");
        } catch (err) {
            showToast(err.message, true);
        }
    });

    // My Account: delete own account
    document.getElementById("deleteOwnAccountBtn").addEventListener("click", async () => {
        if (!state.currentUser) return;
        if (!confirm("Opravdu chcete trvale smazat svůj účet? Tuto akci nelze vrátit zpět.")) return;
        try {
            await api.deleteUser(state.currentUser.userId);
            logout("Váš účet byl smazán.");
        } catch (err) {
            showToast(err.message, true);
        }
    });

    // Admin / Self modal: update user profile
    document.getElementById("editUserForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const id = Number(document.getElementById("editUserId").value);
        const dto = {
            firstName: document.getElementById("editUserFirstName").value.trim(),
            lastName: document.getElementById("editUserLastName").value.trim(),
            birthDate: document.getElementById("editUserBirthDate").value,
            phone: document.getElementById("editUserPhone").value.trim(),
            email: document.getElementById("editUserEmail").value.trim(),
        };
        try {
            const updated = await api.updateUser(id, dto);
            if (state.currentUser && id === state.currentUser.userId) {
                syncOwnCredentialsEmail(updated.email);
                state.currentUser = updated;
                saveUser(updated);
                renderAuthArea();
            }
            closeModal("editUserModal");
            showToast("Údaje uživatele byly aktualizovány.");
            loadUsers();
        } catch (err) {
            showToast(err.message, true);
        }
    });

    // Admin / Self modal: update user password
    document.getElementById("editUserPasswordForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const id = Number(document.getElementById("editUserId").value);
        const newPassword = document.getElementById("editUserNewPassword").value;
        const confirmPassword = document.getElementById("editUserConfirmPassword").value;
        if (newPassword !== confirmPassword) {
            showToast("Zadaná hesla se neshodují.", true);
            return;
        }
        try {
            await api.updateUserPassword(id, { password: newPassword });
            if (state.currentUser && id === state.currentUser.userId) {
                syncOwnCredentialsPassword(newPassword);
            }
            e.target.reset();
            closeModal("editUserModal");
            showToast("Heslo uživatele bylo změněno.");
        } catch (err) {
            showToast(err.message, true);
        }
    });

    // Restore active view immediately (no flash back to catalog), then verify session in background
    renderAuthArea();
    const initialView =
        window.location.hash.replace(/^#/, "") ||
        sessionStorage.getItem("craggear_view") ||
        "equipment";
    switchView(initialView, { pushHash: false });

    if (state.currentUser && getStoredCredentials()) {
        api.getMe()
            .then((fresh) => {
                const changed = JSON.stringify(fresh) !== JSON.stringify(state.currentUser);
                state.currentUser = fresh;
                saveUser(fresh);
                if (changed) {
                    renderAuthArea();
                    if (state.currentView === "account") renderAccountView();
                }
            })
            .catch((err) => {
                if (err.status === 401) {
                    logout("Přihlášení vypršelo, přihlaste se prosím znovu.");
                }
            });
    }
}

init();
