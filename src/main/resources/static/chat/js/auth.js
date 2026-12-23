import {$, api, submit, notice} from './api.js'
import {userFields, preview, saveUser} from './user.js'

export function account(start, register = false) {
  const form = $('#account')
  $('h1').textContent = register ? '계정 만들기' : '다시 만나서 반가워요!'
  form.innerHTML = (register ? userFields() : `
    <label>사용자 이름<input name="username" required autocomplete="username" placeholder="사용자 이름 입력"></label>
    <label>비밀번호<input name="password" required type="password" autocomplete="current-password" placeholder="비밀번호 입력"></label>`) +
    '<button class="primary">' + (register ? '회원가입' : '로그인') + '</button>'
  if (register) preview(form)
  $('#switch').innerHTML = register ? '이미 계정이 있나요? <button>로그인</button>' : '계정이 없으신가요? <button>회원가입</button>'
  $('#switch button').onclick = () => {
    if (!form.inert) account(start, !register)
  }
  submit(form, async values => {
    if (register) {
      const user = await saveUser(values)
      account(start)
      form.elements.username.value = user.username
      notice('가입이 완료됐어요. 로그인해 주세요.')
      return
    }
    const user = await api('auth/login','POST',values)
    form.reset()
    start(user.id)
  })
}
