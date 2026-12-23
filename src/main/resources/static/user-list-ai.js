document.addEventListener("DOMContentLoaded", () => {
  loadUsers();
});

async function loadUsers() {
  const listEl = document.getElementById("user-list");
  const countEl = document.getElementById("user-count");

  try {
    const response = await fetch("/api/user/findAll");
    if (!response.ok) {
      throw new Error(`사용자 목록 조회 실패: ${response.status}`);
    }

    const users = await response.json();
    countEl.textContent = `${users.length}명`;

    if (users.length === 0) {
      listEl.innerHTML = `<p class="loading-text">등록된 사용자가 없습니다.</p>`;
      return;
    }

    listEl.innerHTML = "";

    for (const user of users) {
      const itemEl = await createUserItem(user);
      listEl.appendChild(itemEl);
    }
  } catch (error) {
    console.error(error);
    listEl.innerHTML = `<p class="loading-text">데이터를 불러오는 중 오류가 발생했습니다.</p>`;
  }
}

async function createUserItem(user) {
  const article = document.createElement("article");
  article.className = "user-item";

  const infoDiv = document.createElement("div");
  infoDiv.className = "user-info";

  const avatarEl = await createAvatarElement(user);

  const textDiv = document.createElement("div");
  textDiv.className = "user-text";

  const nameEl = document.createElement("span");
  nameEl.className = "username";
  nameEl.textContent = user.username;

  const emailEl = document.createElement("span");
  emailEl.className = "email";
  emailEl.textContent = user.email;

  textDiv.appendChild(nameEl);
  textDiv.appendChild(emailEl);

  infoDiv.appendChild(avatarEl);
  infoDiv.appendChild(textDiv);

  const statusSpan = document.createElement("span");
  const isOnline = Boolean(user.online);
  statusSpan.className = `status-badge ${isOnline ? "status-online" : "status-offline"}`;
  statusSpan.textContent = isOnline ? "온라인" : "오프라인";

  article.appendChild(infoDiv);
  article.appendChild(statusSpan);

  return article;
}

async function createAvatarElement(user) {
  if (user.profileId) {
    try {
      const res = await fetch(`/api/binaryContent/find?binaryContentId=${encodeURIComponent(user.profileId)}`);
      if (res.ok) {
        const binaryContent = await res.json();
        if (binaryContent && binaryContent.bytes) {
          const img = document.createElement("img");
          img.className = "avatar";
          img.alt = `${user.username}의 프로필 이미지`;
          const mimeType = binaryContent.contentType || "image/png";
          img.src = `data:${mimeType};base64,${binaryContent.bytes}`;
          return img;
        }
      }
    } catch (err) {
      console.warn(`프로필 이미지 로드 실패 (${user.username}):`, err);
    }
  }

  const placeholder = document.createElement("div");
  placeholder.className = "avatar-placeholder";
  placeholder.textContent = user.username ? user.username.charAt(0).toUpperCase() : "?";
  return placeholder;
}