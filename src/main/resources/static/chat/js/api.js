export async function api(path, method = 'GET', body) {
  const json = body && !(body instanceof FormData)
  const response = await fetch('/api/' + path, {
    method, body: json ? JSON.stringify(body) : body,
    headers: json ? {'Content-Type': 'application/json'} : {},
    cache: 'no-store', signal: AbortSignal.timeout(15000)
  })
  const data = await response.json().catch(() => null)
  if (!response.ok) {
    const hint = path === 'auth/login' ? '사용자 이름과 비밀번호를 확인해 주세요.'
      : path.startsWith('user/create') || path.startsWith('user/update?') ? '이름과 이메일 중복, 사진 용량을 확인해 주세요.'
      : '입력값과 첨부파일 용량을 확인해 주세요.'
    throw new Error(data?.message || hint + ' (' + response.status + ')')
  }
  return data
}

export function multipart(key, data, field, files) {
  const form = new FormData()
  form.append(key, new Blob([JSON.stringify(data)], {type:'application/json'}))
  for (const file of files) form.append(field, file)
  return form
}

export const $ = selector => document.querySelector(selector)
export const escapeText = value => String(value ?? '').replace(/[&<>"']/g, c => ({
  '&':'&amp;', '<':'&lt;', '>':'&gt;', '"':'&quot;', "'":'&#39;'
}[c]))

const noticeElement = $('#notice')
let timer
export function notice(message) {
  clearTimeout(timer)
  noticeElement.textContent = message
  noticeElement.hidden = false
  timer = setTimeout(() => noticeElement.hidden = true, 4200)
}

export function submit(form, action) {
  form.onsubmit = async event => {
    event.preventDefault()
    if (form.inert) return
    form.inert = true
    try {
      await action(Object.fromEntries(new FormData(form)))
    } catch (error) {
      notice(error instanceof TypeError ? '서버 연결을 확인해 주세요.' : error.message)
    } finally {
      form.inert = false
    }
  }
}

export function modal(title, html) {
  const dialog = $('dialog')
  dialog.innerHTML = '<header><strong></strong><button title="닫기">×</button></header>' + html
  dialog.querySelector('strong').textContent = title
  dialog.querySelector('button').onclick = () => dialog.close()
  dialog.append(noticeElement)
  dialog.onclose = () => {
    if (!dialog.open) document.body.append(noticeElement)
  }
  dialog.showModal()
  return dialog.querySelector('form')
}

const paths = {
  settings:'M12 2l3 3 4 .5.5 4L22 12l-2.5 3-.5 4-4 .5-3 2.5-3-2.5-4-.5-.5-4L2 12l2.5-2.5.5-4L9 5z M15 12a3 3 0 1 0-6 0 3 3 0 1 0 6 0',
  exit:'M10 3H4v18h6M9 12h12m-5-5 5 5-5 5',
  clip:'M21 11 12 20a6 6 0 0 1-8-9l9-9a4 4 0 0 1 6 6l-9 9a2 2 0 0 1-3-3l9-9',
  menu:'M3 6h18M3 12h18M3 18h18',
  users:'M2 20v-2q0-5 7-5t7 5v2M13 7a4 4 0 1 0-8 0 4 4 0 1 0 8 0M16 3q7 4 0 8m2 3q4 1 4 6',
  send:'M3 3l18 9-18 9 3-9zM6 12h15',
  lock:'M5 10h14v11H5zM8 10V7a4 4 0 0 1 8 0v3M12 14v3',
  hash:'M10 3 6 21M18 3l-4 18M4 9h17M3 15h17'
}
export function icon(name) {
  return `<svg aria-hidden="true" viewBox="0 0 24 24"><path d="${paths[name]}"/></svg>`
}
