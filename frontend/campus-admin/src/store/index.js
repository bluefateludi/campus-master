//该文件用于创建Vuex中最为核心的store
import Vue from 'vue'
//引入Vuex  npm i vuex@3
import Vuex from 'vuex'
import userOptions from './user'

//应用Vuex插件
Vue.use(Vuex)

//创建并暴露store
export default new Vuex.Store({
    modules:{
        userOptions
    }
})
