import {$, api, modal, submit, icon, escapeText as esc} from './api.js'

export function title(channel, users) {
  if (channel.type === 'PUBLIC') return channel.name
  return channel.participantIds.map(id => users.find(user => user.id === id)?.username || '탈퇴한 사용자').join(', ')
}

export function createChannel(type, users, id, created) {
  const privateRoom = type === 'PRIVATE'
  const form = modal(privateRoom ? '비공개 채널 만들기' : '공개 채널 만들기',
    '<form>' + (privateRoom ? `
      <input type="search" placeholder="참여자 검색" aria-label="참여자 검색">
      <div class="choices">${users.map(user =>
        `<label><input type="checkbox" name="member" value="${user.id}" ${user.id === id ? 'checked disabled' : ''}>${esc(user.username)}${user.id === id ? ' (나)' : ''}</label>`
      ).join('')}</div>` :
      '<label>채널 이름<input required name="name"></label><label>설명<input required name="description"></label>') +
    '<button class="primary">채널 만들기</button></form>')
  if (privateRoom) {
    form.querySelector('input').oninput = event => {
      for (const label of form.querySelectorAll('label')) {
        label.hidden = !label.textContent.toLowerCase().includes(event.target.value.trim().toLowerCase())
      }
    }
  }
  submit(form, async values => {
    const data = privateRoom ? {participantIds:[id,...new FormData(form).getAll('member')]} : values
    const channel = await api(privateRoom ? 'channel/createPrivate' : 'channel/createPublic','POST',data)
    $('dialog').close()
    created(channel.id)
  })
}

export function channels(list, users, selected, choose, create, reads) {
  const channelList = $('#channels')
  channelList.innerHTML = ['PUBLIC','PRIVATE'].map(type => {
    const label = type === 'PUBLIC' ? '공개 채널' : '비공개 채널'
    const group = list.filter(room => room.type === type)
    return `<h3>${label}<button data-type="${type}" title="${label} 만들기">+</button></h3>` +
      group.map(room => {
        const read = reads.find(item => item.channelId === room.id)
        const unread = room.id !== selected && room.lastMessageAt && (!read || Date.parse(read.lastReadAt) < Date.parse(room.lastMessageAt))
        return `<button data-id="${room.id}" class="${room.id === selected ? 'active' : ''}">
          ${icon(type === 'PUBLIC' ? 'hash' : 'lock')}<span class="truncate">${esc(title(room,users))}</span>${unread ? '<i title="새 메시지"></i>' : ''}</button>`
      }).join('')
  }).join('')
  channelList.onclick = event => {
    const data = event.target.closest('button')?.dataset
    if (data?.type) create(data.type)
    if (data?.id) choose(data.id)
  }
}
