import {$, api, multipart, submit, modal, escapeText as esc} from './api.js'
import {avatar, photos} from './user.js'
import {attachment, filePicker} from './attachment.js'

const history = $('#history')
const input = $('textarea')
const picker = filePicker()
const form = $('#composer')
let signature = ''
let current = null

export function openRoom(id) {
  if (current === id) return
  current = id
  signature = ''
  history.textContent = ''
  input.value = ''
  input.style.height = ''
  picker.reset()
  form.hidden = !id
}

export function composer(userId, refresh) {
  input.oninput = () => {
    input.style.height = 'auto'
    input.style.height = input.scrollHeight + 'px'
  }
  input.onkeydown = event => {
    if (event.key === 'Enter' && !event.shiftKey && !event.isComposing && event.keyCode !== 229) {
      event.preventDefault()
      form.requestSubmit()
    }
  }
  submit(form, async () => {
    const content = input.value.trim() || picker.files.map(file => file.name).join(', ')
    if (!content || !current) return
    const channelId = current
    const data = multipart('messageCreateRequest', {content,channelId,authorId:userId}, 'attachments', picker.files)
    await api('message/create','POST',data)
    if (current !== channelId) return
    picker.reset()
    input.value = ''
    input.oninput()
    requestAnimationFrame(() => input.focus())
    history.scrollTop = history.scrollHeight
    refresh()
  })
}

function change(message, remove, refresh) {
  const form = modal(remove ? '메시지를 삭제할까요?' : '메시지 수정',
    '<form>' + (remove ? '' : '<textarea required name="newContent">' + esc(message.content) + '</textarea>') +
    '<button class="primary">' + (remove ? '삭제' : '저장') + '</button></form>')
  submit(form, async values => {
    if (remove) await api('message/delete?messageId=' + message.id, 'DELETE')
    else await api('message/update?messageId=' + message.id, 'PUT', values)
    $('dialog').close()
    refresh()
  })
}

export function messages(list, users, me, refresh) {
  list.sort((a,b) => a.createdAt.localeCompare(b.createdAt))
  const key = JSON.stringify([list,users.map(user => [user.username,user.profileId])])
  const bottom = !signature || history.scrollHeight - history.clientHeight - history.scrollTop < 65
  if (key === signature) return bottom
  signature = key
  const scroll = history.scrollTop
  let date = ''
  history.innerHTML = list.map((message,index) => {
    const user = users.find(item => item.id === message.authorId)
    const time = new Date(message.createdAt)
    const day = time.toLocaleDateString('ko-KR', {dateStyle:'long'})
    const divider = day === date ? '' : '<div class="day">' + day + '</div>'
    date = day
    const own = message.authorId === me
    return `${divider}<article>${avatar(user)}
      <div class="body"><b>${esc(user?.username || '탈퇴한 사용자')}</b>
      <time>${time.toLocaleTimeString('ko-KR',{hour:'numeric',minute:'2-digit'})}</time>
      <p>${esc(message.content)}</p>
      ${(message.attachmentIds || []).map(id => '<div class="file" data-file="' + id + '"></div>').join('')}</div>
      ${own ? `<div class="actions"><button data-edit="${index}">수정</button><button data-delete="${index}">삭제</button></div>` : ''}
      </article>`
  }).join('') || '<div class="empty">첫 메시지를 보내 보세요.</div>'
  history.onclick = event => {
    const data = event.target.closest('button')?.dataset
    if (data?.edit) change(list[data.edit],false,refresh)
    if (data?.delete) change(list[data.delete],true,refresh)
  }
  photos(history)
  history.querySelectorAll('.file').forEach(element => attachment(element,element.dataset.file))
  history.scrollTop = bottom ? history.scrollHeight : scroll
  return bottom
}
