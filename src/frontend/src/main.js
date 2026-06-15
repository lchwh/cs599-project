import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import './styles/reset.css'
import './styles/variables.css'

const app = createApp(App)
app.use(createPinia())

// 暗色模式
const savedTheme = localStorage.getItem('theme')
if (savedTheme === 'dark' || (!savedTheme && window.matchMedia('(prefers-color-scheme: dark)').matches)) {
  document.documentElement.setAttribute('data-theme', 'dark')
}

app.config.errorHandler = (err, vm, info) => {
  console.error('[Global Error]', err, info)
}

app.mount('#app')
