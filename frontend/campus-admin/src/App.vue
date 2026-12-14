<template>
  <div class="tbody">
      <el-container>
        <el-header>
          <Header/>
        </el-header>
        <el-container>
          <Aside/>
          <el-container style="height: 770px; border: 1px solid #eee">
            <el-main>
              <el-empty description="描述文字" v-show="false"></el-empty>
              <router-view></router-view>
            </el-main>
            <el-footer>
              <Footer/>
            </el-footer>
          </el-container>
        </el-container>
      </el-container>
  </div>
</template>

<script>
import Header from "@/components/Header";
import Aside from "@/components/Aside";
import Footer from "@/components/Footer";

export default {
  name: 'App',
  components: {
    Header,
    Aside,
    Footer
  }
}
</script>

<style scoped>
.el-header {
  background-color: #000000;
  color: #333;
  text-align: center;
  line-height: 60px;

}

.el-footer {
  background-color: #D3DCE6;
  color: #333;
  text-align: center;
  line-height: 60px;
}

.el-aside {
  background-color: #D3DCE6;
  color: #333;
  text-align: center;
  line-height: 400px;
}

.el-main {
  background-color: #E9EEF3;
  color: #333;

}
.tbody{
  margin: 0;
  padding: 0;
}

</style>
