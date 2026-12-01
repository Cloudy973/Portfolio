import component from "element-plus/es/components/tree-select/src/tree-select-option.mjs";

export default [
  {
    path: "/",
    redirect: "/login",
  },
  {
    path: "/home",
    component: () => import("@/page/Home.vue"),
    children: [
      {
        path: "",
        redirect: "/home/his",
      },
      {
        path: "his",
        component: () => import("@/page/His.vue"),
      },
      {
        path: "found",
        component: () => import("@/page/Found.vue"),
      },
      {
        path: "shop",
        component: () => import("@/page/Shop.vue"),
      },
      {
        path: "center",
        component: () => import("@/page/Center.vue"),
      },
      {
        path: "appointment",
        component: () => import("@/page/Appointment.vue"),
      },
      {
        path: "hospital",
        component: () => import("@/page/Hospital.vue"),
      },
      {
        path: "setmeal",
        component: () => import("@/page/SetMeal.vue"),
      },
      {
        path: "selectdate",
        component: () => import("@/page/SelectDate.vue"),
      },
      {
        path: "confirmorder",
        component: () => import("@/page/ConfirmOrder.vue"),
      },
      {
        path: "appointmentsuccess",
        component: () => import("@/page/Result.vue"),
        meta: { mode: "success" },
      },
      {
        path: "appointmentcancel",
        component: () => import("@/page/Result.vue"),
        meta: { mode: "cancel" },
      },
      {
        path: "appointmentlist",
        component: () => import("@/page/AppointmentList.vue"),
      },
      {
        path: "reportlist",
        component: () => import("@/page/ReportList.vue"),
      },
      {
        path: "report",
        component: () => import("@/page/Report.vue"),
      },
    ],
  },
  {
    path: "/reg",
    component: () => import("@/page/Reg.vue"),
  },
  {
    path: "/login",
    component: () => import("@/page/Login.vue"),
  },
];
