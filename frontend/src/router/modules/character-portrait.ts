/**
 * 人物画像模块路由
 */
import type { RouteRecordRaw } from 'vue-router'

const characterPortraitRoutes: RouteRecordRaw = {
  path: '/character-portrait',
  name: 'CharacterPortrait',
  redirect: '/character-portrait/create',
  children: [
    {
      path: 'create',
      name: 'PersonCreate',
      component: () => import('@/views/character-portrait/PersonCreateView.vue'),
      meta: { title: '创建人物画像' }
    },
    {
      path: 'detail/:id',
      name: 'PersonDetail',
      component: () => import('@/views/character-portrait/PersonDetailView.vue'),
      meta: { title: '人物画像详情' }
    },
    {
      path: 'analysis/:personId',
      name: 'AnalysisView',
      component: () => import('@/views/character-portrait/AnalysisView.vue'),
      meta: { title: '个性分析评价' }
    },
    {
      path: 'history',
      name: 'HistoryView',
      component: () => import('@/views/character-portrait/HistoryView.vue'),
      meta: { title: '历史记录' }
    },
    {
      path: 'rules',
      name: 'RuleManage',
      component: () => import('@/views/character-portrait/RuleManageView.vue'),
      meta: { title: '规则管理' }
    }
  ]
}

export default characterPortraitRoutes
