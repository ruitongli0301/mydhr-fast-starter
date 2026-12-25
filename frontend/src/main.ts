import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createI18n } from 'vue-i18n'
import { createVuetify } from 'vuetify'
import '@mdi/font/css/materialdesignicons.css'
import 'vuetify/styles'
import './styles/vuexy.css'

import App from './App.vue'
import router from './router'
import defaults from './plugins/vuetify/defaults'
import { vuexyLightTheme } from './plugins/vuetify/theme'
import AppTextField from './components/AppTextField.vue'
import AppSelect from './components/AppSelect.vue'
import AppTextarea from './components/AppTextarea.vue'

const vuetify = createVuetify({
  defaults,
  theme: {
    defaultTheme: 'light',
    themes: {
      light: vuexyLightTheme,
    },
  },
})

const i18n = createI18n({
  legacy: false,
  locale: 'zh_CN',
  messages: { zh_CN: {}, en_US: {} },
})

const app = createApp(App)
app.component('AppTextField', AppTextField)
app.component('AppSelect', AppSelect)
app.component('AppTextarea', AppTextarea)
app.use(createPinia())
app.use(router)
app.use(vuetify)
app.use(i18n)
app.mount('#app')
