document.addEventListener('DOMContentLoaded',()=>{const input=document.querySelector('#token');input?.focus();input?.addEventListener('paste',()=>setTimeout(()=>input.form?.requestSubmit(),120));});
