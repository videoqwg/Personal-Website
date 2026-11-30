<template>
  <div class="container">

    <!-- 动画背景 -->
    <div class="area">
      <ul class="circles">
        <li 
          v-for="(circle, index) in circles"
          :key="index"
          :style="{
            left: circle.left,
            width: circle.size,
            height: circle.size,
            animationDelay: circle.delay,
            animationDuration: circle.duration
          }"
        ></li>
      </ul>
    </div>
  </div>
</template>

<script>
export default {
  name: 'DynamicBackground',
  data() {
    return {
      circles: [
        { left: '25%', size: '80px', delay: '0s', duration: '25s' },
        { left: '10%', size: '20px', delay: '2s', duration: '12s' },
        { left: '70%', size: '20px', delay: '4s', duration: '25s' },
        { left: '40%', size: '60px', delay: '0s', duration: '18s' },
        { left: '65%', size: '20px', delay: '0s', duration: '25s' },
        { left: '75%', size: '110px', delay: '3s', duration: '25s' },
        { left: '35%', size: '150px', delay: '7s', duration: '25s' },
        { left: '50%', size: '25px', delay: '15s', duration: '45s' },
        { left: '20%', size: '15px', delay: '2s', duration: '35s' },
        { left: '85%', size: '150px', delay: '0s', duration: '11s' }
      ]
    }
  }
}
</script>

<style scoped>

.container {
  position: fixed;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  z-index: -1;
}

.context h1 {
  text-align: center;
  color: #fff;
  font-size: 50px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
}

.area {
  position: absolute;
  width: 100%;
  height: 100%;
  background: #729cdb;
}

.circles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  margin: 0;
  padding: 0;
}

.circles li {
  position: absolute;
  display: block;
  list-style: none;
  background: rgba(255, 255, 255, 0.2);
  animation: animate 25s linear infinite;
  bottom: -150px;
  border-radius: 0;
  opacity: 1;
}

@keyframes animate {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 1;
    border-radius: 0;
  }
  100% {
    transform: translateY(-1000px) rotate(720deg);
    opacity: 0;
    border-radius: 50%;
  }
}
</style>