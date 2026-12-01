package com.neusoft.dao.impl;

import com.neusoft.common.Common;
import com.neusoft.dao.IBedDao;
import com.neusoft.entity.Bed;
import com.neusoft.entity.BedDetails;
import com.neusoft.entity.BedStatistics;
import com.neusoft.entity.Room;
import com.neusoft.util.JDBCUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class IBedDaoImpl implements IBedDao {

    // 房间
    @Override
    public List<Integer> getAllRoomNos() {
        List<Integer> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT room_no FROM room ORDER BY room_no";
            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(rs.getInt("room_no"));
            }
            if (list.isEmpty()) {
                JDBCUtil.close();
                JDBCUtil.initConnection();
                JDBCUtil.initPreparedStatement("SELECT DISTINCT room_no FROM bed ORDER BY room_no");
                JDBCUtil.executeQuery(null);
                ResultSet rs2 = JDBCUtil.getResultSet();
                while (rs2.next()) {
                    list.add(rs2.getInt("room_no"));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询房间列表失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<String> getAllFloors() {
        List<String> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT DISTINCT room_floor FROM room ORDER BY room_floor";
            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                list.add(rs.getString("room_floor"));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询楼层列表失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<Room> getRoomsByFloor(String floor) {
        List<Room> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();

            String sql = "SELECT r.id, r.room_floor, r.room_no, " + "COUNT(b.id) AS bed_total, " + "SUM(CASE WHEN b.bed_status = ? THEN 1 ELSE 0 END) AS free_cnt, " + "SUM(CASE WHEN b.bed_status = ? THEN 1 ELSE 0 END) AS occupied_cnt, " + "SUM(CASE WHEN b.bed_status = ? THEN 1 ELSE 0 END) AS out_cnt " + "FROM room r LEFT JOIN bed b ON r.room_no = b.room_no ";

            List<Object> params = new ArrayList<>();
            params.add(Common.BED_STATUS_FREE);
            params.add(Common.BED_STATUS_OCCUPIED);
            params.add(Common.BED_STATUS_OUT);

            if (floor != null && !floor.trim().isEmpty()) {
                sql = sql + "WHERE r.room_floor = ? ";
                params.add(floor.trim());
            }
            sql = sql + "GROUP BY r.id, r.room_floor, r.room_no ORDER BY r.room_no";

            JDBCUtil.initPreparedStatement(sql);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            while (rs.next()) {
                Room room = new Room();
                room.setId(rs.getInt("id"));
                room.setRoomFloor(rs.getString("room_floor"));
                room.setRoomNo(rs.getInt("room_no"));
                room.setBedTotal(rs.getInt("bed_total"));
                room.setFreeCount(rs.getInt("free_cnt"));
                room.setOccupiedCount(rs.getInt("occupied_cnt"));
                room.setOutCount(rs.getInt("out_cnt"));
                list.add(room);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("按楼层查询房间列表失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public Room getRoomByNo(Integer roomNo) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM room WHERE room_no = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(roomNo);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            ResultSet rs = JDBCUtil.getResultSet();
            if (rs.next()) {
                Room room = new Room();
                room.setId(rs.getInt("id"));
                room.setRoomFloor(rs.getString("room_floor"));
                room.setRoomNo(rs.getInt("room_no"));
                return room;
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("按房间号查询房间失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    // 床位
    @Override
    public List<Bed> getAvailableBeds(Integer roomNo) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM bed WHERE room_no = ? AND bed_status = ? ORDER BY bed_no";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(roomNo);
            params.add(Common.BED_STATUS_FREE);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            return mapBedList(JDBCUtil.getResultSet());
        } catch (SQLException e) {
            throw new RuntimeException("查询空闲床位失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public List<Bed> getBedsByRoom(Integer roomNo) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM bed WHERE room_no = ? ORDER BY bed_no";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(roomNo);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            return mapBedList(JDBCUtil.getResultSet());
        } catch (SQLException e) {
            throw new RuntimeException("查询房间床位列表失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public Bed getBedById(Integer id) {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT * FROM bed WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(id);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            List<Bed> list = mapBedList(JDBCUtil.getResultSet());
            return list.isEmpty() ? null : list.get(0);
        } catch (SQLException e) {
            throw new RuntimeException("按ID查询床位失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public BedStatistics getBedStatistics() {
        try {
            JDBCUtil.initConnection();
            String sql = "SELECT COUNT(*) AS total, " + "SUM(CASE WHEN bed_status = ? THEN 1 ELSE 0 END) AS free_cnt, " + "SUM(CASE WHEN bed_status = ? THEN 1 ELSE 0 END) AS occupied_cnt, " + "SUM(CASE WHEN bed_status = ? THEN 1 ELSE 0 END) AS out_cnt " + "FROM bed";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(Common.BED_STATUS_FREE);
            params.add(Common.BED_STATUS_OCCUPIED);
            params.add(Common.BED_STATUS_OUT);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);

            ResultSet rs = JDBCUtil.getResultSet();
            if (rs.next()) {
                return new BedStatistics(rs.getInt("total"), rs.getInt("free_cnt"), rs.getInt("occupied_cnt"), rs.getInt("out_cnt"));
            }
            return new BedStatistics();
        } catch (SQLException e) {
            throw new RuntimeException("床位统计失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    // 床位使用详情
    private static final String BED_DETAILS_SELECT = "SELECT bd.*, c.customer_name, b.bed_no, b.room_no, b.bed_status " + "FROM beddetails bd " + "LEFT JOIN customer c ON bd.customer_id = c.id " + "LEFT JOIN bed b ON bd.bed_id = b.id ";

    @Override
    public List<BedDetails> queryBedDetails(String customerName, Date checkinDate, Integer isDeleted) {
        List<BedDetails> list = new ArrayList<>();
        try {
            JDBCUtil.initConnection();

            String sql = BED_DETAILS_SELECT + "WHERE 1 = 1 ";
            List<Object> params = new ArrayList<>();

            if (customerName != null && !customerName.trim().isEmpty()) {
                sql = sql + "AND c.customer_name LIKE ? ";
                params.add("%" + customerName.trim() + "%");
            }
            if (checkinDate != null) {
                sql = sql + "AND bd.start_date = ? ";
                params.add(new java.sql.Date(checkinDate.getTime()));
            }
            if (isDeleted != null) {
                sql = sql + "AND bd.is_deleted = ? ";
                params.add(isDeleted);
            }
            sql = sql + "ORDER BY bd.is_deleted, bd.customer_id, bd.start_date DESC";

            JDBCUtil.initPreparedStatement(sql);
            if (!params.isEmpty()) {
                JDBCUtil.initPreparedSql(params);
            }
            JDBCUtil.executeQuery(null);
            return mapBedDetailsList(JDBCUtil.getResultSet());
        } catch (SQLException e) {
            throw new RuntimeException("查询床位使用详情失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public BedDetails getActiveBedDetailsByCustomer(Integer customerId) {
        try {
            JDBCUtil.initConnection();
            String sql = BED_DETAILS_SELECT + "WHERE bd.customer_id = ? AND bd.is_deleted = ? ORDER BY bd.start_date DESC LIMIT 1";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(customerId);
            params.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(params);
            JDBCUtil.executeQuery(null);
            List<BedDetails> list = mapBedDetailsList(JDBCUtil.getResultSet());
            return list.isEmpty() ? null : list.get(0);
        } catch (SQLException e) {
            throw new RuntimeException("查询客户当前床位详情失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    @Override
    public int updateBedDetailsEndDate(Integer bedDetailsId, Date endDate) {
        try {
            JDBCUtil.initConnection();
            String sql = "UPDATE beddetails SET end_date = ? WHERE id = ?";
            JDBCUtil.initPreparedStatement(sql);
            List<Object> params = new ArrayList<>();
            params.add(endDate == null ? null : new java.sql.Date(endDate.getTime()));
            params.add(bedDetailsId);
            JDBCUtil.initPreparedSql(params);
            return JDBCUtil.executeUpdate(null);
        } catch (Exception e) {
            throw new RuntimeException("修改床位结束时间失败", e);
        } finally {
            JDBCUtil.close();
        }
    }

    // 床位调换
    @Override
    public int exchangeBed(Integer customerId, Integer newBedId) {
        try {
            JDBCUtil.initConnection();
            JDBCUtil.getConnection().setAutoCommit(false);

            JDBCUtil.initPreparedStatement("SELECT bed_id, customer_name, room_no, checkin_date, expiration_date " + "FROM customer WHERE id = ? AND is_deleted = ?");
            List<Object> p1 = new ArrayList<>();
            p1.add(customerId);
            p1.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(p1);
            JDBCUtil.executeQuery(null);
            ResultSet custRs = JDBCUtil.getResultSet();

            if (!custRs.next()) {
                throw new RuntimeException("客户不存在或已退住，无法调换床位");
            }
            int oldBedId = custRs.getInt("bed_id");
            String customerName = custRs.getString("customer_name");
            Date expirationDate = custRs.getDate("expiration_date");
            if (oldBedId == newBedId) {
                throw new RuntimeException("新床位与原床位相同，无需调换");
            }

            // 校验目标床位存在且空闲
            JDBCUtil.initPreparedStatement("SELECT room_no, bed_no, bed_status FROM bed WHERE id = ?");
            List<Object> p2 = new ArrayList<>();
            p2.add(newBedId);
            JDBCUtil.initPreparedSql(p2);
            JDBCUtil.executeQuery(null);
            ResultSet newBedRs = JDBCUtil.getResultSet();

            if (!newBedRs.next()) {
                throw new RuntimeException("目标床位不存在");
            }
            int newRoomNo = newBedRs.getInt("room_no");
            String newBedNo = newBedRs.getString("bed_no");
            int newBedStatus = newBedRs.getInt("bed_status");

            if (newBedStatus != Common.BED_STATUS_FREE) {
                throw new RuntimeException("只能调换到空闲的床位，目标床位当前为：" + statusText(newBedStatus));
            }

            java.sql.Date today = new java.sql.Date(System.currentTimeMillis());

            // 旧床位使用详情改为失效，结束时间为当前日期
            JDBCUtil.initPreparedStatement("UPDATE beddetails SET is_deleted = ?, end_date = ? " + "WHERE customer_id = ? AND is_deleted = ?");
            List<Object> p3 = new ArrayList<>();
            p3.add(Common.HIDDEN);
            p3.add(today);
            p3.add(customerId);
            p3.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(p3);
            JDBCUtil.executeUpdate(null);

            // 新增新床位记录，入住时间为当前日期
            JDBCUtil.initPreparedStatement("INSERT INTO beddetails (start_date, end_date, bed_details, customer_id, bed_id, is_deleted) " + "VALUES (?, ?, ?, ?, ?, ?)");
            List<Object> p4 = new ArrayList<>();
            p4.add(today);
            p4.add(expirationDate);
            p4.add(customerName + " 床位调换至 " + newRoomNo + " 房间 " + newBedNo + " 床");
            p4.add(customerId);
            p4.add(newBedId);
            p4.add(Common.SHOWN);
            JDBCUtil.initPreparedSql(p4);
            JDBCUtil.executeUpdate(null);

            // 旧床位状态改为空闲
            if (oldBedId > 0) {
                JDBCUtil.initPreparedStatement("UPDATE bed SET bed_status = ? WHERE id = ?");
                List<Object> p5 = new ArrayList<>();
                p5.add(Common.BED_STATUS_FREE);
                p5.add(oldBedId);
                JDBCUtil.initPreparedSql(p5);
                JDBCUtil.executeUpdate(null);
            }

            // 新床位状态改为有人
            JDBCUtil.initPreparedStatement("UPDATE bed SET bed_status = ? WHERE id = ? AND bed_status = ?");
            List<Object> p6 = new ArrayList<>();
            p6.add(Common.BED_STATUS_OCCUPIED);
            p6.add(newBedId);
            p6.add(Common.BED_STATUS_FREE);
            JDBCUtil.initPreparedSql(p6);
            int bedRows = JDBCUtil.executeUpdate(null);
            if (bedRows <= 0) {
                throw new RuntimeException("目标床位已被占用，调换失败");
            }

            // 更新客户的房间号床位号 楼号固定
            JDBCUtil.initPreparedStatement("UPDATE customer SET room_no = ?, building_no = ?, bed_id = ?, " + "update_time = NOW() WHERE id = ?");
            List<Object> p7 = new ArrayList<>();
            p7.add(String.valueOf(newRoomNo));
            p7.add(Common.FIXED_BUILDING_NO);
            p7.add(newBedId);
            p7.add(customerId);
            JDBCUtil.initPreparedSql(p7);
            int rows = JDBCUtil.executeUpdate(null);

            JDBCUtil.getConnection().commit();
            return rows;

        } catch (Exception e) {
            try {
                JDBCUtil.getConnection().rollback();
            } catch (SQLException rollbackError) {
                System.out.println("数据库撤销操作失败：" + rollbackError.getMessage());
            }

            throw new RuntimeException("床位调换失败：" + e.getMessage(), e);
        } finally {
            JDBCUtil.close();
        }
    }

    private String statusText(int status) {
        switch (status) {
            case 1:
                return "空闲";
            case 2:
                return "有人";
            case 3:
                return "外出";
            default:
                return "未知(" + status + ")";
        }
    }

    private List<Bed> mapBedList(ResultSet rs) throws SQLException {
        List<Bed> list = new ArrayList<>();
        while (rs.next()) {
            Bed bed = new Bed();
            bed.setId(rs.getInt("id"));
            bed.setRoomNo(rs.getInt("room_no"));
            bed.setBedStatus(rs.getInt("bed_status"));
            bed.setRemarks(rs.getString("remarks"));
            bed.setBedNo(rs.getString("bed_no"));
            list.add(bed);
        }
        return list;
    }

    private List<BedDetails> mapBedDetailsList(ResultSet rs) throws SQLException {
        List<BedDetails> list = new ArrayList<>();
        while (rs.next()) {
            BedDetails bd = new BedDetails();
            bd.setId(rs.getInt("id"));
            bd.setStartDate(rs.getDate("start_date"));
            bd.setEndDate(rs.getDate("end_date"));
            bd.setBedDetails(rs.getString("bed_details"));
            bd.setCustomerId(rs.getString("customer_id") == null ? null : Integer.parseInt(rs.getString("customer_id")));
            bd.setBedId(rs.getString("bed_id") == null ? null : Integer.parseInt(rs.getString("bed_id")));
            bd.setIsDeleted(rs.getString("is_deleted") == null ? null : Integer.parseInt(rs.getString("is_deleted")));
            bd.setCustomerName(rs.getString("customer_name"));
            bd.setBedNo(rs.getString("bed_no"));
            bd.setRoomNo(rs.getString("room_no") == null ? null : Integer.parseInt(rs.getString("room_no")));
            bd.setBedStatus(rs.getString("bed_status") == null ? null : Integer.parseInt(rs.getString("bed_status")));
            list.add(bd);
        }
        return list;
    }

}
