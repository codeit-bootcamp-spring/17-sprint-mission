import {$, api, notice, icon, escapeText as esc} from './api.js'
import {account} from './auth.js'
import {members} from './user.js'
import {channels, createChannel, title} from './channel.js'
import {composer, openRoom, messages} from './message.js'

document.querySelectorAll('[data-icon]').forEach(button => button.innerHTML = icon(button.dataset.icon))
document.querySelectorAll('.brand').forEach(element => {
  element.innerHTML = '<svg viewBox="0 0 40 40" aria-hidden="true"><path fill="#9687ff" d="M3 15Q3 4 15 4H25Q37 4 37 16V21Q37 32 25 32H15L5 38 6 28Q3 25 3 20Z"/><path d="M11 16v4m6-9v14m6-11v8m6-7v4" stroke="#151328" stroke-width="3" stroke-linecap="round"/></svg>Discodeit'
})

function landscape() {
  const canvas = $('#sky')
  const ctx = canvas.getContext('2d')
  const width = canvas.width = canvas.clientWidth * 1.5
  const height = canvas.height = canvas.clientHeight * 1.5
  let seed = 45
  const random = () => (seed = seed * 16807 % 2147483647) / 2147483647
  ctx.fillStyle = 'white'
  for (let i = 0; i < width / 3; i++) {
    ctx.globalAlpha = random() * 0.8
    const size = random() * 2.5
    ctx.fillRect(random()*width, random()*height*0.8, size, size)
  }
  ctx.globalAlpha = 1
  ctx.shadowColor = '#ffcee3'
  ctx.shadowBlur = 70
  ctx.fillStyle = '#ffebdf'
  ctx.beginPath()
  ctx.arc(width*.805,height*.55,Math.min(width,height)*.069,0,Math.PI*2)
  ctx.fill()
  ctx.shadowBlur = 0
  ;['#7766b4','#534692','#382e70','#231f50','#12132e'].forEach((color,i) => {
    ctx.beginPath()
    ctx.moveTo(0,height)
    let noise = 0
    for (let x=0; x<=width+3; x+=3) {
      noise = noise*.96 + (random()-.5)*5
      const u = x/width
      const ridge = .54 + i*.09 + .21*Math.sin(Math.PI*u) + .046*Math.cos(17*u+i*2) + .019*Math.sin(43*u+i)
      ctx.lineTo(x,height*ridge+noise)
    }
    ctx.lineTo(width,height)
    ctx.fillStyle = color
    ctx.fill()
  })
}
const welcome = $('#welcome')
const logoutButton = $('#logout')
const historyPanel = $('#history')
window.onresize = () => { if (!welcome.hidden) landscape() }

const main = $('main')
const closePanels = () => main.removeAttribute('data-panel')
$('#menu').onclick = () => main.dataset.panel = 'nav'
$('#people').onclick = () => main.dataset.panel = 'members'
$('#shade').onclick = closePanels
logoutButton.onclick = () => {
  sessionStorage.removeItem('discodeit.chat')
  location.reload()
}

function start(id) {
  sessionStorage.setItem('discodeit.chat',id)
  welcome.hidden = true
  main.hidden = false
  let selected
  let running = false
  let queued = false
  let lastUsers = ''
  let lastChannels = ''
  let lastActive = 0
  function choose(roomId) {
    closePanels()
    selected = roomId
    openRoom(roomId)
    refresh()
  }
  async function refresh() {
    if (running) {
      queued = true
      return
    }
    running = true
    try {
      const [users, rooms, reads] = await Promise.all([
        api('user/findAll'), api('channel/findAll?userId=' + id), api('readStatus/findAllByUserId?userId=' + id)
      ])
      const me = users.find(user => user.id === id)
      if (!me) return logoutButton.click()
      if (Date.now() - lastActive > 60000) {
        lastActive = Date.now()
        api('user/updateUserStatusByUserId?userId=' + id,'PUT',{newLastActiveAt:new Date()})
          .catch(() => notice('온라인 상태를 갱신하지 못했어요.'))
      }
      users.sort((a,b) => a.username.localeCompare(b.username))
      const userKey = JSON.stringify(users)
      if (lastUsers !== userKey) {
        members(users, me, refresh)
        lastUsers = userKey
      }
      if (queued) return
      const room = rooms.find(item => item.id === selected) || rooms[0]
      selected = room?.id
      openRoom(selected)
      const create = type => createChannel(type, users, id, choose)
      const channelKey = JSON.stringify([rooms,reads,selected,userKey])
      if (lastChannels !== channelKey) {
        channels(rooms,users,selected,choose,create,reads)
        lastChannels = channelKey
        $('#heading').innerHTML = room ? icon(room.type === 'PUBLIC' ? 'hash':'lock') +
          '<div class="truncate">' + esc(title(room,users)) + '<small>' + esc(room.description || '비공개 채널') + '</small></div>' : '채팅'
        if (!room) {
          historyPanel.innerHTML = '<div class="empty"><h2>첫 채널을 만들어 보세요</h2><button class="primary">공개 채널 만들기</button><button>비공개 채널 만들기</button></div>'
          historyPanel.onclick = null
          historyPanel.querySelector('.primary').onclick = () => create('PUBLIC')
          historyPanel.querySelector('button:last-child').onclick = () => create('PRIVATE')
        }
      }
      if (!room) return
      const list = await api('message/findAllByChannelId?channelId=' + room.id)
      if (room.id !== selected) return
      const bottom = messages(list,users,id,refresh)
      const read = reads.find(item => item.channelId === room.id)
      const latest = list.at(-1)?.createdAt
      if (bottom && !document.hidden && latest && (!read || Date.parse(latest) > Date.parse(read.lastReadAt))) {
        if (read) await api('readStatus/update?readStatusId=' + read.id,'PUT',{newLastReadAt:latest})
        else await api('readStatus/create','POST',{userId:id,channelId:room.id,lastReadAt:latest})
      }
    } catch (error) {
      notice('대화 동기화 실패 · ' + error.message)
    } finally {
      running = false
      if (queued) {
        queued = false
        refresh()
      }
    }
  }
  composer(id,refresh)
  refresh()
  setInterval(() => { if (!document.hidden && !running) refresh() },3000)
  document.onvisibilitychange = () => { if (!document.hidden) refresh() }
}

const saved = sessionStorage.getItem('discodeit.chat')
if (saved) start(saved)
else {
  landscape()
  account(start)
}
