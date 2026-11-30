import { getFriends, getGroups, addFriend } from '@/api/user'


const state = {
    friends: [],
    groups: []
}

const mutations = {
    SET_FRIENDS: (state, friends) => {
      state.friends = friends
    },
    SET_GROUPS: (state, groups) => {
      state.groups = groups
    }
  }

const actions = {
    getFriends({ commit }) {
      return new Promise((resolve, reject) => {
        getFriends().then(response => {
          const { data } = response
          commit('SET_FRIENDS', data)
          resolve()
        }).catch(error => {
          reject(error)
        })
      })
    },
  
    addFriends({ commit }, friend) {
      return new Promise((resolve, reject) => {
        addFriend(friend).then(response => {
          const { data } = response
          const currentFriends = state.friends || []
          const updatedFriends = [...currentFriends, data.friend]
          commit('SET_FRIENDS', updatedFriends)
          resolve()
        }).catch(error => {
          reject(error)
        })
      })
    },
  
    getGroups({ commit }) {
      return new Promise((resolve, reject) => {
        getGroups().then(response => {
          const { data } = response
          commit('SET_GROUPS', data)
          resolve()
        }).catch(error => {
          reject(error)
        })
      })
    },
  }


export default {
    namespaced: true,
    state,
    mutations,
    actions
  }
