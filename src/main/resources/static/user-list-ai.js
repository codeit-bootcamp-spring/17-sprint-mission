// 주의: 응답 JSON의 필드 이름은 추측입니다.
// Postman 응답과 다르면 아래 FIELD 값만 고치세요.
const FIELD = { name: 'username', email: 'email', imageId: 'profileId', online: 'online' };

const messageEl = document.getElementById('message');

async function fetchJson(url) {
    const res = await fetch(url);
    if (!res.ok) throw new Error(url + ' 실패: ' + res.status);
    return res.json();
}

// 이미지 API 응답의 bytes(Base64 문자열)를 img에 넣을 주소로 바꿉니다.
async function loadImageSrc(imageId) {
    if (!imageId) return '';
    const content = await fetchJson('/api/binaryContent/find?binaryContentId=' + encodeURIComponent(imageId));
    return 'data:' + (content.contentType || 'image/png') + ';base64,' + content.bytes;
}

async function createMember(user) {
    const isOnline = Boolean(user[FIELD.online]);
    const li = document.createElement('li');
    li.className = 'member ' + (isOnline ? 'online' : 'offline');

    const wrap = document.createElement('div');
    wrap.className = 'avatar-wrap';
    const img = document.createElement('img');
    img.className = 'avatar';
    img.alt = '';
    try { img.src = await loadImageSrc(user[FIELD.imageId]); } catch (e) { console.error(e); }
    const dot = document.createElement('span');
    dot.className = 'status-dot';
    wrap.append(img, dot);

    const info = document.createElement('div');
    info.className = 'info';
    const name = document.createElement('div');
    name.className = 'name';
    name.textContent = user[FIELD.name] ?? '(이름 없음)';
    const sub = document.createElement('div');
    sub.className = 'sub';
    sub.textContent = user[FIELD.email] ?? '';
    info.append(name, sub);

    li.append(wrap, info);
    return { li, isOnline };
}

async function init() {
    try {
        const users = await fetchJson('/api/user/findAll');
        const members = await Promise.all(users.map(createMember));
        const online = members.filter(m => m.isOnline);
        const offline = members.filter(m => !m.isOnline);
        online.forEach(m => document.getElementById('online-list').appendChild(m.li));
        offline.forEach(m => document.getElementById('offline-list').appendChild(m.li));
        document.getElementById('online-title').textContent = '온라인 — ' + online.length;
        document.getElementById('offline-title').textContent = '오프라인 — ' + offline.length;
    } catch (e) {
        console.error(e);
        messageEl.textContent = '목록을 불러오지 못했습니다. Console을 확인하세요.';
    }
}
init();
