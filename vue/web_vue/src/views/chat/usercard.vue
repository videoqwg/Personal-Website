<template>
  <div>
    <div slot="header" class="clearfix">
      <span>关于他</span>
    </div>

    <div class="user-profile">
      <div class="box-center">
        <pan-thumb :image="getAvatarUrl(user.avatar)" :height="'100px'" :width="'100px'" :hoverable="false">
          <div>Hello</div>
          {{ user.nickName }}
        </pan-thumb>
      </div>
      <div class="box-center">
        <div class="user-name text-center">{{ user.name }}</div>
        <div class="user-role text-center text-muted">{{ user.role ? (user.role | uppercaseFirst) : '' }}</div>
      </div>
    </div>

    <div class="user-bio">
      <div class="user-education user-bio-section">
        <div class="user-bio-section-header"><svg-icon icon-class="documentation" /><span>概述</span></div>
        <div class="user-bio-section-body">
          <div class="text-center">
            <!--<div>{{ user.introduction }}</div>-->
            <div>这里什么都没有......</div>
          </div>
        </div>
      </div>

      <div class="user-skills user-bio-section">
        <div class="user-bio-section-header"><svg-icon icon-class="international" /><span>所在地区</span></div>
        <div class="user-bio-section-body">
          <div class="text-center">
            <span v-if="user.location === null">未知地区</span>
            <span v-else>{{ user.location }}</span>
        </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import PanThumb from '@/components/PanThumb'
import { getFriendInfo } from '@/api/user'
import { isHttp, isEmpty } from "@/utils/validate"
import defAva from '@/assets/images/profile.jpg'

export default {
  components: { PanThumb },
  props: {
    userid: {
      type: String,
      default: ''
    },
    userAvatar: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      user: {}
    }
  },
  mounted() {
    this.fetchUser()
  },
  methods: {
    async fetchUser() {
      try {
        const { data } = await getFriendInfo({ 'friendId': this.userid })
        this.user = data
      } catch (error) {
        console.error('Failed to fetch user info:', error)
      }
    },
    getAvatarUrl(Avatar) {
      let avatar = Avatar || ""
      if (!isHttp(avatar)) {
        avatar = (isEmpty(avatar)) ? defAva : process.env.VUE_APP_BASE_API + avatar
      }
      return avatar;
    },
  }
}
</script>

<style lang="scss" scoped>
.box-center {
  margin: 0 auto;
  display: table;
}

.text-muted {
  color: #777;
}

.user-profile {
  .user-name {
    font-weight: bold;
  }

  .box-center {
    padding-top: 10px;
  }

  .user-role {
    padding-top: 10px;
    font-weight: 400;
    font-size: 14px;
  }

  .box-social {
    padding-top: 30px;

    .el-table {
      border-top: 1px solid #dfe6ec;
    }
  }

  .user-follow {
    padding-top: 20px;
  }
}

.user-bio {
  margin-top: 20px;
  color: #606266;

  span {
    padding-left: 4px;
  }

  .user-bio-section {
    font-size: 14px;
    padding: 15px 0;

    .user-bio-section-header {
      border-bottom: 1px solid #dfe6ec;
      padding-bottom: 10px;
      margin-bottom: 10px;
      font-weight: bold;
    }
  }
}
</style>
