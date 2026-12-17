import {api, multipart, $, escapeText as esc, submit, modal, notice} from './api.js'
import {binary} from './attachment.js'

export function avatar(user) {
  const initial = Array.from(user?.username || '?')[0]
  return `<span class="avatar" style="--h:${initial.codePointAt(0)%250+80}" data-photo="${esc(user?.profileId)}">${esc(initial)}</span>`
}

export function photos(root) {
  for (const element of root.querySelectorAll('[data-photo]:not([data-photo=""])')) {
    binary(element.dataset.photo).then(file => {
      if (!file.image) return
      const image = new Image()
      image.src = file.url
      image.alt = ''
      element.replaceChildren(image)
    }).catch(() => {})
  }
}

export function userFields(user) {
  return `<label class="upload">${avatar(user)} 프로필 사진 선택<input hidden type="file" name="profile" accept="image/*"></label>
    <label>사용자 이름<input required name="username" autocomplete="username" value="${esc(user?.username)}"></label>
    <label>이메일<input required type="email" name="email" autocomplete="email" value="${esc(user?.email)}"></label>
    <label>비밀번호<input required type="password" name="password" autocomplete="new-password" placeholder="${user ? '유지하려면 기존 비밀번호 입력' : '비밀번호 입력'}"></label>`
}

export function preview(form) {
  photos(form)
  form.elements.profile.onchange = event => {
    const file = event.target.files[0]
    if (!file) return
    const image = new Image()
    image.onload = image.onerror = () => URL.revokeObjectURL(image.src)
    image.src = URL.createObjectURL(file)
    form.querySelector('.avatar').replaceChildren(image)
  }
}

export function saveUser({username, email, password, profile}, id) {
  username = username.trim()
  if (!username || !password.trim()) throw new Error('이름과 비밀번호를 입력해 주세요.')
  const body = id ? {newUsername:username,newEmail:email,newPassword:password} : {username,email,password}
  const data = multipart(id ? 'userUpdateRequest' : 'userCreateRequest', body, 'profile', profile.size ? [profile] : [])
  return api(id ? 'user/update?userId=' + id : 'user/create', id ? 'PUT' : 'POST', data)
}

function profileDate(value) {
  if (!value) return '기록 없음'
  return new Date(value).toLocaleString('ko-KR', {
    dateStyle: 'medium', timeStyle: 'medium', timeZone: 'Asia/Seoul'
  })
}

function profileIdRow(label, id) {
  const copy = id ? `<button type="button" aria-label="${label} 복사">복사</button>` : ''
  return `<dt>${label}</dt><dd><code>${esc(id || '없음')}</code>${copy}</dd>`
}

function showProfile(user, dialog) {
  modal('사용자 정보', `
    <div class="profile">
      <span class="portrait ${user.online ? 'online' : ''}">${avatar(user)}</span>
      <div><strong>${esc(user.username)}</strong><div>${user.online ? '온라인' : '오프라인'}</div></div>
    </div>
    <dl class="profile-details">
      <dt>이메일</dt><dd>${esc(user.email)}</dd>
      ${profileIdRow('사용자 ID', user.id)}
      ${profileIdRow('프로필 ID', user.profileId)}
      <dt>가입일</dt><dd>${profileDate(user.createdAt)}</dd>
      <dt>마지막 수정일</dt><dd>${profileDate(user.updatedAt)}</dd>
    </dl>`)
  photos(dialog)
  for (const button of dialog.querySelectorAll('.profile-details button')) {
    button.onclick = async () => {
      const code = button.previousElementSibling
      try {
        await navigator.clipboard.writeText(code.textContent)
        notice('ID를 복사했어요.')
      } catch {
        window.getSelection().selectAllChildren(code)
        notice('선택된 ID를 직접 복사해 주세요.')
      }
    }
  }
}

export function members(users, me, refresh) {
  function identity(user) {
    return `<span class="portrait ${user.online ? 'online' : ''}">${avatar(user)}</span><span class="truncate">${esc(user.username)}</span>`
  }
  const memberList = $('#members')
  const selfButton = $('#self')
  const dialog = $('dialog')
  $('#count').textContent = users.length
  memberList.innerHTML = [true,false].map(online => {
    const group = users.filter(user => user.online === online)
    return `<h3>${online ? '온라인' : '오프라인'} · ${group.length}</h3>` +
      group.map(user => '<button data-id="' + user.id + '">' + identity(user) + '</button>').join('')
  }).join('')
  selfButton.innerHTML = identity(me)
  photos($('nav footer'))
  photos(memberList)
  selfButton.title = '내 상세정보'
  selfButton.onclick = () => showProfile(me, dialog)
  $('#settings').onclick = () => {
    const form = modal('내 정보 수정','<form>' + userFields(me) + '<button class="primary">저장</button></form>')
    preview(form)
    submit(form, async values => {
      await saveUser(values, me.id)
      dialog.close()
      notice('내 정보를 저장했어요.')
      refresh()
    })
  }
  memberList.onclick = event => {
    const user = users.find(item => item.id === event.target.closest('button')?.dataset.id)
    if (user) showProfile(user, dialog)
  }
}
