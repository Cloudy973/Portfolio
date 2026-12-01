
package com.neusoft.test;

import com.neusoft.dao.IBedDao;
import com.neusoft.dao.ICustomerDao;
import com.neusoft.dao.impl.IBedDaoImpl;
import com.neusoft.dao.impl.ICustomerDaoImpl;
import com.neusoft.entity.Bed;
import com.neusoft.entity.Customer;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class TestCheckIn {

    public static void main(String[] args) throws ParseException {

        Scanner scanner = new Scanner(System.in);

        // 创建床位 DAO 对象
        IBedDao bedDao = new IBedDaoImpl();

        // 创建入住老人对象
        Customer customer = new Customer();

        //输入老人基本信息
        System.out.println("===== 老人入住登记 =====");

        System.out.print("请输入老人姓名：");
        customer.setCustomerName(scanner.nextLine().trim());

        System.out.print("请输入性别（1=男，2=女）：");
        customer.setCustomerSex(Integer.parseInt(scanner.nextLine().trim()));

        System.out.print("请输入身份证号：");
        customer.setIdcard(scanner.nextLine().trim());

        System.out.print("请输入血型：");
        customer.setBloodType(scanner.nextLine().trim());

        System.out.print("请输入家属姓名：");
        customer.setFamilyMember(scanner.nextLine().trim());

        System.out.print("请输入家属联系电话：");
        customer.setContactTel(scanner.nextLine().trim());

        //输入出生日期
        System.out.print("请输入出生日期（yyyy-MM-dd）：");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateFormat.setLenient(false);
        Date birthday = dateFormat.parse(scanner.nextLine().trim());

        Date today = new Date();
        if (birthday.after(today)) {
            System.out.println("出生日期不能晚于今天！");
            return;
        }

        // 计算年龄
        int age = today.getYear() - birthday.getYear();
        if (today.getMonth() < birthday.getMonth()
                || (today.getMonth() == birthday.getMonth()
                && today.getDate() < birthday.getDate())) {
            age = age - 1;
        }

        customer.setBirthday(birthday);
        customer.setCustomerAge(age);

        System.out.println("计算出的年龄：" + age);

        //输入入住日期
        System.out.print("请输入入住日期（yyyy-MM-dd）：");
        Date checkin = dateFormat.parse(scanner.nextLine().trim());

        // 输入合同到期日期
        System.out.print("请输入合同到期日期（yyyy-MM-dd）：");
        Date expiration = dateFormat.parse(scanner.nextLine().trim());

        // 检查合同日期
        if (expiration.before(checkin)) {
            System.out.println("合同到期日期不能早于入住日期！");
            return;
        }

        customer.setCheckinDate(checkin);

        customer.setExpirationDate(expiration);

        // 选择房间
        List<Integer> roomNos = bedDao.getAllRoomNos();

        if (roomNos == null || roomNos.isEmpty()) {
            System.out.println("当前没有可查询的房间！");
            return;
        }

        System.out.println("===== 房间列表 =====");

        for (Integer roomNo : roomNos) {
            System.out.println("房间号：" + roomNo);
        }

        System.out.print("请输入要入住的房间号：");
        Integer roomNo =
                Integer.parseInt(scanner.nextLine().trim());

        if (!roomNos.contains(roomNo)) {
            System.out.println("房间号不存在！");
            return;
        }

        // 查询该房间的空闲床位
        List<Bed> availableBeds =
                bedDao.getAvailableBeds(roomNo);

        if (availableBeds == null || availableBeds.isEmpty()) {
            System.out.println("该房间没有空闲床位！");
            return;
        }

        System.out.println("===== 空闲床位列表 =====");

        for (Bed bed : availableBeds) {
            System.out.println(
                    "床位编号：" + bed.getBedNo()
                            + "，床位ID：" + bed.getId());
        }

        // 选择床位
        System.out.print("请输入要选择的床位编号：");
        String bedNo = scanner.nextLine().trim();

        Bed selectedBed = null;

        for (Bed bed : availableBeds) {
            if (bed.getBedNo().equals(bedNo)) {
                selectedBed = bed;
                break;
            }
        }

        if (selectedBed == null) {
            System.out.println("床位编号无效，请选择列表中的空闲床位！");
            return;
        }

        // 将入住信息保存到 Customer 对象
        customer.setBuildingNo("606");
        customer.setRoomNo(String.valueOf(roomNo));
        customer.setBedId(selectedBed.getId());


        // 当前时间
        Date now = new Date();
        customer.setCreateTime(now);
        customer.setUpdateTime(now);

        // 创建人和修改人
        // 目前没有登录账号，先使用固定值测试
        customer.setCreateBy(1);
        customer.setUpdateBy(1);

        // 未删除状态


        //将老人信息插入数据库
        // 创建 Customer DAO 对象
        ICustomerDao customerDao = new ICustomerDaoImpl();

        // 调用 insert 方法，将老人信息写入数据库
        int result = customerDao.insert(customer);

        // 根据返回值判断是否插入成功
        if (result > 0) {
            System.out.println("老人入住信息插入数据库成功！");
        } else {
            System.out.println("老人入住信息插入失败！");
        }


        // 显示本次录入结果
        System.out.println();
        System.out.println("===== 入住信息录入完成 =====");
        System.out.println("老人姓名：" + customer.getCustomerName());
        System.out.println("性别：" + customer.getCustomerSex());
        System.out.println("身份证号：" + customer.getIdcard());
        System.out.println("血型：" + customer.getBloodType());
        System.out.println("家属姓名：" + customer.getFamilyMember());
        System.out.println("联系电话：" + customer.getContactTel());
        System.out.println("出生日期：" + customer.getBirthday());
        System.out.println("年龄：" + customer.getCustomerAge());
        System.out.println("入住日期：" + customer.getCheckinDate());
        System.out.println("合同到期日期：" + customer.getExpirationDate());
        System.out.println("楼栋号：" + customer.getBuildingNo());
        System.out.println("房间号：" + customer.getRoomNo());
        System.out.println("床位编号：" + selectedBed.getBedNo());
        System.out.println("床位ID：" + customer.getBedId());

        System.out.println();

        scanner.close();
    }
}
