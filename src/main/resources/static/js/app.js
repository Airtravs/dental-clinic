document.querySelectorAll('form[data-confirm]').forEach(form=>form.addEventListener('submit',event=>{if(!window.confirm(form.dataset.confirm))event.preventDefault();}));
document.querySelectorAll('.menu a').forEach(link=>{if(link.pathname===location.pathname)link.classList.add('active');});
document.querySelectorAll('input[type="password"][minlength]').forEach(input=>input.addEventListener('input',()=>{input.setCustomValidity(new TextEncoder().encode(input.value).length>72?'Пароль не должен превышать 72 байта UTF-8':'');}));
document.querySelectorAll('input[type="tel"]').forEach(input=>input.addEventListener('input',()=>{input.setCustomValidity(input.value.replace(/[^0-9]/g,'').length<7?'Укажите не менее 7 цифр телефона':'');}));
