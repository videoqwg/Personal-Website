<template>
  <div class="register-container">
    <AnimatedBackground />

    <el-form :model="registerForm" :rules="rules" ref="registerForm" label-width="100px" class="register-form">
      <h2 class="title">用户注册</h2>

      <!-- 用户名 -->
      <el-form-item label="用户名" prop="nickName">
        <el-input v-model="registerForm.nickName" placeholder="请输入用户名" clearable></el-input>
      </el-form-item>

      <!-- 电子邮箱 -->
      <el-form-item label="电子邮箱" prop="userName">
        <el-input v-model="registerForm.userName" placeholder="请输入邮箱地址" clearable ></el-input>
      </el-form-item>

      <!-- 验证码 -->
      <el-form-item label="验证码" prop="code">
        <div class="code-container">
          <el-input v-model="registerForm.code" placeholder="请输入验证码" style="width: 55%"></el-input>
          <el-button :disabled="codeDisabled" @click="sendSms" style="width: 40%; margin-left: 5%">
            {{ codeButtonText }}
          </el-button>
        </div>
      </el-form-item>

      <!-- 密码 -->
      <el-form-item label="密码" prop="password">
        <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password></el-input>
      </el-form-item>

      <!-- 确认密码 -->
      <el-form-item label="确认密码" prop="checkPassword">
        <el-input v-model="registerForm.checkPassword" type="password" placeholder="请再次输入密码" show-password></el-input>
      </el-form-item>

      <!-- 按钮 -->
      <el-form-item style="width:100%;">
        <div style="float: right;">
          <router-link class="link-type" :to="'/login'">使用已有账户登录</router-link>
        </div>
        <el-button :loading="loading" size="medium" type="primary" style="width:100%;"
          @click.native.prevent="handleRegister">
          <span v-if="!loading">注 册</span>
          <span v-else>注 册 中...</span>
        </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>


import { sendCode, register , verifyCode} from "@/api/login";
import AnimatedBackground from '@/components/AnimatedBackground'

export default {
  components: {
    AnimatedBackground
  },
  data() {
    const validatePass = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入密码不一致!'));
      } else {
        callback();
      }
    };

    return {
      registerForm: {
        nickName: '',
        userName: '',
        code: '',
        password: '',
        checkPassword: ''
      },
      loading: false,
      codeDisabled: false,
      verified: false,
      codeButtonText: '获取验证码',
      countdown: 60,
      rules: {
        nickName: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ],
        userName: [
          { required: true, message: '请输入邮箱地址', trigger: 'blur' },
          { 
            pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/, 
            message: '邮箱格式不正确', 
            trigger: 'blur' 
          }
        ],
        code: [
          { required: true, message: '请输入验证码', trigger: 'blur' },
          { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 5, max: 16, message: '长度在 5 到 16 个字符', trigger: 'blur' }
        ],
        checkPassword: [
          { required: true, message: '请再次输入密码', trigger: 'blur' },
          { validator: validatePass, trigger: 'blur' }
        ]
      }
    };
  },
  methods: {
    async sendSms() {
      if (!this.registerForm.userName.match(/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/)) {
        this.$message.error('请输入正确的邮箱地址');
        return;
      }
      
      this.codeDisabled = true;
      try {
        const response = await sendCode({ email: this.registerForm.userName });
        if (response.code === 200) {
          this.startCountdown();
        } else {
          this.$message.error(response.message || '发送验证码失败');
          this.codeDisabled = false;
        }
      } catch (error) {
        this.$message.error('发送验证码失败');
        this.codeDisabled = false;
      }
    },

    async verify() {
      try {
        const response = await verifyCode({
          email: this.registerForm.userName,
          code: this.registerForm.code
        });
        return response.code === 200;
      } catch (error) {
        this.$message.error('验证码验证失败');
        return false;
      }
    },

    startCountdown() {
      this.timer = setInterval(() => {
        if (this.countdown <= 0) {
          clearInterval(this.timer);
          this.codeDisabled = false;
          this.codeButtonText = '获取验证码';
          this.countdown = 60;
          return;
        }
        this.countdown--;
        this.codeButtonText = `${this.countdown}秒后重新获取`;
      }, 1000);
    },

    async handleRegister() {
      try {
        const valid = await this.$refs.registerForm.validate();
        if (!valid) return;

        this.loading = true;
        const isVerified = await this.verify();
        if (!isVerified) {
          // this.$message.error('验证码错误');
          return;
        }

        // 移除不需要提交的字段
        const { checkPassword, ...formData } = this.registerForm;
        await register(formData);
        
        this.$message.success(`账号${formData.userName} 注册成功！`);
        this.$router.push("/login");
      } catch (error) {
        console.error('注册失败:', error);
        this.$message.error(error.response?.data?.message || '注册失败');
      } finally {
        this.loading = false;
      }
    }
  },
  beforeDestroy() {
    if (this.timer) clearInterval(this.timer);
  }
};
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
}

.register-form {
  width: 500px;
  padding: 40px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
}

.code-container {
  display: flex;
  justify-content: space-between;
}

.el-form-item {
  margin-bottom: 22px;
}
</style>