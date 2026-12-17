"use strict";

const USER_API = "/api/user/findAll";
const BINARY_API = "/api/binaryContent/find";

const list = document.getElementById("user-list");
const feedback = document.getElementById("feedback");
const search = document.getElementById("search");
const refresh = document.getElementById("refresh");
const filters = document.querySelectorAll("[data-filter]");

let users = [];
let filter = "all";

async function getJson(url) {
    const response = await fetch(url, { cache: "no-store" });

    if (!response.ok) {
        throw new Error("HTTP " + response.status);
    }

    return response.json();
}

function element(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined) node.textContent = text;
    return node;
}

async function loadProfile(profileId, avatar) {
    if (!profileId) return;

    try {
        const file = await getJson(
            BINARY_API + "?binaryContentId=" +
            encodeURIComponent(profileId)
        );

        if (file.bytes && /^image\/(png|jpeg|jpg|gif|webp|avif|bmp|x-icon)$/i.test(file.contentType)) {
            const img = document.createElement("img");

            img.alt = "";
            img.src = "data:" + file.contentType + ";base64," + file.bytes;
            img.onerror = () => img.remove();

            avatar.appendChild(img);
        }
    } catch (error) {
        console.warn("프로필 이미지 조회 실패", error);
    }
}

function makeUserRow(user) {
    const name = user.username || "이름 없음";
    const online = user.online === true;

    const row = element("li", "user-row");
    const person = element("div", "person");
    const avatar = element(
        "div",
        "avatar",
        Array.from(name)[0].toUpperCase()
    );

    loadProfile(user.profileId, avatar);

    const identity = element("div", "identity");

    identity.append(
        element("p", "username", name),
        element("p", "email", user.email || "이메일 없음")
    );

    person.append(avatar, identity);

    const status = element(
        "span",
        "status " + (online ? "online" : "offline")
    );

    status.append(
        element("span", "dot " + (online ? "online" : "offline")),
        document.createTextNode(online ? "온라인" : "오프라인")
    );

    row.append(person, status);

    return row;
}

function render() {
    const query = search.value.trim().toLowerCase();
    const onlineCount = users.filter(user => user.online === true).length;

    document.getElementById("total-count").textContent = users.length;
    document.getElementById("online-count").textContent = onlineCount;
    document.getElementById("offline-count").textContent =
        users.length - onlineCount;

    const visible = users.filter(user => {
        const matchesStatus =
            filter === "all" ||
            (filter === "online" && user.online === true) ||
            (filter === "offline" && user.online !== true);

        const matchesQuery =
            (user.username || "").toLowerCase().includes(query) ||
            (user.email || "").toLowerCase().includes(query);

        return matchesStatus && matchesQuery;
    });

    list.replaceChildren(...visible.map(makeUserRow));

    list.hidden = visible.length === 0;
    feedback.hidden = visible.length > 0;
    feedback.classList.remove("error");

    feedback.textContent = users.length === 0
        ? "등록된 사용자가 없습니다."
        : "검색 조건에 맞는 사용자가 없습니다.";

    document.getElementById("result-count").textContent =
        visible.length + "명 표시";
}

async function loadUsers() {
    refresh.disabled = true;
    list.hidden = true;
    feedback.hidden = false;

    feedback.textContent = "사용자 정보를 불러오는 중입니다.";

    try {
        const result = await getJson(USER_API);

        if (!Array.isArray(result)) {
            throw new Error("사용자 목록 응답이 배열이 아닙니다.");
        }

        users = result;
        render();

        document.getElementById("last-refresh").textContent =
            "갱신 " + new Date().toLocaleTimeString("ko-KR");
    } catch (error) {
        console.error(error);

        feedback.classList.add("error");
        feedback.textContent =
            "사용자 목록을 불러오지 못했습니다. " + error.message;
    } finally {
        refresh.disabled = false;
    }
}

search.addEventListener("input", render);

refresh.addEventListener("click", loadUsers);

filters.forEach(button => {
    button.addEventListener("click", () => {
        filter = button.dataset.filter;

        filters.forEach(item => {
            const active = item === button;
            item.classList.toggle("active", active);
            item.setAttribute("aria-pressed", String(active));
        });

        render();
    });
});

loadUsers();