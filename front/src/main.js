import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

import { ElButton, ElForm, ElFormItem, ElInput, ElRadioButton, ElRadioGroup } from 'element-plus'
import 'element-plus/es/components/button/style/css.mjs'
import 'element-plus/es/components/form/style/css.mjs'
import 'element-plus/es/components/form-item/style/css.mjs'
import 'element-plus/es/components/input/style/css.mjs'
import 'element-plus/es/components/radio-button/style/css.mjs'
import 'element-plus/es/components/radio-group/style/css.mjs'
import 'element-plus/es/components/message/style/css.mjs'
import './style.css'

const app = createApp(App)

app.use(router)

// 全局注册各页面共用的表单控件，弹窗和分页只在待办页引入。
for (const component of [ElButton, ElForm, ElFormItem, ElInput, ElRadioButton, ElRadioGroup]) {
  app.component(component.name, component)
}

app.mount('#app')
