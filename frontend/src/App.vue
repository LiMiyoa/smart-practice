<template>
  <router-view />
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { onMounted } from 'vue'

onMounted(() => {
  const store = useUserStore()
  store.checkLogin()
})
</script>