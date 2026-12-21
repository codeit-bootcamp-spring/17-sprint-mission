// Uses only the two Sprint Mission 4 APIs. No third-party dependencies.
const USERS_URL = '/api/user/findAll';
const BINARY_CONTENT_URL = '/api/binaryContent/find';

const userList = document.getElementById('userList');
const userCount = document.getElementById('userCount');
const lastUpdated = document.getElementById('lastUpdated');
const refreshButton = document.getElementById('refreshButton');

function showState(title, detail = '') {
    userList.replaceChildren();
    const state = document.createElement('div');
    state.className = 'state-message';
    const heading = document.createElement('p');
    heading.className = 'state-title';
    heading.textContent = title;
    state.append(heading);
    if (detail) {
        const explanation = document.createElement('p');
        explanation.className = 'state-details';
        explanation.textContent = detail;
        state.append(explanation);
    }
    userList.append(state);
}

async function fetchProfileImage(profileId) {
    const response = await fetch(`${BINARY_CONTENT_URL}?binaryContentId=${encodeURIComponent(profileId)}`);
    if (!response.ok) throw new Error(`Profile request failed (${response.status})`);
    const binary = await response.json();
    if (typeof binary.bytes !== 'string' || typeof binary.contentType !== 'string' ||
        !/^image\/(png|jpeg|jpg|gif|webp|avif)$/i.test(binary.contentType)) {
        throw new Error('The profile is not a supported image.');
    }
    return `data:${binary.contentType};base64,${binary.bytes}`;
}

function createUserRow(user) {
    const row = document.createElement('article');
    row.className = 'user-row';

    const avatar = document.createElement('div');
    avatar.className = 'avatar';
    const fallback = document.createElement('span');
    fallback.className = 'avatar-fallback';
    fallback.textContent = String(user.username || '?').trim().charAt(0) || '?';
    avatar.append(fallback);

    if (user.profileId) {
        fetchProfileImage(user.profileId).then(src => {
            const img = document.createElement('img');
            img.alt = `${user.username || '사용자'}의 프로필 이미지`;
            img.loading = 'lazy';
            img.onload = () => { fallback.hidden = true; };
            img.onerror = () => { img.remove(); fallback.hidden = false; };
            img.src = src;
            avatar.append(img);
        }).catch(error => {
            console.warn('프로필 이미지를 불러오지 못했어:', error);
            // Keep the initial-letter fallback; don't show a broken image.
        });
    }

    const info = document.createElement('div');
    info.className = 'user-details';
    const name = document.createElement('h3');
    name.className = 'user-name';
    name.textContent = user.username || '이름 없음';
    const email = document.createElement('p');
    email.className = 'user-email';
    email.textContent = user.email || '이메일 정보 없음';
    info.append(name, email);

    const status = document.createElement('span');
    const online = user.online === true;
    status.className = `status ${online ? 'online' : 'offline'}`;
    status.textContent = online ? '온라인' : '오프라인';
    status.setAttribute('aria-label', `접속 상태: ${status.textContent}`);

    row.append(avatar, info, status);
    return row;
}

async function loadUsers() {
    refreshButton.disabled = true;
    lastUpdated.textContent = '사용자 목록을 불러오는 중...';
    try {
        const response = await fetch(USERS_URL, { cache: 'no-store' });
        if (!response.ok) throw new Error(`GET ${USERS_URL}: HTTP ${response.status}`);
        const users = await response.json();
        if (!Array.isArray(users)) throw new Error('사용자 API 응답이 배열이 아니야.');

        userCount.textContent = `${users.length}명`;
        userList.replaceChildren();
        if (users.length === 0) {
            showState('아직 등록된 사용자가 없어.', 'Postman에서 사용자를 등록한 뒤 새로고침을 눌러 줘.');
        } else {
            const fragment = document.createDocumentFragment();
            users.forEach(user => fragment.append(createUserRow(user)));
            userList.append(fragment);
        }
        lastUpdated.textContent = `마지막 조회: ${new Intl.DateTimeFormat('ko-KR', {hour:'2-digit', minute:'2-digit'}).format(new Date())}`;
    } catch (error) {
        userCount.textContent = '—';
        lastUpdated.textContent = '서버 연결을 확인해 줘.';
        showState('사용자 목록을 가져오지 못했어.', 'Spring Boot 서버가 실행 중인지, /api/user/findAll이 200을 반환하는지 확인해 줘.');
        console.error(error);
    } finally {
        refreshButton.disabled = false;
    }
}

refreshButton.addEventListener('click', loadUsers);
document.addEventListener('DOMContentLoaded', loadUsers);
