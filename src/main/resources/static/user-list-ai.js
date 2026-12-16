const USER_API = "/api/user/findAll";
const BINARY_API = "/api/binaryContent/find?binaryContentId=";

const userListElement = document.getElementById("user-list");
const userCountElement = document.getElementById("user-count");
const searchInput = document.getElementById("search-input");

let allUsers = [];

async function loadUsers() {
  try {
    const response = await fetch(USER_API);
    if (!response.ok) {
      throw new Error(`사용자 목록 요청 실패 (HTTP ${response.status})`);
    }

    allUsers = await response.json();

    // 각 사용자의 profileId로 프로필 이미지 데이터를 가져옵니다.
    await Promise.all(allUsers.map(async (user) => {
      user.profileImage = await loadProfileImage(user.profileId);
    }));

    renderUsers(allUsers);
  } catch (error) {
    userCountElement.textContent = "불러오기 실패";
    userListElement.innerHTML =
      `<div class="state-message error">${escapeHtml(error.message)}<br>서버가 실행 중인지 확인해 주세요.</div>`;
  }
}

async function loadProfileImage(profileId) {
  if (!profileId) return null;

  try {
    const response = await fetch(BINARY_API + encodeURIComponent(profileId));
    if (!response.ok) return null;

    const binaryContent = await response.json();
    if (!binaryContent.bytes || !binaryContent.contentType) return null;

    // image/pjpeg는 JPEG 이미지의 별칭이므로 브라우저 호환성을 위해 정규화합니다.
    const contentType = binaryContent.contentType === "image/pjpeg"
      ? "image/jpeg"
      : binaryContent.contentType;

    return `data:${contentType};base64,${binaryContent.bytes}`;
  } catch (error) {
    console.warn("프로필 이미지를 불러오지 못했습니다.", profileId, error);
    return null;
  }
}

function renderUsers(users) {
  userCountElement.textContent = `전체 ${users.length}명`;

  if (users.length === 0) {
    userListElement.innerHTML = '<div class="state-message">검색 결과가 없습니다.</div>';
    return;
  }

  userListElement.innerHTML = users.map((user) => {
    const isOnline = user.online === true;
    const statusClass = isOnline ? "online" : "offline";
    const statusText = isOnline ? "온라인" : "오프라인";
    const initial = (user.username || "?").trim().charAt(0).toUpperCase();

    const avatar = user.profileImage
      ? `<img class="avatar" src="${user.profileImage}" alt="${escapeHtml(user.username)} 프로필 이미지">`
      : `<div class="avatar avatar-fallback" aria-label="기본 프로필">${escapeHtml(initial)}</div>`;

    return `
      <article class="user-card">
        <div class="avatar-wrap">
          ${avatar}
          <i class="status-dot ${statusClass}" title="${statusText}"></i>
        </div>
        <div class="user-info">
          <div class="username">${escapeHtml(user.username || "이름 없음")}</div>
          <div class="email">${escapeHtml(user.email || "")}</div>
        </div>
        <span class="presence">${statusText}</span>
      </article>
    `;
  }).join("");
}

function filterUsers() {
  const keyword = searchInput.value.trim().toLowerCase();

  const filteredUsers = allUsers.filter((user) => {
    const username = (user.username || "").toLowerCase();
    const email = (user.email || "").toLowerCase();
    return username.includes(keyword) || email.includes(keyword);
  });

  renderUsers(filteredUsers);
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (character) => {
    const entities = {
      "&": "&amp;",
      "<": "&lt;",
      ">": "&gt;",
      '"': "&quot;",
      "'": "&#039;"
    };
    return entities[character];
  });
}

searchInput.addEventListener("input", filterUsers);
loadUsers();
