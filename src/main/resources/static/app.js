const state = {
    user: JSON.parse(localStorage.getItem("lmsUser") || "null"),
    editingIsbn: null,
    activeTab: "books"
};

const $ = (id) => document.getElementById(id);

const statusText = {
    0: "借阅中",
    1: "已归还",
    2: "已逾期"
};

async function api(path, options = {}) {
    const response = await fetch(path, {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    });
    const payload = await response.json();
    if (payload.code !== "SUCCESS") {
        throw new Error(payload.message || payload.code || "请求失败");
    }
    return payload.data;
}

function toast(message, type = "info") {
    const box = $("toast");
    box.textContent = message;
    box.className = `toast ${type === "error" ? "error" : ""}`;
    clearTimeout(window.__toastTimer);
    window.__toastTimer = setTimeout(() => box.classList.add("hidden"), 2600);
}

function requireLogin() {
    if (state.user) {
        $("loginView").classList.add("hidden");
        $("mainView").classList.remove("hidden");
        $("currentUserName").textContent = `${state.user.username} #${state.user.userId}`;
        $("recordUserId").value = state.user.userId;
        refreshAll();
        return;
    }
    $("loginView").classList.remove("hidden");
    $("mainView").classList.add("hidden");
}

function switchTab(tabName) {
    state.activeTab = tabName;
    document.querySelectorAll(".nav-tab").forEach((tab) => {
        tab.classList.toggle("active", tab.dataset.tab === tabName);
    });
    $("booksTab").classList.toggle("hidden", tabName !== "books");
    $("recordsTab").classList.toggle("hidden", tabName !== "records");
    $("pageTitle").textContent = tabName === "books" ? "图书管理" : "借阅记录";
    $("pageMeta").textContent = tabName === "books" ? "库存、借阅与归还状态" : "当前用户与全馆借阅流水";
}

async function loadBooks() {
    const books = await api("/api/books");
    const rows = $("bookRows");
    rows.innerHTML = "";

    if (!books.length) {
        rows.innerHTML = `<tr><td colspan="8">暂无图书</td></tr>`;
        return;
    }

    for (const book of books) {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${escapeHtml(book.isbn)}</td>
            <td>${escapeHtml(book.title)}</td>
            <td>${escapeHtml(book.author)}</td>
            <td>${escapeHtml(book.publisher)}</td>
            <td>${book.totalStock}</td>
            <td>${book.availableStock}</td>
            <td>${book.borrowedStock}</td>
            <td>
                <div class="row-actions">
                    <button class="secondary-action" data-action="borrow" data-isbn="${escapeAttr(book.isbn)}">借阅</button>
                    <button class="ghost-action" data-action="edit" data-book='${escapeAttr(JSON.stringify(book))}'>编辑</button>
                    <button class="danger-action" data-action="delete" data-isbn="${escapeAttr(book.isbn)}">删除</button>
                </div>
            </td>
        `;
        rows.appendChild(tr);
    }
}

async function loadRecords() {
    const userId = $("recordUserId").value.trim();
    const query = userId ? `?userId=${encodeURIComponent(userId)}` : "";
    const records = await api(`/api/borrow-records${query}`);
    const rows = $("recordRows");
    rows.innerHTML = "";

    if (!records.length) {
        rows.innerHTML = `<tr><td colspan="8">暂无借阅记录</td></tr>`;
        return;
    }

    for (const record of records) {
        const live = record.status === 0;
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>#${record.recordId}</td>
            <td>${escapeHtml(record.username || record.userId)}</td>
            <td>${escapeHtml(record.title || "-")}<br><span class="muted">${escapeHtml(record.isbn || "")}</span></td>
            <td>${record.itemId}</td>
            <td>${escapeHtml(record.borrowTime || "-")}</td>
            <td>${escapeHtml(record.dueTime || "-")}</td>
            <td><span class="status-pill ${live ? "live" : "closed"}">${statusText[record.status] || record.status}</span></td>
            <td>
                <div class="row-actions">
                    <button class="primary-action" data-action="return" data-record-id="${record.recordId}" ${live ? "" : "disabled"}>归还</button>
                </div>
            </td>
        `;
        rows.appendChild(tr);
    }
}

async function refreshAll() {
    try {
        if (state.activeTab === "books") {
            await loadBooks();
        } else {
            await loadRecords();
        }
    } catch (error) {
        toast(error.message, "error");
    }
}

async function saveBook(event) {
    event.preventDefault();
    const isbn = $("bookIsbn").value.trim();
    const payload = {
        title: $("bookTitle").value.trim(),
        author: $("bookAuthor").value.trim(),
        publisher: $("bookPublisher").value.trim(),
        coverUrl: $("bookCoverUrl").value.trim() || null,
        totalStock: Number($("bookTotalStock").value)
    };

    try {
        if (state.editingIsbn) {
            await api(`/api/books/${encodeURIComponent(state.editingIsbn)}`, {
                method: "PUT",
                body: JSON.stringify(payload)
            });
            toast("图书已更新");
        } else {
            await api("/api/books", {
                method: "POST",
                body: JSON.stringify({ isbn, ...payload })
            });
            toast("图书已新增");
        }
        clearBookForm();
        await loadBooks();
    } catch (error) {
        toast(error.message, "error");
    }
}

function editBook(book) {
    state.editingIsbn = book.isbn;
    $("bookIsbn").value = book.isbn;
    $("bookIsbn").disabled = true;
    $("bookTitle").value = book.title;
    $("bookAuthor").value = book.author;
    $("bookPublisher").value = book.publisher;
    $("bookCoverUrl").value = book.coverUrl || "";
    $("bookTotalStock").value = book.totalStock;
    $("saveBookBtn").textContent = "保存修改";
    $("cancelEditBtn").classList.remove("hidden");
}

function clearBookForm() {
    state.editingIsbn = null;
    $("bookForm").reset();
    $("bookIsbn").disabled = false;
    $("saveBookBtn").textContent = "新增图书";
    $("cancelEditBtn").classList.add("hidden");
}

async function borrowBook(isbn) {
    if (!state.user) return;
    try {
        await api("/api/borrow-records", {
            method: "POST",
            body: JSON.stringify({ userId: state.user.userId, isbn })
        });
        toast("借阅成功");
        await loadBooks();
    } catch (error) {
        toast(error.message, "error");
    }
}

async function deleteBook(isbn) {
    if (!confirm(`删除 ISBN ${isbn}？`)) return;
    try {
        await api(`/api/books/${encodeURIComponent(isbn)}`, { method: "DELETE" });
        toast("图书已删除");
        await loadBooks();
    } catch (error) {
        toast(error.message, "error");
    }
}

async function returnBook(recordId) {
    try {
        await api(`/api/borrow-records/${recordId}/return`, { method: "POST" });
        toast("归还成功");
        await loadRecords();
    } catch (error) {
        toast(error.message, "error");
    }
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

function escapeAttr(value) {
    return escapeHtml(value).replaceAll("`", "&#096;");
}

$("loginForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        const data = await api("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({
                username: $("loginUsername").value.trim(),
                password: $("loginPassword").value
            })
        });
        state.user = data;
        localStorage.setItem("lmsUser", JSON.stringify(data));
        toast("登录成功");
        requireLogin();
    } catch (error) {
        toast(error.message, "error");
    }
});

$("logoutBtn").addEventListener("click", () => {
    localStorage.removeItem("lmsUser");
    state.user = null;
    requireLogin();
});

$("bookForm").addEventListener("submit", saveBook);
$("cancelEditBtn").addEventListener("click", clearBookForm);
$("refreshBtn").addEventListener("click", refreshAll);
$("loadRecordsBtn").addEventListener("click", loadRecords);

$("borrowBtn").addEventListener("click", () => {
    const isbn = $("borrowIsbn").value.trim();
    if (!isbn) {
        toast("请输入 ISBN", "error");
        return;
    }
    borrowBook(isbn);
});

$("bookRows").addEventListener("click", (event) => {
    const button = event.target.closest("button");
    if (!button) return;
    const { action, isbn, book } = button.dataset;
    if (action === "borrow") borrowBook(isbn);
    if (action === "delete") deleteBook(isbn);
    if (action === "edit") editBook(JSON.parse(book));
});

$("recordRows").addEventListener("click", (event) => {
    const button = event.target.closest("button");
    if (!button || button.disabled) return;
    if (button.dataset.action === "return") returnBook(button.dataset.recordId);
});

document.querySelectorAll(".nav-tab").forEach((tab) => {
    tab.addEventListener("click", () => {
        switchTab(tab.dataset.tab);
        refreshAll();
    });
});

requireLogin();
