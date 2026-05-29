import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('@/views/auth/ForgotPassword.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/patient',
    name: 'Patient',
    component: () => import('@/layouts/PatientLayout.vue'),
    meta: { requiresAuth: true, userType: 1 },
    children: [
      {
        path: '',
        redirect: '/patient/home'
      },
      {
        path: 'home',
        name: 'PatientHome',
        component: () => import('@/views/patient/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'departments',
        name: 'DepartmentList',
        component: () => import('@/views/patient/DepartmentList.vue'),
        meta: { title: '选择科室' }
      },
      {
        path: 'doctors',
        name: 'DoctorList',
        component: () => import('@/views/patient/DoctorList.vue'),
        meta: { title: '选择医生' }
      },
      {
        path: 'appointment',
        name: 'Appointment',
        component: () => import('@/views/patient/Appointment.vue'),
        meta: { title: '预约挂号' }
      },
      {
        path: 'my-appointments',
        name: 'MyAppointments',
        component: () => import('@/views/patient/MyAppointments.vue'),
        meta: { title: '我的预约' }
      },
      {
        path: 'profile',
        name: 'PatientProfile',
        component: () => import('@/views/patient/Profile.vue'),
        meta: { title: '个人信息' }
      },
      {
        path: 'notifications',
        name: 'NotificationList',
        component: () => import('@/views/patient/NotificationList.vue'),
        meta: { title: '消息通知' }
      },
      {
        path: 'health-articles',
        name: 'HealthArticleList',
        component: () => import('@/views/patient/HealthArticleList.vue'),
        meta: { title: '健康资讯' }
      },
      {
        path: 'health-articles/:id',
        name: 'HealthArticleDetail',
        component: () => import('@/views/patient/HealthArticleDetail.vue'),
        meta: { title: '文章详情' }
      },
      {
        path: 'my-medical-records',
        name: 'PatientMyMedicalRecords',
        component: () => import('@/views/patient/MyMedicalRecords.vue'),
        meta: { title: '我的病历' }
      },
      {
        path: 'my-prescriptions',
        name: 'PatientMyPrescriptions',
        component: () => import('@/views/patient/MyPrescriptions.vue'),
        meta: { title: '我的处方' }
      },
      {
        path: 'my-examinations',
        name: 'PatientMyExaminations',
        component: () => import('@/views/patient/MyExaminations.vue'),
        meta: { title: '我的检查' }
      },
      {
        path: 'ai-chat',
        name: 'PatientAiChat',
        component: () => import('@/views/patient/AiChat.vue'),
        meta: { title: 'AI健康助手' }
      },
      {
        path: 'messages',
        name: 'PatientMessages',
        component: () => import('@/views/patient/MessageList.vue'),
        meta: { title: '我的消息' }
      },
      {
        path: 'lectures',
        name: 'LectureList',
        component: () => import('@/views/patient/LectureList.vue'),
        meta: { title: '健康讲座' }
      },
      {
        path: 'my-lectures',
        name: 'MyLectures',
        component: () => import('@/views/patient/MyLectures.vue'),
        meta: { title: '我的讲座' }
      },
      {
        path: 'my-isolation-history',
        name: 'MyIsolationHistory',
        component: () => import('@/views/patient/MyIsolationHistory.vue'),
        meta: { title: '住院历史' }
      },
      {
        path: 'payment/result',
        name: 'PaymentResult',
        component: () => import('@/views/patient/PaymentResult.vue'),
        meta: { title: '支付结果' }
      }
    ]
  },
  {
    path: '/doctor',
    name: 'Doctor',
    component: () => import('@/layouts/DoctorLayout.vue'),
    meta: { requiresAuth: true, userType: 2 },
    children: [
      {
        path: '',
        redirect: '/doctor/workbench'
      },
      {
        path: 'workbench',
        name: 'DoctorWorkbench',
        component: () => import('@/views/doctor/Workbench.vue'),
        meta: { title: '工作台' }
      },
      {
        path: 'schedule',
        name: 'DoctorSchedule',
        component: () => import('@/views/doctor/Schedule.vue'),
        meta: { title: '排班管理' }
      },
      {
        path: 'appointments',
        name: 'DoctorAppointments',
        component: () => import('@/views/doctor/Appointments.vue'),
        meta: { title: '预约列表' }
      },
      {
        path: 'consultation',
        name: 'DoctorConsultation',
        component: () => import('@/views/doctor/Consultation.vue'),
        meta: { title: '接诊' }
      },
      {
        path: 'medical-records',
        name: 'DoctorMedicalRecords',
        component: () => import('@/views/doctor/MedicalRecords.vue'),
        meta: { title: '病历管理' }
      },
      {
        path: 'prescriptions',
        name: 'DoctorPrescriptions',
        component: () => import('@/views/doctor/Prescriptions.vue'),
        meta: { title: '处方管理' }
      },
      {
        path: 'examinations',
        name: 'DoctorExaminations',
        component: () => import('@/views/doctor/Examinations.vue'),
        meta: { title: '检查管理' }
      },
      {
        path: 'profile',
        name: 'DoctorProfile',
        component: () => import('@/views/doctor/Profile.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'ai-chat',
        name: 'DoctorAiChat',
        component: () => import('@/views/doctor/AiChat.vue'),
        meta: { title: 'AI诊疗助手' }
      },
      {
        path: 'messages',
        name: 'DoctorMessages',
        component: () => import('@/views/doctor/MessageList.vue'),
        meta: { title: '我的消息' }
      },
      {
        path: 'isolation-records',
        name: 'DoctorIsolationRecords',
        component: () => import('@/views/doctor/IsolationRecords.vue'),
        meta: { title: '住院记录管理' }
      }
    ]
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, userType: 3 },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('@/views/admin/Profile.vue'),
        meta: { title: '个人中心' }
      }
      // 其他子路由将通过动态路由添加
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue')
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const token = userStore.token
  const userType = userStore.userInfo.userType

  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 校医院管理系统`
  } else {
    document.title = '校医院管理系统'
  }

  // 如果路由需要认证
  if (to.meta.requiresAuth) {
    if (!token) {
      // 未登录，跳转到登录页
      ElMessage.warning('请先登录')
      next('/login')
    } else if (to.meta.userType && to.meta.userType !== userType) {
      // 用户类型不匹配
      ElMessage.error('无权访问该页面')
      next(false)
    } else {
      // 如果是管理员且路由未加载，先加载动态路由
      if (userType === 3 && !userStore.routesLoaded && to.path.startsWith('/admin')) {
        try {
          await userStore.loadUserMenu()
          // 路由加载完成后，重新导航到目标路由
          next({ ...to, replace: true })
        } catch (error) {
          console.error('加载菜单失败:', error)
          ElMessage.error('加载菜单失败，请重新登录')
          next('/login')
        }
      } else {
        next()
      }
    }
  } else {
    // 如果已登录，访问登录页时跳转到对应的首页
    if (token && (to.path === '/login' || to.path === '/register')) {
      if (userType === 1) {
        next('/patient')
      } else if (userType === 2) {
        next('/doctor')
      } else if (userType === 3) {
        next('/admin')
      } else {
        next()
      }
    } else {
      next()
    }
  }
})

export default router
