import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import SvgIcon from './components/SvgIcon.vue'
import './assets/fonts/lxgw-marker-gothic.css'
import './assets/styles/common.css'

const app = createApp(App)
app.use(router)
app.component('SvgIcon', SvgIcon)
app.mount('#app')
