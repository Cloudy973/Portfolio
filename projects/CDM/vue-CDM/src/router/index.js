import { createRouter, createWebHistory } from "vue-router";

const routes = [
  {
    path: "/home",
    component: () => import("@/pages/Home.vue"),
    children: [
      {
        path: "person",
        component: () => import("@/pages/Person.vue"),
      },
      {
        path: "work",
        component: () => import("@/pages/Work.vue"),
      },
      {
        path: "ps",
        component: () => import("@/pages/physicalSigns.vue"),
      },
      {
        path: "report",
        component: () => import("@/pages/HealthReport.vue"),
      },
      {
        path: "trend",
        component: () => import("@/pages/HealthTrend.vue"),
      },
      {
        path: "intervention",
        component: () => import("@/pages/Intervention.vue"),
      },
      {
        path: "intervention/followup/new",
        component: () => import("@/pages/FollowupNew.vue"),
      },
      {
        path: "referral",
        component: () => import("@/pages/Referral.vue"),
      },
      {
        path: "dashboard",
        component: () => import("@/pages/Dashboard.vue"),
      },
    ],
  },
  {
    path: "/login",
    component: () => import("@/pages/Login.vue"),
  },
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: routes,
});

export default router;
