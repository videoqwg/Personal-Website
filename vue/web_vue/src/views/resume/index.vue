<template>
  <div class="resume-container">
    <el-row :gutter="24">
      <!-- 左侧主体内容 -->
      <el-col :xs="24" :sm="24" :lg="16">
        <!-- 个人信息头栏 -->
        <div class="header-card">
          <div class="header-content">
            <div class="basic-info">
              <h1>{{ personalInfo.name }}</h1>
              <p class="position">{{ personalInfo.position }}</p>
              <div class="info-tags">
                <el-tag type="info">{{ personalInfo.age }}岁</el-tag>
                <el-tag type="info">{{ personalInfo.major }}</el-tag>
                <el-tag type="info">{{ personalInfo.degree }}</el-tag>
              </div>
            </div>
            <el-avatar :src="avatarUrl" fit="fill" class="header-avatar"></el-avatar>
          </div>
          <div class="contact-bar">
            <div v-for="(item, index) in contacts" :key="index" class="contact-item">
              <i :class="item.icon"></i>
              <span v-if="item.icon !== 'el-icon-link'">{{ item.value }}</span>
              <a v-else :href="item.value" target="_blank">github.com/videoqwg</a>
            </div>
          </div>
        </div>

        <!-- 教育背景 -->
        <el-card class="section-card">
          <div class="section-header">
            <i class="el-icon-school"></i>
            <h3>教育背景</h3>
          </div>
          <el-timeline>
            <el-timeline-item v-for="(edu, index) in education" :key="index" :timestamp="edu.time" placement="top"
              type="primary" color="#409EFF">
              <div class="edu-card">
                <h4>{{ edu.school }}</h4>
                <p class="major-tag">{{ edu.major }}</p>
                <div class="edu-detail">
                  <el-tag effect="plain" size="mini">GPA {{ edu.gpa }}</el-tag>
                  <el-tag effect="plain" size="mini" type="success">{{ edu.degree }}</el-tag>
                </div>
                <p class="edu-desc">{{ edu.description }}</p>

                <div>
                  <p class="edu-desc responsibility">荣获奖项：</p>
                  <ul>
                    <li v-for="(item, rIndex) in edu.prizes" :key="rIndex">{{ item }}</li>
                  </ul>
                </div>

              </div>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <!-- 工作经历 -->
        <el-card class="section-card">
          <div class="section-header">
            <i class="el-icon-tickets"></i>
            <h3>工作经历</h3>
          </div>
          <div v-for="(internship, index) in internships" :key="index" class="project-card">
            <div class="project-header">
              <div class="project-title">
                <span class="project-time">{{ internship.time }}</span>
                <h4>{{ internship.name }}</h4>
                <el-tag type="warning">{{ internship.role }}</el-tag>
              </div>
            </div>
            <div class="project-content">
              <div class="responsibility">
                <h5>主要职责：</h5>
                <ul>
                  <li v-for="(item, rIndex) in internship.responsibilities" :key="rIndex">{{ item }}</li>
                </ul>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 项目经历 -->
        <el-card class="section-card">
          <div class="section-header">
            <i class="el-icon-data-line"></i>
            <h3>项目经历</h3>
          </div>
          <div v-for="(project, index) in projects" :key="index" class="project-card">
            <div class="project-header">
              <div class="project-title">
                <span class="project-time">{{ project.time }}</span>
                <h4>{{ project.name }}</h4>
              </div>
              <div class="tech-tags">
                <el-tag v-for="(tech, tIndex) in project.techStack" :key="tIndex" size="mini" effect="plain">
                  {{ tech }}
                </el-tag>
              </div>
            </div>
            <div class="project-content">
              <p class="project-desc">{{ project.description }}</p>
            </div>
          </div>
        </el-card>

        <!-- 技术栈 -->
        <el-card class="section-card">
          <div class="section-header">
            <i class="el-icon-cpu"></i>
            <h3>技术能力</h3>
          </div>
          <div class="skill-cloud">
            <el-tag v-for="(skill, index) in skills" :key="index" :type="skill.type" effect="plain">
              {{ skill.name }}
            </el-tag>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧边栏 -->
      <el-col :xs="24" :sm="24" :lg="8">
        <!-- 个人信息卡片 -->
        <el-card class="side-card profile-card">
          <div class="profile-header">
            <el-avatar :size="120" :src="avatarUrl"></el-avatar>
            <h2>{{ personalInfo.name }}</h2>
            <p class="position">{{ personalInfo.position }}</p>
          </div>

          <!-- 联系信息 -->
          <div class="info-block">
            <div class="info-item" v-for="(item, index) in contacts" :key="index">
              <i :class="item.icon"></i>
              <span v-if="item.icon !== 'el-icon-link'">{{ item.value }}</span>
              <a v-else :href="item.value" target="_blank">github.com/videoqwg</a>
            </div>
          </div>

          <!-- 技能雷达图 -->
          <div class="radar-chart">
            <raddar-chart />
          </div>

          <!-- 兴趣爱好 -->
          <div class="hobby-section">
            <h4>兴趣爱好</h4>
            <div class="hobby-grid">
              <div v-for="(hobby, index) in hobbies" :key="index" class="hobby-item">
                <i :class="hobby.icon"></i>
                <span>{{ hobby.name }}</span>
              </div>
            </div>
          </div>

          <!-- 新增二维码区域 -->
          <div class="qr-code-section" style="margin-top: 20px;">
            <h4>联系方式</h4>
            <div class="qr-code-container" style="display: flex; gap: 15px; margin-top: 15px;">
              <div class="qr-code-item" v-for="(qr, index) in qrCodes" :key="index">
                <img :src="qr.url" alt="二维码" style="width: 100%; max-width: 150px; border-radius: 8px;">
                <p style="text-align: center; margin-top: 8px; color: #666; font-size: 12px;">
                  {{ qr.title }}
                </p>
              </div>
            </div>
          </div>
          <div class="download">
            <el-button type="primary" @click="downloadFile">下载简历<i class="el-icon-download el-icon--right"></i></el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>

import RaddarChart from './components/RaddarChart'
import axios from 'axios';
import { resolveApiUrl } from '@/utils/url';
import { mapGetters } from 'vuex'
export default {
  components: { RaddarChart },
  data() {
    return {
      avatarUrl: require("@/assets/resume/hw.jpg"),
      fit: 'cover',
      personalInfo: {
        name: '黄威',
        position: '江西农业大学',
        age: 22,
        major: '数据科学与大数据技术',
        degree: '应届毕业生'
      },
      contacts: [
        { icon: 'el-icon-mobile-phone', value: '18770701003' },
        { icon: 'el-icon-message', value: '3080926500@qq.com' },
        { icon: 'el-icon-location-outline', value: '江西 · 赣州' },
        { icon: 'el-icon-link', value: 'https://github.com/videoqwg' }
      ],
      education: [
        {
          time: '2020/09-2024/06',
          school: '江西农业大学',
          major: '数据科学与大数据技术',
          degree: '本科学位',
          gpa: 3,
          description: '主修C语言程序设计、java、python、计算机组成原理',
          prizes: ['蓝桥杯省级三等奖', '大学生信息技术竞赛省级二等奖', '大学英语六级', '外教杯院级三等奖',
            '2021至2022第一学期专业三等奖学金', '2021至2022第二学期专业三等奖学金', '2022至2023第一学期专业二等奖学金',
            '2022至2023第二学期专业三等奖学金', '2023至2024第一学期国家励志奖学金']
        }
      ],
      internships: [
        {
          time: '2024/01-2024/03',
          name: '东莞市置胜隆机械设备有限公司',
          role: '实习生',
          responsibilities: [
            '负责计算机硬件的维护与升级，协助团队成员解决技术问题，以及完成上级安排的其他技术支持工作',
            '撰写内部稿件、会议记录及工作报告，以支持团队内部的沟通与信息共享',
            '负责收集、清洗和整理数据，确保数据质量，运用统计学方法和数据分析工具对数据进行分析'
          ]
        },
        {
          time: '2025/06-2026/02',
          name: '常州卡恩纳机电有限公司',
          role: '视觉工程师',
          responsibilities: [
            '需求分析: 与甲方确认检测标准,明确检测需求、检测精度、硬件选型、硬件搭建',
            '通信调试: 完成工控机、相机、光源控制器、PLC、上位机及交换机的接入与连接,配置设备IP与端口,熟悉 TCP/IP、Profinet、串口等通信协议',
            '方案搭建：根据检测需求搭建视觉方案，并根据甲方产品测试结果改进方案',
            '现场排障: 针对现场通信异常、接口故障、良率下降等问题进行快速定位与处理',
            '文档编写与培训: 编写视觉系统操作说明书及维护手册，并对现场操作人员进行培训'
          ]
        }
      ],
      projects: [
        {
          time: '2024/03 - 2024/05',
          name: '基于springboot+vue2的购物商城',
          techStack: ['Springboot', 'Vue', 'Mybatis', 'Mysql', 'JWT'],
          description: '该项目是一个基于 Spring Boot + Vue.js 的前后端分离电商平台，旨在为用户提供完整的在线购物体验。系统采用 MVC 架构模式，前端使用 Vue 构建用户界面，后端通过 Spring Boot 框架实现业务逻辑，并采用 MyBatis 作为持久层框架，连接 MySQL 数据库存储商品、订单、用户等核心数据。项目还集成了 Redis 缓存以提升系统性能，并使用 JWT 进行用户认证和授权。系统功能包括商品展示、购物车管理、订单处理、用户管理、商品搜索等，旨在为用户提供流畅的购物流程，同时为管理员提供高效的后台管理功能',
        },
        {
          time: '2025/06 - 2026/02',
          name: '载具、胶圈、音圈同心度缺陷检测(传统2D)',
          techStack: ['Visionmaster', 'Generalframework', 'Mvs'],
          description: '载具缺陷检测采用同轴+UV光组合二次曝光获取不同光照条件下的载具图像,分别对载具异物、产品有无检测和溢胶有无检测,其中异物检测采用历史图像与当前图像做图像差运算进行检测,溢胶采用颜色抽取对UV光下发光的胶水进行检测;胶路检测采用UV光,通过导入dxf建模文件对固定区域内发光胶水占比来判断是否缺胶、溢胶;音圈同心度检测采用各测量模块(线线测量、点线测量等)对长度、角度进行检测。',
        },
        {
          time: '2025/06 - 2026/02',
          name: '点焊、载具、磁路、音膜、缺陷检测（深度学习）',
          techStack: ['Visionmaster', 'Generalframework', 'Mvs'],
          description: '传统2D视觉算法用于深度学习训练集图像、胶水状态检测及产品同心度等基础数据的处理和收集;深度学习用于检测产品各种复杂情况下出现的不同表现并对输出结果进行识别并分类;对于高精度复杂检测需求采用图像分割深度学习模块以像素为单位输出识别面积、位置及类型;对于特征明显且需要定位缺陷采用目标识别深度学习模块输出识别类型及位置;特征明显无需定位缺陷则使用图像分类深度学习模块直接输出识别类型。',
        }
      ],
      skills: [
        { name: 'VisionMaster', level: 90, type: '' },
        { name: 'Generalframework', level: 95, type: 'success' },
        { name: 'Mvs', level: 90, type: 'info' },
        { name: 'VisionTrain', level: 75, type: 'warning' },
        { name: 'C#', level: 85, type: 'danger' },
        { name: 'Java', level: 95, type: '' },
        { name: 'Python', level: 90, type: 'success' },
      ],
      hobbies: [
        { name: '开源贡献', icon: 'el-icon-star-on' },
        { name: '技术写作', icon: 'el-icon-document' },
        { name: '摄影', icon: 'el-icon-camera' },
        { name: '徒步', icon: 'el-icon-place' }
      ],
      qrCodes: [
        {
          title: "微信好友",
          url: require("@/assets/resume/wechat.png")
        },
        {
          title: "QQ好友",
          url: require("@/assets/resume/qq.png")
        }
      ]
    }
  },
  computed: {
    ...mapGetters([
      'token'
    ]),
  },
  methods:{
    async downloadFile() {
      //const url = 'http://127.0.0.1:8080/system/user/download'; // 后端下载接口地址
      //const url = 'http://huangw.top/system/user/download'; // 后端下载接口地址
      const url = resolveApiUrl('/system/user/download');
      const token = this.token; // 从 Vuex Store 中获取 token

      try {
        const response = await axios({
          url: url,
          method: 'GET',
          responseType: 'blob', // 重要：指定响应类型为 blob
          headers: {
            Authorization: `Bearer ${token}`, // 添加 Authorization 请求头
            'Cache-Control': 'no-store', // 或 'no-cache'
            'Pragma': 'no-cache'
          },
        });

        // 创建一个临时的 URL 对象
        const urlObject = window.URL.createObjectURL(new Blob([response.data]));
        // 创建一个临时的 <a> 标签
        const link = document.createElement('a');
        link.href = urlObject;
        link.setAttribute('download', '简历.pdf'); // 设置下载文件的名称
        document.body.appendChild(link);
        link.click(); // 触发下载
        // 移除 <a> 标签
        document.body.removeChild(link);
        // 释放 URL 对象
        window.URL.revokeObjectURL(urlObject);
      } catch (error) {
        console.error('文件下载失败', error);
      }
    },
  }
}
</script>

<style lang="scss" scoped>
.resume-container {
  padding: 30px;
  background: #f8f9fa;
}

.header-card {
  background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%);
  border-radius: 12px;
  padding: 30px;
  color: white;
  margin-bottom: 24px;

  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    .basic-info {
      h1 {
        font-size: 32px;
        margin: 0 0 8px 0;
      }

      .position {
        font-size: 18px;
        color: rgba(255, 255, 255, 0.9);
        margin-bottom: 12px;
      }

      .info-tags .el-tag {
        margin-right: 8px;
        background: rgba(255, 255, 255, 0.1);
        color: white;
      }
    }

    .header-avatar {
      border: 3px solid white;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
      background: white;
    }

    @media (min-width: 768px) {
      .el-avatar {
        width: 100px;
        height: 100px;
      }
    }

    @media (max-width: 767px) {
      .el-avatar {
        width: 90px;
        height: 70px;
      }
    }
  }

  .contact-bar {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 15px;

    .contact-item {
      display: flex;
      align-items: center;

      i {
        margin-right: 8px;
        font-size: 18px;
      }
    }
  }
}

.section-card {
  margin-bottom: 24px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

  .section-header {
    display: flex;
    align-items: center;
    margin-bottom: 20px;

    i {
      font-size: 24px;
      color: #409EFF;
      margin-right: 12px;
    }

    h3 {
      margin: 0;
      color: #303133;
    }
  }
}

.edu-card {
  background: #f8fafc;
  padding: 16px;
  border-radius: 8px;

  .major-tag {
    color: #409EFF;
    font-weight: 500;
    margin: 8px 0;
  }

  .edu-detail .el-tag {
    margin-right: 8px;
  }

  .edu-desc {
    color: #606266;
    line-height: 1.6;
    margin-top: 12px;
  }
}

.project-card {
  background: white;
  border-left: 3px solid #409EFF;
  padding: 16px;
  margin-bottom: 20px;

  .project-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    .project-title {
      display: flex;
      align-items: center;
      gap: 12px;

      .project-time {
        color: #909399;
        font-size: 13px;
      }

      h4 {
        margin: 0;
        font-size: 16px;
      }
    }
  }

  .project-desc {
    color: #606266;
    line-height: 1.6;
  }

  .responsibility {
    margin-top: 12px;

    h5 {
      color: #409EFF;
      margin: 12px 0 8px 0;
    }

    ul {
      padding-left: 20px;
      color: #606266;

      li {
        margin-bottom: 6px;
        line-height: 1.5;
      }
    }
  }
}

.skill-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  padding: 15px;

  .skill-item {
    background: #409EFF;
    color: white;
    padding: 8px 16px;
    border-radius: 20px;
    font-size: 14px;
    transition: all 0.3s;
    cursor: pointer;

    &:hover {
      transform: scale(1.1);
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
    }
  }
}

// 右侧边栏样式
.side-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

  &.profile-card {
    .profile-header {
      text-align: center;
      padding: 20px 0;

      h2 {
        margin: 16px 0 8px 0;
        color: #303133;
      }

      .position {
        color: #909399;
        font-size: 16px;
      }
    }

    .info-block {
      .info-item {
        display: flex;
        align-items: center;
        padding: 12px 20px;
        margin: 8px 0;
        background: #f8fafc;
        border-radius: 8px;

        i {
          font-size: 18px;
          color: #409EFF;
          margin-right: 12px;
        }
      }
    }

    .hobby-section {
      margin-top: 24px;

      h4 {
        color: #303133;
        margin-bottom: 16px;
      }

      .hobby-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 12px;

        .hobby-item {
          display: flex;
          align-items: center;
          padding: 12px;
          background: #f8fafc;
          border-radius: 8px;

          i {
            color: #409EFF;
            margin-right: 8px;
            font-size: 18px;
          }
        }
      }
    }
  }
}

.radar-chart {
  height: 300px;
  margin: 20px 0;
}

.qr-code-section {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.qr-code-item {
  flex: 1;
  text-align: center;
}

.qr-code-item img {
  border: 1px solid #eee;
  padding: 5px;
  background: white;
}

.download {
  display: flex;
  justify-content: center; /* 水平居中 */
}
</style>