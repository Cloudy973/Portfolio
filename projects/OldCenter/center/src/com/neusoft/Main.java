package com.neusoft;

import com.neusoft.common.Common;
import com.neusoft.dao.IBackdownDao;
import com.neusoft.dao.ICustomerDao;
import com.neusoft.dao.IOutwardDao;
import com.neusoft.dao.impl.IBackdownDaoImpl;
import com.neusoft.dao.impl.ICustomerDaoImpl;
import com.neusoft.dao.impl.IOutwardDaoImpl;
import com.neusoft.entity.*;
import com.neusoft.service.*;
import com.neusoft.service.impl.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main {

    private static final Scanner SC = new Scanner(System.in);
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("yyyy-MM-dd");

    private static final IUserService userService = new IUserServiceImpl();
    private static final IMenuService menuService = new IMenuServiceImpl();
    private static final IBedService bedService = new IBedServiceImpl();
    private static final INurseService nurseService = new INurseServiceImpl();
    private static final IStewardService stewardService = new IStewardServiceImpl();
    private static final ICustomerService customerService = new ICustomerServiceImpl();
    private static final ICustomerDao customerDao = new ICustomerDaoImpl();
    private static final IBackdownDao backdownDao = new IBackdownDaoImpl();
    private static final IOutwardDao outwardDao = new IOutwardDaoImpl();

    private static User currentUser;

    public static void main(String[] args) {
        title("东软颐养中心管理系统");

        if (!login()) {
            System.out.println("\n登录失败");
            return;
        }

        if (currentUser.isAdmin()) {
            adminLoop();
        } else {
            stewardLoop();
        }

        System.out.println("\n感谢使用东软颐养中心管理系统，再见！");
    }

    private static boolean login() {
        System.out.println("\n========== 用户登录 ==========");
        String username = readLine("登录账号：");
        String password = readLine("登录密码：");

        User user = userService.login(username, password);
        if (user != null) {
            currentUser = user;
            System.out.println("\n登录成功，欢迎 " + user.getNickname());
            System.out.println("当前角色：" + user.getRoleName());
            return true;
        }

        System.out.println("登录失败");
        return false;
    }

    private static void printMenu(Integer roleId) {
        System.out.println("\n============================================================");
        System.out.println("  东软颐养中心  |  " + currentUser.getNickname() + "（" + currentUser.getRoleName() + "）");
        System.out.println("============================================================");

        List<Menu> tree = menuService.getMenuTreeByRole(roleId);
        if (tree.isEmpty()) {
            System.out.println("  菜单加载失败");
            return;
        }
        for (Menu root : tree) {
            System.out.println("\n【" + root.getTitle() + "】");
            for (Menu child : root.getChildren()) {
                System.out.println("  " + child.getMenusIndex() + ". " + child.getTitle());
            }
        }
        System.out.println("\n  0. 退出登录");
        System.out.println("============================================================");
    }

    private static void adminLoop() {
        while (true) {
            printMenu(Common.ROLE_ADMIN);
            int choice = readInt("请选择功能编号（0 退出）：");
            try {
                switch (choice) {
                    case 0:
                        return;
                    case 10:
                        adminCustomerList();
                        break;
                    case 11:
                        adminCheckIn();
                        break;
                    case 12:
                        adminBackdown();
                        break;
                    case 13:
                        adminOutward();
                        break;
                    case 14:
                        adminDeleteCustomer();
                        break;
                    case 15:
                        adminUpdateCustomer();
                        break;
                    case 21:
                        adminBedSketch();
                        break;
                    case 22:
                        adminBedManage();
                        break;
                    case 31:
                        adminNurseLevel();
                        break;
                    case 32:
                        adminNurseContent();
                        break;
                    case 33:
                        adminCustomerNurseSetting();
                        break;
                    case 34:
                        adminNurseRecord();
                        break;
                    case 41:
                        adminSetServiceTarget();
                        break;
                    case 42:
                        adminServiceFollow();
                        break;
                    case 51:
                        adminUserManage();
                        break;
                    default:
                        System.out.println("无效的功能编号，请重新选择");
                }
            } catch (RuntimeException e) {
                System.out.println("操作失败：" + e.getMessage());
            }
            pause();
        }
    }

    private static void stewardLoop() {
        while (true) {
            printMenu(Common.ROLE_STEWARD);
            int choice = readInt("请选择功能编号（0 退出）：");
            try {
                switch (choice) {
                    case 0:
                        return;
                    case 43:
                        stewardDailyCare();
                        break;
                    case 44:
                        stewardNurseRecord();
                        break;
                    case 61:
                        stewardSubmitBackdown();
                        break;
                    case 62:
                        stewardQueryBackdown();
                        break;
                    case 63:
                        stewardSubmitOutward();
                        break;
                    case 64:
                        stewardQueryOutward();
                        break;
                    case 65:
                        stewardRegisterReturn();
                        break;
                    default:
                        System.out.println("无效的功能编号，请重新选择");
                }
            } catch (RuntimeException e) {
                System.out.println("操作失败：" + e.getMessage());
            }
            pause();
        }
    }

    // 客户管理
    private static void adminCustomerList() {
        title("客户信息列表");
        String name = readLineAllowEmpty("客户姓名（模糊，可直接回车跳过）：");
        System.out.println("老人类型：回车-自理老人（默认）  1-自理老人  2-护理老人  0-全部");
        String typeStr = readLineAllowEmpty("老人类型：");
        Integer elderType;
        if (typeStr.isEmpty() || "1".equals(typeStr)) {
            elderType = Common.CUSTOMER_TYPE_SELF_CARE;
        } else if ("2".equals(typeStr)) {
            elderType = Common.CUSTOMER_TYPE_NURSING;
        } else if ("0".equals(typeStr)) {
            elderType = null;
        } else {
            System.out.println("  老人类型无效，按默认「自理老人」处理。");
            elderType = Common.CUSTOMER_TYPE_SELF_CARE;
        }

        List<Customer> list = nurseService.queryCustomers(name, elderType);
        if (list.isEmpty()) {
            System.out.println("没有符合条件的客户");
            return;
        }
        printCustomerTable(list);
    }

    private static void adminCheckIn() {
        title("入住登记");
        Customer customer = new Customer();

        customer.setCustomerName(requireNonEmpty("客户姓名："));
        customer.setCustomerSex(readIntInRange("性别（0-男 1-女）：", 0, 1));
        customer.setIdcard(requireNonEmpty("身份证号："));
        customer.setBloodType(requireNonEmpty("血型："));
        customer.setFamilyMember(requireNonEmpty("家属姓名："));
        customer.setContactTel(requireNonEmpty("联系电话："));

        Date birthday = requireDate("出生日期（yyyy-MM-dd）：");
        customer.setBirthday(birthday);
        customer.setCustomerAge(calcAge(birthday));
        System.out.println("  已自动计算年龄：" + customer.getCustomerAge() + " 岁");

        Date checkin = requireDate("入住时间（yyyy-MM-dd）：");
        Date expiration = requireDate("合同到期时间（yyyy-MM-dd）：");
        if (expiration.before(checkin)) {
            System.out.println("合同到期时间不能小于入住时间，登记终止");
            return;
        }
        customer.setCheckinDate(checkin);
        customer.setExpirationDate(expiration);

        List<String> floors = bedService.getAllFloors();
        if (floors.isEmpty()) {
            System.out.println("没有楼层信息");
            return;
        }
        System.out.println("\n--- 可选房间（按楼层分组）---");
        boolean any = false;
        for (String floor : floors) {
            List<Room> rooms = bedService.getRoomsByFloor(floor);
            if (!rooms.isEmpty()) {
                String roomSummary = "  楼层 " + floor + "：";
                for (Room room : rooms) {
                    roomSummary = roomSummary + room.getRoomNo() + "(空" + room.getFreeCount() + ") ";
                }
                System.out.println(roomSummary);
                any = true;
            }
        }
        if (!any) {
            System.out.println("  没有可用房间信息。");
            return;
        }

        Integer roomNo = readInt("请选择房间号：");
        List<Bed> beds = bedService.getAvailableBeds(roomNo);
        if (beds.isEmpty()) {
            System.out.println(roomNo + " 房间没有空闲床位");
            return;
        }
        System.out.println("--- " + roomNo + " 房间的空闲床位 ---");
        for (Bed b : beds) {
            System.out.println("  床位ID=" + b.getId() + "  编号=" + b.getBedNo());
        }
        String bedInput = readLine("请选择床位（输入床位ID）：");
        Bed selectedBed = null;
        try {
            int bedIdNum = Integer.parseInt(bedInput.trim());
            for (Bed b : beds) {
                if (b.getId().equals(bedIdNum)) {
                    selectedBed = b;
                    break;
                }
            }
        } catch (NumberFormatException ignored) {
        }
        if (selectedBed == null) {
            System.out.println("所选床位不在空闲列表中");
            return;
        }

        customer.setBedId(selectedBed.getId());
        customer.setRoomNo(String.valueOf(roomNo));
        customer.setBuildingNo(Common.FIXED_BUILDING_NO);
        customer.setCreateTime(new Date());
        customer.setUpdateTime(new Date());
        customer.setCreateBy(currentUser.getId());
        customer.setUpdateBy(currentUser.getId());

        int newId = customerDao.insertAndGetId(customer);
        if (newId > 0) {
            System.out.println("入住登记成功！新客户ID = " + newId);
            System.out.println("（床位状态已置为「有人」，并已写入床位使用详情）");
        } else {
            System.out.println("入住登记失败");
        }
    }

    private static void adminDeleteCustomer() {
        title("删除客户（逻辑删除）");
        List<Customer> list = nurseService.queryCustomers(null, null);
        if (list.isEmpty()) {
            System.out.println("没有在住客户");
            return;
        }
        printCustomerTable(list);
        Integer id = readInt("请输入要删除的客户ID（0 取消）：");
        if (id == 0) {
            return;
        }
        int rows = customerService.deleteCustomer(id);
        System.out.println(rows > 0 ? "删除成功" : "删除失败");
    }

    private static void adminUpdateCustomer() {
        title("修改客户信息");
        List<Customer> list = nurseService.queryCustomers(null, null);
        if (list.isEmpty()) {
            System.out.println("没有在住客户");
            return;
        }
        printCustomerTable(list);
        Integer id = readInt("请输入要修改的客户ID（0 取消）：");
        if (id == 0) {
            return;
        }
        Customer target = null;
        for (Customer c : list) {
            if (c.getId().equals(id)) {
                target = c;
                break;
            }
        }
        if (target == null) {
            System.out.println("未找到该客户");
            return;
        }

        System.out.println("当前合同到期时间：" + fmt(target.getExpirationDate()));
        Date newExpiration = readDateAllowEmpty("新的合同到期时间（yyyy-MM-dd，回车保持不变）：");
        if (newExpiration != null) {
            if (target.getCheckinDate() != null && newExpiration.before(target.getCheckinDate())) {
                System.out.println("合同到期时间不能小于入住时间，修改终止。");
                return;
            }
            target.setExpirationDate(newExpiration);
        }

        String tel = readLineAllowEmpty("新的联系电话（回车保持不变）：");
        if (!tel.isEmpty()) {
            target.setContactTel(tel);
        }
        String family = readLineAllowEmpty("新的家属姓名（回车保持不变）：");
        if (!family.isEmpty()) {
            target.setFamilyMember(family);
        }

        int rows = customerService.updateCustomer(target);
        System.out.println(rows > 0 ? "修改成功" : "修改失败");
        if (newExpiration != null) {
            System.out.println("（合同到期时间已变更，当前生效的床位使用结束时间已同步更新）");
        }
    }

    private static void adminBackdown() {
        title("退住登记（审核）");
        String name = readLineAllowEmpty("客户姓名（模糊，回车跳过）：");
        List<Backdown> list = queryBackdowns(name);
        if (list.isEmpty()) {
            System.out.println("没有符合条件的退住登记记录");
            return;
        }
        for (Backdown b : list) {
            System.out.println("  申请ID=" + b.getId() + "  客户=" + safe(b.getCustomerName()) + "  退住类型=" + retreatTypeText(b.getRetreattype()) + "  退住时间=" + fmt(b.getRetreattime()) + "  原因=" + safe(b.getRetreatreason()) + "  审批状态=" + auditText(b.getAuditstatus()));
        }

        Integer id = readInt("请输入要审核的申请ID（0 取消）：");
        if (id == 0) {
            return;
        }
        System.out.println("审核结果：1-通过  2-不通过");
        Integer status = readIntInRange("请选择：", 1, 2);

        int rows = backdownDao.auditBackdown(id, status, currentUser.getNickname());
        System.out.println(rows > 0 ? "审核完成" : "审核失败");
        System.out.println("正常退住/死亡退住且审核通过，客户床位已置为「空闲」");
    }

    private static void adminOutward() {
        title("外出登记（审核）");
        String name = readLineAllowEmpty("客户姓名（模糊，回车跳过）：");
        List<Outward> list = queryOutwards(name);
        if (list.isEmpty()) {
            System.out.println("没有符合条件的外出登记记录");
            return;
        }
        for (Outward o : list) {
            System.out.println("  申请ID=" + o.getId() + "  客户=" + safe(o.getCustomerName()) + "  外出事由=" + safe(o.getOutgoingreason()) + "  外出时间=" + fmt(o.getOutgoingtime()) + "  预计回院=" + fmt(o.getExpectedreturntime()) + "  实际回院=" + fmt(o.getActualreturntime()) + "  审批状态=" + auditText(o.getAuditstatus()));
        }

        Integer id = readInt("请输入要审核的申请ID（0 取消）：");
        if (id == 0) {
            return;
        }
        System.out.println("审核结果：1-通过  2-不通过");
        Integer status = readIntInRange("请选择：", 1, 2);

        int rows = outwardDao.auditOutward(id, status, currentUser.getNickname());
        System.out.println(rows > 0 ? "审核完成" : "审核失败");
        System.out.println("审核通过时，客户当前床位状态已置为「外出」");
    }

    // 床位管理
    private static void adminBedSketch() {
        title("床位示意图");
        BedStatistics s = bedService.getBedStatistics();
        System.out.println("  总床位数：" + s.getTotal());
        System.out.println("  空闲：" + s.getFreeCount());
        System.out.println("  有人：" + s.getOccupiedCount());
        System.out.println("  外出：" + s.getOutCount());

        List<String> floors = bedService.getAllFloors();
        if (floors.isEmpty()) {
            return;
        }
        String floor = readLineAllowEmpty("请输入要查看的楼层（回车默认第一层 " + floors.get(0) + "）：");
        if (floor.isEmpty()) {
            floor = floors.get(0);
        }
        List<Room> rooms = bedService.getRoomsByFloor(floor);
        if (rooms.isEmpty()) {
            System.out.println("楼层「" + floor + "」下没有房间信息");
            return;
        }
        for (Room room : rooms) {
            System.out.println("\n  ── " + room.getRoomNo() + " 房间（总" + room.getBedTotal() + "：空" + room.getFreeCount() + " 有" + room.getOccupiedCount() + " 外" + room.getOutCount() + "）");
            List<Bed> beds = bedService.getBedsByRoom(room.getRoomNo());
            for (Bed b : beds) {
                System.out.println("     床 " + b.getBedNo() + "  [" + b.getBedStatusText() + "]");
            }
        }
    }

    private static void adminBedManage() {
        title("床位管理");
        System.out.println("  1. 查询床位使用详情");
        System.out.println("  2. 修改床位使用结束时间");
        System.out.println("  3. 床位调换");
        int op = readInt("请选择操作（0 返回）：");

        if (op == 1) {
            String name = readLineAllowEmpty("客户姓名（模糊，回车跳过）：");
            Date checkinDate = readDateAllowEmpty("入住日期（yyyy-MM-dd，回车跳过）：");
            System.out.println("使用状态：0-正在使用  1-使用历史  回车-默认正在使用");
            String stateStr = readLineAllowEmpty("使用状态：");
            Integer state = stateStr.isEmpty() ? null : parseIntOrNull(stateStr);
            List<BedDetails> list = bedService.queryBedDetails(name, checkinDate, state);
            if (list.isEmpty()) {
                System.out.println("没有符合条件的床位使用详情");
                return;
            }
            for (BedDetails bd : list) {
                System.out.println("  详情ID=" + bd.getId() + "  客户=" + safe(bd.getCustomerName()) + "  房间=" + bd.getRoomNo() + "  床位=" + safe(bd.getBedNo()) + "  起=" + fmt(bd.getStartDate()) + "  止=" + fmt(bd.getEndDate()) + "  [" + bd.getUsageStateText() + "]");
            }
        } else if (op == 2) {
            Integer id = readInt("请输入要修改的床位使用详情ID：");
            Date end = requireDate("新的结束时间（yyyy-MM-dd）：");
            int rows = bedService.updateBedDetailsEndDate(id, end);
            System.out.println(rows > 0 ? "修改成功" : "修改失败");
        } else if (op == 3) {
            List<Customer> list = nurseService.queryCustomers(null, null);
            if (list.isEmpty()) {
                System.out.println("没有在住客户");
                return;
            }
            printCustomerTable(list);
            Integer customerId = readInt("请输入要调换床位的客户ID（0 取消）：");
            if (customerId == 0) {
                return;
            }
            List<String> floors = bedService.getAllFloors();
            if (floors.isEmpty()) {
                return;
            }
            System.out.println("--- 可选空闲床位（仅显示空闲）---");
            for (String floor : floors) {
                List<Room> rooms = bedService.getRoomsByFloor(floor);
                for (Room room : rooms) {
                    List<Bed> beds = bedService.getAvailableBeds(room.getRoomNo());
                    for (Bed b : beds) {
                        System.out.println("  床位ID=" + b.getId() + "  楼层=" + floor + "  房间=" + b.getRoomNo() + "  编号=" + b.getBedNo());
                    }
                }
            }
            Integer bedId = readInt("请选择目标床位ID（0 取消）：");
            if (bedId == 0) {
                return;
            }
            if (!confirm("床位调换只能当天办理，确认执行？")) {
                System.out.println("已取消。");
                return;
            }
            bedService.exchangeBed(customerId, bedId);
            System.out.println("床位调换成功");
        }
    }

    // 护理管理
    private static void adminNurseLevel() {
        title("护理级别");
        System.out.println("  1. 查询护理级别");
        System.out.println("  2. 新增护理级别");
        System.out.println("  3. 修改护理级别状态");
        System.out.println("  4. 护理项目配置");
        int op = readInt("请选择操作（0 返回）：");

        if (op == 1) {
            System.out.println("状态：1-启用  2-停用  回车-默认启用");
            String s = readLineAllowEmpty("状态：");
            List<NurseLevel> list = nurseService.queryLevels(s.isEmpty() ? null : parseIntOrNull(s));
            if (list.isEmpty()) {
                System.out.println("没有符合条件的护理级别");
                return;
            }
            for (NurseLevel l : list) {
                System.out.println("  级别ID=" + l.getId() + "  名称=" + l.getLevelName() + "  状态=" + (l.getLevelStatus() != null && l.getLevelStatus() == 1 ? "启用" : "停用"));
            }
        } else if (op == 2) {
            String name = requireNonEmpty("护理级别名称：");
            System.out.println("状态：1-启用  2-停用（回车默认启用）");
            String s = readLineAllowEmpty("状态：");
            int rows = nurseService.addLevel(name, s.isEmpty() ? null : parseIntOrNull(s));
            System.out.println(rows > 0 ? "添加成功" : "添加失败");
        } else if (op == 3) {
            Integer id = readInt("请输入护理级别ID：");
            Integer status = readIntInRange("新状态（1-启用 2-停用）：", 1, 2);
            int rows = nurseService.updateLevelStatus(id, status);
            System.out.println(rows > 0 ? "修改成功" : "修改失败");
        } else if (op == 4) {
            Integer levelId = readInt("请输入护理级别ID：");
            List<NurseContent> assigned = nurseService.getAssignedProjects(levelId);
            System.out.println("\n--- 该级别已配置的项目 ---");
            if (assigned.isEmpty()) {
                System.out.println("  暂无");
            } else {
                for (NurseContent c : assigned) {
                    System.out.println("  项目ID=" + c.getId() + "  " + c.getNursingName());
                }
            }
            System.out.println("\n  1. 添加项目到该级别   2. 从该级别移除项目");
            int sub = readInt("请选择（0 返回）：");
            if (sub == 1) {
                List<NurseContent> all = nurseService.getAllEnabledProjects();
                System.out.println("--- 全部启用项目 ---");
                for (NurseContent c : all) {
                    System.out.println("  项目ID=" + c.getId() + "  " + c.getNursingName());
                }
                Integer itemId = readInt("请输入要添加的项目ID：");
                nurseService.addProjectToLevel(levelId, itemId);
                System.out.println("添加成功");
            } else if (sub == 2) {
                Integer itemId = readInt("请输入要移除的项目ID：");
                nurseService.removeProjectFromLevel(levelId, itemId);
                System.out.println("移除成功");
            }
        }
    }

    private static void adminNurseContent() {
        title("护理项目");
        System.out.println("  1. 查询护理项目");
        System.out.println("  2. 新增护理项目");
        System.out.println("  3. 修改护理项目");
        System.out.println("  4. 删除护理项目（逻辑删除）");
        int op = readInt("请选择操作（0 返回）：");

        if (op == 1) {
            System.out.println("状态：1-启用  2-停用  回车-默认启用");
            String s = readLineAllowEmpty("状态：");
            String name = readLineAllowEmpty("项目名称/编号（模糊，回车跳过）：");
            List<NurseContent> list = nurseService.queryContents(s.isEmpty() ? null : parseIntOrNull(s), name.isEmpty() ? null : name);
            if (list.isEmpty()) {
                System.out.println("没有符合条件的护理项目");
                return;
            }
            for (NurseContent c : list) {
                System.out.println("  项目ID=" + c.getId() + "  编号=" + c.getSerialNumber() + "  名称=" + c.getNursingName() + "  价格=" + c.getServicePrice() + "  周期=" + safe(c.getExecutionCycle()) + "  次数=" + safe(c.getExecutionTimes()) + "  状态=" + (c.getStatus() != null && c.getStatus() == 1 ? "启用" : "停用"));
            }
        } else if (op == 2) {
            NurseContent c = new NurseContent();
            c.setSerialNumber(requireNonEmpty("编号："));
            c.setNursingName(requireNonEmpty("名称："));
            c.setServicePrice(requireNonEmpty("价格："));
            c.setExecutionCycle(readLineAllowEmpty("执行周期（如 每天/每周）："));
            c.setExecutionTimes(readLineAllowEmpty("执行次数（如 2次）："));
            c.setMessage(readLineAllowEmpty("描述："));
            System.out.println("状态：1-启用  2-停用（回车默认启用）");
            String s = readLineAllowEmpty("状态：");
            c.setStatus(s.isEmpty() ? Common.STATUS_ENABLED : parseIntOrNull(s));
            int rows = nurseService.addContent(c);
            System.out.println(rows > 0 ? "添加成功" : "添加失败");
        } else if (op == 3) {
            Integer id = readInt("请输入要修改的项目ID：");
            List<NurseContent> list = nurseService.queryContents(null, null);
            NurseContent target = null;
            for (NurseContent c : list) {
                if (c.getId().equals(id)) {
                    target = c;
                    break;
                }
            }
            if (target == null) {
                System.out.println("未找到该项目。");
                return;
            }
            String v = readLineAllowEmpty("新名称（回车不变，当前 " + target.getNursingName() + "）：");
            if (!v.isEmpty()) {
                target.setNursingName(v);
            }
            v = readLineAllowEmpty("新价格（回车不变，当前 " + target.getServicePrice() + "）：");
            if (!v.isEmpty()) {
                target.setServicePrice(v);
            }
            v = readLineAllowEmpty("新状态（1-启用 2-停用，回车不变）：");
            if (!v.isEmpty()) {
                target.setStatus(parseIntOrNull(v));
            }
            int rows = nurseService.updateContent(target);
            System.out.println(rows > 0 ? "修改成功" : "修改失败");
        } else if (op == 4) {
            Integer id = readInt("请输入要删除的项目ID：");
            if (!confirm("删除会同时从各护理级别中剔除该项目，确认？")) {
                System.out.println("已取消。");
                return;
            }
            int rows = nurseService.deleteContent(id);
            System.out.println(rows > 0 ? "删除成功" : "删除失败");
        }
    }

    private static void adminCustomerNurseSetting() {
        title("客户护理设置");
        List<Customer> list = nurseService.queryCustomers(null, null);
        if (list.isEmpty()) {
            System.out.println("没有在住客户");
            return;
        }
        printCustomerTable(list);
        Integer customerId = readInt("请输入客户ID（0 取消）：");
        if (customerId == 0) {
            return;
        }
        Customer target = null;
        for (Customer c : list) {
            if (c.getId().equals(customerId)) {
                target = c;
                break;
            }
        }
        if (target == null) {
            System.out.println("未找到该客户。");
            return;
        }

        System.out.println("当前护理级别：" + (target.getLevelId() == null ? "无" : target.getLevelId()));
        System.out.println("  1. 设置护理级别   2. 移除护理级别");
        int op = readInt("请选择（0 返回）：");

        if (op == 1) {
            List<NurseLevel> levels = nurseService.queryLevels(null);
            if (levels.isEmpty()) {
                System.out.println("没有可用的护理级别");
                return;
            }
            System.out.println("--- 可选护理级别 ---");
            for (NurseLevel l : levels) {
                System.out.println("  级别ID=" + l.getId() + "  " + l.getLevelName());
            }
            Integer levelId = readInt("请选择护理级别ID：");
            List<NurseContent> projects = nurseService.getAssignedProjects(levelId);
            if (projects.isEmpty()) {
                System.out.println("该级别没有配置护理项目");
                return;
            }
            System.out.println("--- 该级别包含的护理项目（将批量添加给客户）---");
            for (NurseContent c : projects) {
                System.out.println("  项目ID=" + c.getId() + "  " + c.getNursingName());
            }
            System.out.println("购买日期将为当前系统时间，数量默认 1，到期日期默认 3 个月后。");
            if (!confirm("确认设置？")) {
                System.out.println("已取消。");
                return;
            }
            nurseService.setCustomerLevel(customerId, levelId, null);
            System.out.println("设置成功");
        } else if (op == 2) {
            if (!confirm("移除会级联移除该客户在当前级别下的全部护理项目，确认？")) {
                System.out.println("已取消。");
                return;
            }
            nurseService.removeCustomerLevel(customerId);
            System.out.println("移除成功");
        }
    }

    private static void adminNurseRecord() {
        title("护理记录");
        List<Customer> list = nurseService.queryCustomers(null, null);
        if (list.isEmpty()) {
            System.out.println("没有在住客户");
            return;
        }
        printCustomerTable(list);
        String name = readLineAllowEmpty("客户姓名（模糊，回车跳过）：");
        Integer id = readInt("客户ID（0 按姓名查询）：");

        List<NurseRecord> list2 = nurseService.queryRecords(id == 0 ? null : id, name.isEmpty() ? null : name);
        if (list2.isEmpty()) {
            System.out.println("该客户暂无护理记录");
            return;
        }
        for (NurseRecord rec : list2) {
            System.out.println("  记录ID=" + rec.getId() + "  客户=" + safe(rec.getCustomerName()) + "  项目=" + safe(rec.getNursingName()) + "  时间=" + fmt(rec.getNursingTime()) + "  数量=" + rec.getNursingCount() + "  护理人=" + safe(rec.getUserName()) + "  内容=" + safe(rec.getNursingContent()));
        }
        Integer recId = readInt("请输入要移除的记录ID（0 取消）：");
        if (recId != 0) {
            int rows = nurseService.deleteRecord(recId);
            System.out.println(rows > 0 ? "移除成功" : "移除失败");
        }
    }

    // 健康管家
    private static void adminSetServiceTarget() {
        title("设置服务对象");
        String stewardName = readLineAllowEmpty("管家姓名（模糊，回车跳过）：");
        List<User> stewards = stewardService.queryStewards(stewardName.isEmpty() ? null : stewardName);
        if (stewards.isEmpty()) {
            System.out.println("没有符合条件的健康管家");
            return;
        }
        System.out.println("--- 健康管家 ---");
        for (User u : stewards) {
            System.out.println("  管家ID=" + u.getId() + "  " + u.getNickname() + "（" + u.getUsername() + "）");
        }
        Integer stewardId = readInt("请选择管家ID（0 取消）：");
        if (stewardId == 0) {
            return;
        }

        List<Customer> served = stewardService.getServedCustomers(stewardId, null);
        System.out.println("\n--- 该管家当前服务的客户 ---");
        if (served.isEmpty()) {
            System.out.println("  暂无");
        } else {
            for (Customer c : served) {
                System.out.println("  客户ID=" + c.getId() + "  " + c.getCustomerName());
            }
        }

        System.out.println("\n  1. 添加服务客户   2. 移除服务客户");
        int op = readInt("请选择（0 返回）：");
        if (op == 1) {
            String name = readLineAllowEmpty("客户姓名（模糊，回车跳过）：");
            List<Customer> noSteward = stewardService.getCustomersWithoutSteward(name.isEmpty() ? null : name);
            if (noSteward.isEmpty()) {
                System.out.println("没有未分配管家的客户");
                return;
            }
            System.out.println("--- 尚未分配管家的客户 ---");
            for (Customer c : noSteward) {
                System.out.println("  客户ID=" + c.getId() + "  " + c.getCustomerName());
            }
            Integer customerId = readInt("请选择要添加的客户ID：");
            stewardService.assignCustomer(stewardId, customerId);
            System.out.println("添加成功");
        } else if (op == 2) {
            Integer customerId = readInt("请输入要移除的客户ID：");
            stewardService.removeCustomer(stewardId, customerId);
            System.out.println("移除成功");
        }
    }

    private static void adminServiceFollow() {
        title("服务关注");
        List<Customer> list = nurseService.queryCustomers(null, null);
        if (list.isEmpty()) {
            System.out.println("没有在住客户");
            return;
        }
        printCustomerTable(list);
        Integer customerId = readInt("请输入客户ID（0 取消）：");
        if (customerId == 0) {
            return;
        }

        while (true) {
            System.out.println("\n--- 服务关注操作（客户ID=" + customerId + "）---");
            System.out.println("  1. 查询已购护理服务（含到期/欠费状态）");
            System.out.println("  2. 续费");
            System.out.println("  3. 移除");
            System.out.println("  4. 购买护理项目");
            System.out.println("  0. 返回");
            int op = readInt("请选择：");

            if (op == 1) {
                String itemName = readLineAllowEmpty("护理项目名称（模糊，回车跳过）：");
                List<CustomerNurseItem> items = stewardService.queryFollowItems(customerId, itemName.isEmpty() ? null : itemName);
                if (items.isEmpty()) {
                    System.out.println("该客户尚未购买任何护理服务");
                } else {
                    System.out.println("--- 已购买的护理服务 ---");
                    for (CustomerNurseItem it : items) {
                        System.out.println("  明细ID=" + it.getId() + "  项目=" + it.getNursingName() + "  剩余数量=" + it.getNurseNumber() + "  购买=" + fmt(it.getBuyTime()) + "  到期=" + fmt(it.getMaturityTime()) + "  状态=" + it.getServiceStatusText());
                    }
                }
            } else if (op == 2) {
                Integer id = readInt("请输入要续费的明细ID（0 取消）：");
                if (id == 0) {
                    continue;
                }
                Integer add = readInt("新增数量：");
                Date maturity = requireDate("新的服务到期时间（yyyy-MM-dd）：");
                int rows = stewardService.renewItem(id, add, maturity);
                System.out.println(rows > 0 ? "续费成功" : "续费失败");
            } else if (op == 3) {
                Integer id = readInt("请输入要移除的明细ID（0 取消）：");
                if (id == 0) {
                    continue;
                }
                if (confirm("移除后客户将不再享有该服务，确认？")) {
                    int rows = stewardService.removeItem(id);
                    System.out.println(rows > 0 ? "移除成功" : "移除失败");
                } else {
                    System.out.println("已取消。");
                }
            } else if (op == 4) {
                String keyword = readLineAllowEmpty("护理项目名称（模糊，回车跳过）：");
                List<NurseContent> all = nurseService.queryContents(Common.STATUS_ENABLED, keyword.isEmpty() ? null : keyword);
                Set<Integer> ownedIds = new HashSet<>();
                List<CustomerNurseItem> owned = stewardService.queryFollowItems(customerId, null);
                for (CustomerNurseItem it : owned) {
                    ownedIds.add(it.getItemId());
                }
                System.out.println("--- 可选护理项目（仅启用、且客户未拥有）---");
                int shown = 0;
                for (NurseContent c : all) {
                    if (ownedIds.contains(c.getId())) {
                        continue;
                    }
                    System.out.println("  项目ID=" + c.getId() + "  " + c.getNursingName() + "  价格=" + c.getServicePrice());
                    shown++;
                }
                if (shown == 0) {
                    System.out.println("  没有符合条件的可购买项目");
                    continue;
                }
                Integer itemId = readInt("请选择要购买的项目ID（0 取消）：");
                if (itemId == 0) {
                    continue;
                }
                String numStr = readLineAllowEmpty("数量（回车默认 1）：");
                Integer num = numStr.isEmpty() ? null : parseIntOrNull(numStr);
                Date maturity = readDateAllowEmpty("服务到期时间（yyyy-MM-dd，回车默认当前日期）：");
                int rows = stewardService.buyItem(customerId, itemId, num, maturity);
                System.out.println(rows > 0 ? "购买成功" : "购买失败");
            } else if (op == 0) {
                return;
            } else {
                System.out.println("无效的选择");
            }
        }
    }

    // 基础数据维护
    private static void adminUserManage() {
        title("用户管理");
        System.out.println("  1. 查询用户与角色   2. 新增用户   3. 修改用户   4. 删除用户   5. 重置密码");
        int op = readInt("请选择操作（0 返回）：");

        if (op == 1) {
            List<Role> roles = menuService.getAllRoles();
            System.out.println("--- 系统角色 ---");
            for (Role r : roles) {
                System.out.println("  角色ID=" + r.getId() + "  " + r.getName());
            }
            String name = readLineAllowEmpty("真实姓名（模糊，回车跳过）：");
            System.out.println("角色：1-系统管理员  2-健康管家  回车-全部");
            String roleStr = readLineAllowEmpty("角色：");
            List<User> users = userService.queryUsers(name.isEmpty() ? null : name, roleStr.isEmpty() ? null : parseIntOrNull(roleStr));
            if (users.isEmpty()) {
                System.out.println("没有符合条件的用户");
                return;
            }
            System.out.println("--- 用户列表 ---");
            for (User u : users) {
                System.out.println("  用户ID=" + u.getId() + "  姓名=" + u.getNickname() + "  账号=" + u.getUsername() + "  性别=" + (u.getSex() != null && u.getSex() == 1 ? "男" : "女") + "  手机=" + safe(u.getPhoneNumber()) + "  角色=" + safe(u.getRoleName()));
            }
        } else if (op == 2) {
            User u = new User();
            u.setNickname(requireNonEmpty("真实姓名："));
            u.setUsername(requireNonEmpty("系统账号："));
            u.setPhoneNumber(requireNonEmpty("手机号码（密码将默认取后 6 位）："));
            u.setSex(readIntInRange("性别（0-女 1-男）：", 0, 1));
            String email = readLineAllowEmpty("邮箱（可空）：");
            u.setEmail(email.isEmpty() ? null : email);
            System.out.println("角色：1-系统管理员  2-健康管家");
            u.setRoleId(readIntInRange("角色：", 1, 2));
            u.setCreateBy(currentUser.getId());
            int newId = userService.addUser(u);
            System.out.println(newId > 0 ? "新增成功，默认密码为手机号后 6 位" : "新增失败");
        } else if (op == 3) {
            Integer id = readInt("请输入要修改的用户ID：");
            User user = new User();
            user.setId(id);
            user.setNickname(requireNonEmpty("新的真实姓名："));
            user.setPhoneNumber(requireNonEmpty("新的手机号码："));
            user.setSex(readIntInRange("性别（0-女 1-男）：", 0, 1));
            String email = readLineAllowEmpty("邮箱（可空）：");
            user.setEmail(email.isEmpty() ? null : email);
            System.out.println("角色：1-系统管理员  2-健康管家");
            user.setRoleId(readIntInRange("角色：", 1, 2));
            int rows = userService.updateUser(user);
            System.out.println(rows > 0 ? "修改成功" : "修改失败");
        } else if (op == 4) {
            Integer id = readInt("请输入要删除的用户ID：");
            int rows = userService.deleteUser(id);
            System.out.println(rows > 0 ? "删除成功" : "删除失败");
        } else if (op == 5) {
            Integer id = readInt("请输入要重置密码的用户ID：");
            int rows = userService.resetPassword(id);
            System.out.println(rows > 0 ? "密码已重置为手机号后 6 位" : "重置失败");
        }
    }

    // 健康管家侧功能
    private static void stewardDailyCare() {
        title("日常护理");
        List<Customer> served = stewardService.getServedCustomers(currentUser.getId(), null);
        if (served.isEmpty()) {
            System.out.println("您当前没有服务的客户");
            return;
        }
        System.out.println("--- 我服务的客户 ---");
        for (Customer c : served) {
            System.out.println("  客户ID=" + c.getId() + "  " + c.getCustomerName());
        }

        Integer customerId = readInt("请选择客户ID（0 取消）：");
        if (customerId == 0) {
            return;
        }
        List<CustomerNurseItem> items = stewardService.queryFollowItems(customerId, null);
        if (items.isEmpty()) {
            System.out.println("该客户尚未购买任何护理服务");
            return;
        }
        System.out.println("--- 该客户的护理项目 ---");
        for (CustomerNurseItem it : items) {
            System.out.println("  项目ID=" + it.getItemId() + "  " + it.getNursingName() + "  剩余=" + it.getNurseNumber() + "  状态=" + it.getServiceStatusText());
        }

        Integer itemId = readInt("请选择要护理的项目ID：");
        Integer count = readInt("本次护理数量：");
        System.out.println("护理时间：回车使用当前时间，或输入 yyyy-MM-dd");
        Date time = readDateAllowEmpty("护理时间：");
        String content = readLineAllowEmpty("护理内容（可空）：");

        NurseRecord rec = new NurseRecord();
        rec.setCustomerId(customerId);
        rec.setItemId(itemId);
        rec.setNursingCount(count);
        rec.setNursingTime(time);
        rec.setNursingContent(content.isEmpty() ? null : content);
        rec.setUserId(currentUser.getId());

        int newId = stewardService.doDailyCare(rec);
        System.out.println(newId > 0 ? "护理记录已生成，护理数量已同步更新" : "录入失败");
    }

    private static void stewardNurseRecord() {
        title("服务对象护理记录");
        List<Customer> served = stewardService.getServedCustomers(currentUser.getId(), null);
        if (served.isEmpty()) {
            System.out.println("您当前没有服务的客户");
            return;
        }
        System.out.println("--- 我服务的客户 ---");
        for (Customer c : served) {
            System.out.println("  客户ID=" + c.getId() + "  " + c.getCustomerName());
        }
        Integer customerId = readInt("请选择客户ID（0 取消）：");
        if (customerId == 0) {
            return;
        }
        List<NurseRecord> list = stewardService.queryRecords(customerId, null);
        if (list.isEmpty()) {
            System.out.println("该客户暂无护理记录");
            return;
        }
        for (NurseRecord rec : list) {
            System.out.println("  记录ID=" + rec.getId() + "  项目=" + safe(rec.getNursingName()) + "  时间=" + fmt(rec.getNursingTime()) + "  数量=" + rec.getNursingCount() + "  护理人=" + safe(rec.getUserName()) + "  内容=" + safe(rec.getNursingContent()));
        }
        Integer recId = readInt("请输入要移除的记录ID（0 取消）：");
        if (recId != 0) {
            int rows = stewardService.deleteRecord(recId);
            System.out.println(rows > 0 ? "移除成功" : "移除失败");
        }
    }

    private static void stewardSubmitOutward() {
        title("外出申请");
        List<Customer> served = stewardService.getServedCustomers(currentUser.getId(), null);
        if (served.isEmpty()) {
            System.out.println("您当前没有服务的客户");
            return;
        }
        System.out.println("--- 我服务的客户 ---");
        for (Customer c : served) {
            System.out.println("  客户ID=" + c.getId() + "  " + c.getCustomerName());
        }
        Integer customerId = readInt("请选择客户ID（0 取消）：");
        if (customerId == 0) {
            return;
        }

        Outward o = new Outward();
        o.setCustomerId(customerId);
        o.setOutgoingreason(requireNonEmpty("外出事由："));
        o.setOutgoingtime(requireDate("外出时间（yyyy-MM-dd）："));
        o.setExpectedreturntime(requireDate("预计回院时间（yyyy-MM-dd）："));
        String escorted = readLineAllowEmpty("陪同人（可空）：");
        o.setEscorted(escorted.isEmpty() ? null : escorted);
        String relation = readLineAllowEmpty("与老人关系（可空）：");
        o.setRelation(relation.isEmpty() ? null : relation);
        String tel = readLineAllowEmpty("陪同人电话（可空）：");
        o.setEscortedtel(tel.isEmpty() ? null : tel);

        int newId = stewardService.submitOutward(o, currentUser.getId());
        System.out.println(newId > 0 ? "外出申请已提交，等待管理员审批" : "提交失败");
    }

    private static void stewardQueryOutward() {
        title("我的客户外出申请列表");
        String name = readLineAllowEmpty("客户姓名（模糊，回车跳过）：");
        List<Outward> list = stewardService.queryOutwards(currentUser.getId(), name.isEmpty() ? null : name);
        if (list.isEmpty()) {
            System.out.println("暂无外出申请记录");
            return;
        }
        for (Outward o : list) {
            System.out.println("  申请ID=" + o.getId() + "  客户=" + safe(o.getCustomerName()) + "  事由=" + safe(o.getOutgoingreason()) + "  外出=" + fmt(o.getOutgoingtime()) + "  预计回院=" + fmt(o.getExpectedreturntime()) + "  实际回院=" + fmt(o.getActualreturntime()) + "  审批=" + auditText(o.getAuditstatus()) + "  审批人=" + safe(o.getAuditperson()));
        }
    }

    private static void stewardRegisterReturn() {
        title("登记回院时间");
        List<Outward> list = stewardService.queryOutwards(currentUser.getId(), null);
        if (list.isEmpty()) {
            System.out.println("暂无外出申请记录");
            return;
        }
        for (Outward o : list) {
            System.out.println("  申请ID=" + o.getId() + "  客户=" + safe(o.getCustomerName()) + "  审批=" + auditText(o.getAuditstatus()) + "  实际回院=" + fmt(o.getActualreturntime()));
        }
        Integer id = readInt("请输入要登记的外出申请ID（0 取消）：");
        if (id == 0) {
            return;
        }
        Date time = requireDate("实际回院时间（yyyy-MM-dd）：");
        stewardService.registerReturn(id, time);
        System.out.println("回院时间登记成功，床位状态已恢复为「有人」");
    }

    private static void stewardSubmitBackdown() {
        title("退住申请");
        List<Customer> served = stewardService.getServedCustomers(currentUser.getId(), null);
        if (served.isEmpty()) {
            System.out.println("您当前没有服务的客户");
            return;
        }
        System.out.println("--- 我服务的客户 ---");
        for (Customer c : served) {
            System.out.println("  客户ID=" + c.getId() + "  " + c.getCustomerName());
        }
        Integer customerId = readInt("请选择客户ID（0 取消）：");
        if (customerId == 0) {
            return;
        }

        Backdown backdown = new Backdown();
        backdown.setCustomerId(customerId);
        System.out.println("退住类型：0-正常退住  1-死亡退住  2-保留床位");
        backdown.setRetreattype(readIntInRange("退住类型：", 0, 2));
        backdown.setRetreattime(requireDate("退住时间（yyyy-MM-dd）："));
        String reason = readLineAllowEmpty("退住原因（可空）：");
        backdown.setRetreatreason(reason.isEmpty() ? null : reason);

        int newId = stewardService.submitBackdown(backdown, currentUser.getId());
        System.out.println(newId > 0 ? "退住申请已提交，等待管理员审批" : "提交失败");
    }

    private static void stewardQueryBackdown() {
        title("我的客户退住申请列表");
        String name = readLineAllowEmpty("客户姓名（模糊，回车跳过）：");
        List<Backdown> list = stewardService.queryBackdowns(currentUser.getId(), name.isEmpty() ? null : name);
        if (list.isEmpty()) {
            System.out.println("暂无退住申请记录");
            return;
        }
        for (Backdown b : list) {
            System.out.println("  申请ID=" + b.getId() + "  客户=" + safe(b.getCustomerName()) + "  类型=" + retreatTypeText(b.getRetreattype()) + "  退住时间=" + fmt(b.getRetreattime()) + "  原因=" + safe(b.getRetreatreason()) + "  审批=" + auditText(b.getAuditstatus()) + "  审批人=" + safe(b.getAuditperson()));
        }
    }

    // 辅助功能
    private static List<Backdown> queryBackdowns(String name) {
        if (name == null || name.trim().isEmpty()) {
            return backdownDao.getAllBackdowns();
        }
        return backdownDao.getBackdownsByCustomerName(name.trim());
    }

    private static List<Outward> queryOutwards(String name) {
        if (name == null || name.trim().isEmpty()) {
            return outwardDao.getAllOutwards();
        }
        return outwardDao.getOutwardsByCustomerName(name.trim());
    }

    private static void printCustomerTable(List<Customer> list) {
        System.out.println("--- 客户列表（共 " + list.size() + " 条）---");
        for (Customer c : list) {
            System.out.println("  客户ID=" + c.getId() + "  姓名=" + safe(c.getCustomerName()) + "  年龄=" + c.getCustomerAge() + "  性别=" + (c.getCustomerSex() != null && c.getCustomerSex() == 1 ? "女" : "男") + "  房间=" + safe(c.getRoomNo()) + "  床位ID=" + c.getBedId() + "  入住=" + fmt(c.getCheckinDate()) + "  到期=" + fmt(c.getExpirationDate()) + "  护理级别=" + (c.getLevelId() == null ? "无" : c.getLevelId()) + "  管家=" + (c.getUserId() == null ? "无" : c.getUserId()));
        }
    }

    private static String auditText(Integer s) {
        if (s == null) {
            return "-";
        }
        switch (s) {
            case 0:
                return "已提交";
            case 1:
                return "通过";
            case 2:
                return "不通过";
            default:
                return "未知(" + s + ")";
        }
    }

    private static String retreatTypeText(Integer s) {
        if (s == null) {
            return "-";
        }
        switch (s) {
            case 0:
                return "正常退住";
            case 1:
                return "死亡退住";
            case 2:
                return "保留床位";
            default:
                return "未知(" + s + ")";
        }
    }

    private static String safe(String s) {
        return s == null ? "-" : s;
    }

    private static String fmt(Date d) {
        return d == null ? "-" : DATE_FMT.format(d);
    }

    private static int calcAge(Date birthday) {
        if (birthday == null) {
            return 0;
        }
        Calendar b = Calendar.getInstance();
        b.setTime(birthday);
        Calendar now = Calendar.getInstance();
        int age = now.get(Calendar.YEAR) - b.get(Calendar.YEAR);
        if (now.get(Calendar.DAY_OF_YEAR) < b.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }
        return Math.max(age, 0);
    }

    private static void title(String t) {
        System.out.println("\n============================================================");
        System.out.println("  " + t);
        System.out.println("============================================================");
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SC.hasNextLine() ? SC.nextLine().trim() : "";
    }

    private static void pause() {
        readLine("按回车键返回菜单...");
    }

    private static String readLineAllowEmpty(String prompt) {
        return readLine(prompt);
    }

    private static String requireNonEmpty(String prompt) {
        while (true) {
            String v = readLine(prompt);
            if (!v.isEmpty()) {
                return v;
            }
            System.out.println("  该项不能为空，请重新输入");
        }
    }

    private static Integer readInt(String prompt) {
        String value = readLine(prompt);
        return Integer.parseInt(value);
    }

    private static Integer readIntInRange(String prompt, int min, int max) {
        while (true) {
            Integer v = readInt(prompt);
            if (v >= min && v <= max) {
                return v;
            }
            System.out.println("  请输入 " + min + " ~ " + max + " 之间的数字。");
        }
    }

    private static Integer parseIntOrNull(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private static Date requireDate(String prompt) {
        while (true) {
            String v = readLine(prompt);
            try {
                return DATE_FMT.parse(v);
            } catch (ParseException e) {
                System.out.println("  日期格式不正确，请按 yyyy-MM-dd 输入");
            }
        }
    }

    private static Date readDateAllowEmpty(String prompt) {
        String v = readLine(prompt);
        if (v.isEmpty()) {
            return null;
        }
        try {
            return DATE_FMT.parse(v);
        } catch (ParseException e) {
            System.out.println("  日期格式不正确，已忽略该项输入");
            return null;
        }
    }

    private static boolean confirm(String prompt) {
        String v = readLine(prompt + "（y/n）：");
        return v.equalsIgnoreCase("y") || v.equalsIgnoreCase("yes");
    }

}