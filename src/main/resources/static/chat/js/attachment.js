import {api, modal, escapeText as esc} from './api.js'

const cache = new Map()
export function binary(id) {
  if (!cache.has(id)) {
    const request = api('binaryContent/find?binaryContentId=' + encodeURIComponent(id))
      .then(file => {
        const type = /^image\/(png|jpeg|gif|webp|avif|bmp)$/i.test(file.contentType)
          ? file.contentType : 'application/octet-stream'
        return {name:file.fileName, image:type.startsWith('image/'), url:'data:' + type + ';base64,' + file.bytes}
      }).catch(error => {
        cache.delete(id)
        throw error
      })
    if (cache.size >= 80) cache.delete(cache.keys().next().value)
    cache.set(id, request)
  }
  return cache.get(id)
}

export async function attachment(element, id) {
  try {
    const file = await binary(id)
    const link = document.createElement('a')
    link.download = file.name
    link.href = file.url
    link.textContent = '↓  ' + file.name
    if (file.image) {
      const image = new Image()
      image.src = file.url
      image.alt = file.name
      const button = document.createElement('button')
      button.append(image)
      button.onclick = () => modal(file.name, '<img class="large" alt="" src="' + file.url + '">')
      element.append(button)
    }
    element.append(link)
  } catch {
    element.textContent = '첨부파일을 불러오지 못했어요.'
  }
}

export function filePicker() {
  let files = []
  function render() {
    const tray = document.querySelector('#pending')
    tray.innerHTML = files.map(file => '<button type="button" title="첨부 취소">' + esc(file.name) + ' ×</button>').join('')
    Array.from(tray.children).forEach((button, index) => {
      button.onclick = () => {
        files.splice(index, 1)
        render()
      }
    })
  }
  const input = document.querySelector('#files')
  document.querySelector('#attach').onclick = () => input.click()
  function add(list) {
    files.push(...list)
    render()
    input.value = ''
  }
  input.onchange = () => add(input.files)
  const chat = document.querySelector('#chat')
  chat.ondragover = event => event.preventDefault()
  chat.ondrop = event => {
    event.preventDefault()
    const form = document.querySelector('#composer')
    if (!form.hidden && !form.inert) add(event.dataTransfer.files)
  }
  return {get files() { return files }, reset() { files = []; render() }}
}
