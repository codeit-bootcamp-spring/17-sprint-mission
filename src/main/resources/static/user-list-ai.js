// 주의: 응답 JSON의 필드 이름(username, email, profileId)은 추측입니다.
// Postman 응답과 다르면 아래 FIELD 값을 고치세요.
const FIELD = { name: 'username', email: 'email', imageId: 'profileId' };

const listEl = document.getElementById('user-list');
const messageEl = document.getElementById('message');

async function fetchJson(url) {
    const res = await fetch(url);
    if (!res.ok) throw new Error(url + ' 실패: ' + res.status);
    return res.json();
}

// 이미지 API 응답 -> <img>에 넣을 수 있는 data URL (bytes는 Base64 문자열)
async function loadImageSrc(imageId) {
    if (!imageId) return '';
    const content = await fetchJson('/api/binaryContent/find?binaryContentId=' + encodeURIComponent(imageId));
    return 'data:' + (content.contentType || 'image/png') + ';base64,' + content.bytes;
}

async function renderUser(user) {
    const li = document.createElement('li');
    li.className = 'user-item';

    const img = document.createElement('img');
    img.className = 'avatar';
    img.alt = '프로필';
    try { img.src = await loadImageSrc(user[FIELD.imageId]); } catch (e) { console.error(e); }

    const box = document.createElement('div');
    const name = document.createElement('div');
    name.className = 'name';
    name.textContent = user[FIELD.name] ?? '(이름 없음)';
    const sub = document.createElement('div');
    sub.className = 'sub';
    sub.textContent = user[FIELD.email] ?? '';
    box.append(name, sub);

    li.append(img, box);
    listEl.appendChild(li);
}

async function init() {
    try {
        const users = await fetchJson('/api/user/findAll');
        if (users.length === 0) messageEl.textContent = '유저가 없습니다.';
        for (const user of users) await renderUser(user);
    } catch (e) {
        console.error(e);
        messageEl.textContent = '목록을 불러오지 못했습니다. Console을 확인하세요.';
    }
}
init();
