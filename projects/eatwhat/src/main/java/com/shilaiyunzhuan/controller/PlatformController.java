package com.shilaiyunzhuan.controller;

import com.shilaiyunzhuan.common.Api;
import com.shilaiyunzhuan.mapper.CoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class PlatformController {

    private final CoreMapper db;

    private RuntimeException bad(String m) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, m);
    }

    @PostMapping("/auth/register")
    public Api<?> register(@RequestBody Map<String, Object> p) {
        String n = Objects.toString(p.get("username"), "").trim(), pw = Objects.toString(p.get("password"), "");
        if (n.isBlank() || pw.length() < 6)
            throw bad("用户名必填，密码至少6位");
        if (db.userByName(n) != null)
            throw bad("用户名已存在");
        p.put("name", n);
        p.put("password", pw);
        db.register(p);
        return Api.ok("注册成功", db.user(((Number) p.get("id")).longValue()));
    }

    @PostMapping("/auth/login")
    public Api<?> login(@RequestBody Map<String, Object> p) {
        Map<String, Object> u = db.userByName(Objects.toString(p.get("username"), ""));
        if (u == null || !Objects.equals(u.get("password"), p.get("password")))
            throw bad("用户名或密码错误");
        if (((Number) u.get("status")).intValue() != 1)
            throw bad("账号已停用");
        u.remove("password");
        return Api.ok(Map.of("user", u, "token", u.get("id").toString()));
    }

    @GetMapping("/foods")
    public Api<?> foods(@RequestParam(required = false) String keyword, @RequestParam(required = false) String category,
                        @RequestParam(required = false) Double maxPrice) {
        return Api.ok(db.foods(keyword, category, maxPrice));
    }

    @GetMapping("/foods/{id}")
    public Api<?> food(@PathVariable long id) {
        return Api.ok(db.food(id));
    }

    @GetMapping("/shops/{id}")
    public Api<?> shop(@PathVariable long id) {
        Map<String, Object> s = db.shop(id);
        if (s == null)
            throw bad("店铺不存在");
        s.put("foods", db.shopFoods(id));
        return Api.ok(s);
    }

    @GetMapping("/categories")
    public Api<?> categories() {
        return Api.ok(db.categories());
    }

    @PutMapping("/me/profile")
    public Api<?> updateProfile(@RequestHeader("X-User-Id") long u, @RequestBody Map<String, Object> p) {
        String name = Objects.toString(p.get("username"), "").trim();
        String avatar = Objects.toString(p.get("avatar"), "");
        if (name.isBlank())
            throw bad("用户名不能为空");
        if (name.length() > 50)
            throw bad("用户名不能超过50个字符");
        if (avatar.length() > 5_000_000)
            throw bad("头像图片过大，请选择较小的图片");
        if (db.usernameTaken(name, u) > 0)
            throw bad("该用户名已被使用");
        Map<String, Object> q = new HashMap<>();
        q.put("id", u);
        q.put("username", name);
        q.put("avatar", avatar.isBlank() ? null : avatar);
        if (db.updateProfile(q) != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
        return Api.ok("资料已更新", db.user(u));
    }

    @GetMapping("/favorites")
    public Api<?> favorites(@RequestHeader("X-User-Id") long u) {
        return Api.ok(db.favorites(u));
    }

    @PostMapping("/favorites/{foodId}")
    public Api<?> fav(@RequestHeader("X-User-Id") long u, @PathVariable long foodId) {
        db.addFavorite(u, foodId);
        return Api.ok(Map.of("favorited", true));
    }

    @DeleteMapping("/favorites/{foodId}")
    public Api<?> unfav(@RequestHeader("X-User-Id") long u, @PathVariable long foodId) {
        db.delFavorite(u, foodId);
        return Api.ok(Map.of("favorited", false));
    }

    @PostMapping("/checkins")
    @Transactional
    public Api<?> checkin(@RequestHeader("X-User-Id") long u, @RequestBody Map<String, Object> p) {
        long f = ((Number) p.get("foodId")).longValue();
        boolean reward = !db.rewarded(u, f);
        p.put("u", u);
        p.put("f", f);
        p.put("rewarded", reward ? 1 : 0);
        db.checkin(p);
        int earned = reward ? 10 : 0;
        if (reward) {
            db.reward(u);
            Map<String, Object> x = new HashMap<>();
            x.put("u", u);
            x.put("f", f);
            Long ck = db.rewardedId(u, f);
            x.put("check", ck);
            x.put("before", ((Number) db.user(u).get("available_points")).intValue() - 10);
            x.put("after", db.user(u).get("available_points"));
            db.pointIn(x);
        }
        return Api.ok("打卡成功", Map.of("earnedPoints", earned, "rewarded", reward));
    }

    @GetMapping("/ranking")
    public Api<?> ranking(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        return Api.ok(db.ranking(Math.min(size, 100), (Math.max(page, 1) - 1) * Math.min(size, 100)));
    }

    @GetMapping("/me")
    public Api<?> me(@RequestHeader("X-User-Id") long u) {
        Map<String, Object> x = new HashMap<>(db.user(u));
        x.put("rank", db.rank(u));
        return Api.ok(x);
    }

    @GetMapping("/me/checkins")
    public Api<?> mineCheckins(@RequestHeader("X-User-Id") long u) {
        return Api.ok(db.checkins(u));
    }

    @PutMapping("/me/checkins/{id}")
    public Api<?> updateMyCheckin(@RequestHeader("X-User-Id") long u, @PathVariable long id,
                                  @RequestBody Map<String, Object> p) {
        String image = Objects.toString(p.get("image"), "");
        String content = Objects.toString(p.get("content"), "");
        if (image.length() > 5_000_000)
            throw bad("打卡照片过大，请选择较小的图片");
        if (content.length() > 500)
            throw bad("体验感受不能超过500个字符");
        Map<String, Object> q = new HashMap<>();
        q.put("id", id);
        q.put("u", u);
        q.put("image", image.isBlank() ? null : image);
        q.put("content", content);
        if (db.updateCheckin(q) != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "打卡记录不存在");
        return Api.ok("打卡记录已更新", db.checkins(u));
    }

    @DeleteMapping("/me/checkins/{id}")
    public Api<?> deleteMyCheckin(@RequestHeader("X-User-Id") long u, @PathVariable long id) {
        if (db.deleteCheckin(id, u) != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "打卡记录不存在");
        return Api.ok("打卡记录已删除", db.checkins(u));
    }

    @GetMapping("/me/points")
    public Api<?> minePoints(@RequestHeader("X-User-Id") long u) {
        return Api.ok(db.pointRecords(u));
    }

    @GetMapping("/gifts")
    public Api<?> gifts() {
        return Api.ok(db.gifts());
    }

    @PostMapping("/gifts/{id}/exchange")
    @Transactional
    public Api<?> exchange(@RequestHeader("X-User-Id") long u, @PathVariable long id) {
        Map<String, Object> g = db.gift(id);
        if (g == null || ((Number) g.get("onSale")).intValue() != 1)
            throw bad("礼品暂不可兑换");
        int cost = ((Number) g.get("points")).intValue();
        Map<String, Object> me = db.user(u);
        int before = ((Number) me.get("available_points")).intValue();
        if (before < cost)
            throw bad("可用积分不足");
        if (db.stock(id) != 1)
            throw bad("礼品库存不足");
        if (db.deduct(u, cost) != 1)
            throw bad("可用积分不足");
        Map<String, Object> p = new HashMap<>();
        p.put("u", u);
        p.put("g", id);
        p.put("p", cost);
        db.exchange(p);
        Map<String, Object> r = new HashMap<>();
        r.put("u", u);
        r.put("p", cost);
        r.put("before", before);
        r.put("after", before - cost);
        r.put("exchange", p.get("id"));
        db.pointOut(r);
        return Api.ok("兑换成功", Map.of("exchangeId", p.get("id"), "status", 0, "contact", "175XXXX3637"));
    }

    @GetMapping("/me/exchanges")
    public Api<?> mineExchanges(@RequestHeader("X-User-Id") long u) {
        return Api.ok(db.exchanges(u));
    }

}