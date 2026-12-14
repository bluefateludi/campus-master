<template>

</template>

<script>
const baseurl='';

const token=null;

const login=true;



export default {
  name: "Global",

  baseurl,//axios请求基址

  token,//token

  login,//用户登录状态

  setLogin(login){
    this.login=login
  },
  getLogin(){
    return login;
  }
}
</script>

<style scoped>

</style>
