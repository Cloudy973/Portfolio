package com.shilaiyunzhuan.controller;

import com.shilaiyunzhuan.common.Api;
import com.shilaiyunzhuan.mapper.CoreMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping({"/admin", "/v1/admin"})
@RequiredArgsConstructor
public class AdminController {

    private final CoreMapper db;

    @ModelAttribute
    public void requireAdmin(HttpServletRequest request) {
        String raw = request.getHeader("X-User-Id");
        if (raw == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录");
        try {
            Map<String, Object> u = db.user(Long.parseLong(raw));
            if (u == null || !"ADMIN".equals(u.get("role")) || ((Number) u.get("status")).intValue() != 1)
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "需要有效的管理员账号");
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "登录状态无效");
        }
    }

    @GetMapping("/shops")
    public Api<?> shops() {
        return Api.ok(db.adminShops());
    }

    @PostMapping("/shops")
    public Api<?> shopAdd(@RequestBody Map<String, Object> p) {
        db.addShop(p);
        return Api.ok("created", db.adminShops());
    }

    @PutMapping("/shops/{id}")
    public Api<?> shopEdit(@PathVariable long id, @RequestBody Map<String, Object> p) {
        p.put("id", id);
        db.editShop(p);
        return Api.ok(db.adminShops());
    }

    @DeleteMapping("/shops/{id}")
    public Api<?> shopDel(@PathVariable long id) {
        db.deleteShop(id);
        return Api.ok(db.adminShops());
    }

    @GetMapping("/categories")
    public Api<?> categories() {
        return Api.ok(db.adminCategories());
    }

    @PostMapping("/categories")
    public Api<?> catAdd(@RequestBody Map<String, Object> p) {
        db.addCategory(p);
        return Api.ok(db.adminCategories());
    }

    @PutMapping("/categories/{id}")
    public Api<?> catEdit(@PathVariable long id, @RequestBody Map<String, Object> p) {
        p.put("id", id);
        db.editCategory(p);
        return Api.ok(db.adminCategories());
    }

    @DeleteMapping("/categories/{id}")
    public Api<?> catDel(@PathVariable long id) {
        db.deleteCategory(id);
        return Api.ok(db.adminCategories());
    }

    @GetMapping("/foods")
    public Api<?> foods() {
        return Api.ok(db.adminFoods());
    }

    @PostMapping("/foods")
    public Api<?> foodAdd(@RequestBody Map<String, Object> p) {
        db.addFood(p);
        return Api.ok(db.adminFoods());
    }

    @PutMapping("/foods/{id}")
    public Api<?> foodEdit(@PathVariable long id, @RequestBody Map<String, Object> p) {
        p.put("id", id);
        db.editFood(p);
        return Api.ok(db.adminFoods());
    }

    @DeleteMapping("/foods/{id}")
    public Api<?> foodDel(@PathVariable long id) {
        db.deleteFood(id);
        return Api.ok(db.adminFoods());
    }

    @GetMapping("/gifts")
    public Api<?> gifts() {
        return Api.ok(db.adminGifts());
    }

    @PostMapping("/gifts")
    public Api<?> giftAdd(@RequestBody Map<String, Object> p) {
        db.addGift(p);
        return Api.ok(db.adminGifts());
    }

    @PutMapping("/gifts/{id}")
    public Api<?> giftEdit(@PathVariable long id, @RequestBody Map<String, Object> p) {
        p.put("id", id);
        db.editGift(p);
        return Api.ok(db.adminGifts());
    }

    @DeleteMapping("/gifts/{id}")
    public Api<?> giftDel(@PathVariable long id) {
        db.deleteGift(id);
        return Api.ok(db.adminGifts());
    }

    @GetMapping("/users")
    public Api<?> users() {
        return Api.ok(db.adminUsers());
    }

    @PutMapping("/users/{id}/status")
    public Api<?> userStatus(@PathVariable long id, @RequestBody Map<String, Object> p) {
        p.put("id", id);
        db.userStatus(p);
        return Api.ok(db.adminUsers());
    }

    @GetMapping("/exchanges")
    public Api<?> exchanges() {
        return Api.ok(db.adminExchanges());
    }

    @PutMapping("/exchanges/{id}/receive")
    public Api<?> receive(@PathVariable long id) {
        return db.receive(id) == 1 ? Api.ok(db.adminExchanges()) : Api.fail("记录不存在或已领取");
    }

}