# 让「局域网外的朋友」访问这个项目

这个项目是「Vue 前端 + Spring Boot 后端 + 本机 MySQL」的组合。原来只能自己电脑访问，原因有三个：

1. 前端默认请求 `http://localhost:8081/api/v1`。朋友浏览器里的 `localhost` 指的是**他自己的电脑**，所以要把接口改成「跟页面同一个域名下的相对路径」。
2. 后端本身就监听所有网卡（`:::8081`），但家里宽带没有公网入口：多数地区没有公网 IPv4，有也被光猫/防火墙挡着，80/443 还被运营商封。
3. 页面和接口要挂在**同一个域名**下，否则浏览器跨域、还要维护两份地址。

第 1、3 点已经在代码里改好了：

| 文件 | 改动 |
| --- | --- |
| `frontend/.../src/api/index.js` | 接口地址默认改成相对路径 `/api/v1`（同源） |
| `frontend/.../vite.config.js` | dev / preview 都把 `/api` 代理到 `http://127.0.0.1:8081`，并监听 `0.0.0.0` |
| `frontend/.../.env.example` | 同步成 `/api/v1` |
| `src/main/resources/application.yml` | 端口、数据库连接支持环境变量覆盖（容器/云服务器要用） |

所以现在只剩「怎么把本机的 4173/8081 暴露到公网」。三种做法：

## 方案对比

| 方案 | 成本 | 耗时 | 地址 | 适合 |
| --- | --- | --- | --- | --- |
| **A. 本机 + Cloudflare 免费隧道** | 0 元 | 5 分钟 | `https://xxx.trycloudflare.com`，**每次重启会变** | 给朋友试用、课程演示（推荐先走这条） |
| **B. 云服务器 + Docker** | 学生机约 50~100 元/年 | 1~2 小时 | 固定 IP 或自己的域名 | 长期给别人用、答辩/上线 |
| C. 路由器端口映射 + DDNS | 0 元 | 30 分钟起 | 运营商给的公网 IP | 有真公网 IPv4 且能改光猫，多数家宽做不到 |

只想「今天让朋友点开就能用」→ 选 A；想「以后一直能用、链接不变」→ 选 B。

---

## 方案 A：本机 + Cloudflare 隧道（最快）

原理：`cloudflared` 在你电脑上开一条到 Cloudflare 的出站连接，Cloudflare 给你一个 `https://xxx.trycloudflare.com`。朋友访问这个域名 → Cloudflare → 你电脑上的预览服务 → 预览服务把 `/api` 转发给 Spring Boot。不需要公网 IP、不用改路由器、不用备案。

### 步骤

1. 确认 MySQL 已启动（Windows 服务里 `MySQL80` 是 Running），并且已经执行过 `schema.sql`（需要演示数据再加 `demo-data.sql`）。

2. **窗口 1**：起后端（用你平时的方式即可，比如 IDEA 里运行 `ShilaiYunzhuanApplication`；命令行则）

   ```powershell
   $env:DB_PASSWORD='你的MySQL密码'
   .\mvnw.cmd spring-boot:run
   ```

   看到 8081 启动、并且浏览器能打开 `http://localhost:8081/api/health` 返回 `{"code":0,...}` 即可。

   > `mvnw.cmd` 第一次运行要联网下载 Maven，下载失败就继续用 IDEA 启动，效果一样。

3. **窗口 2**：一条命令发布

   ```powershell
   .\scripts\share-public.cmd
   ```

   脚本会：检查后端 → `npm run build` → 起预览服务（`0.0.0.0:4173`，`/api` 转发到 8081）→ 首次自动把 `cloudflared.exe` 下载到 `tools\` → 建隧道 → 打印公网地址。

   如果双击 `.cmd` 更习惯就这样用；直接在 PowerShell 里跑 `.ps1` 可能被「禁止运行脚本」拦住，`.cmd` 已经带了 `-ExecutionPolicy Bypass`。

4. 把打印出来的 `https://xxxx.trycloudflare.com` 发给朋友（手机 4G/5G 打开即可验证）。**要发 https 那个地址**，不要发 `http://` 或 `192.168.x.x`。

5. 结束时在窗口 2 按 `Ctrl+C`，脚本会同时关掉预览和隧道。

### 注意

- 你的电脑必须保持开机，两个窗口都不能关；关掉后链接立刻失效。
- 免费快速隧道的域名**每次重启都会变**。想固定链接，用一个自己的域名 + 命名隧道（Cloudflare 免费额度够用）：

  ```powershell
  tools\cloudflared.exe tunnel login
  tools\cloudflared.exe tunnel create eatwhat
  tools\cloudflared.exe tunnel route dns eatwhat eatwhat.你的域名.com
  # 然后固定这样启动（配合 .\scripts\share-public.cmd -NoTunnel 先起着预览服务）
  tools\cloudflared.exe tunnel run --url http://127.0.0.1:4173 eatwhat
  ```

- `trycloudflare.com` 在部分网络下会有点慢或偶发连不上；遇到这种情况换方案 B，或者用 Tailscale/ZeroTier（见文末）。
- 只想先在本机自查页面是否正常（不建隧道）：`.\scripts\share-public.cmd -NoTunnel`，然后访问 `http://127.0.0.1:4173`。

---

## 方案 B：云服务器 + Docker（链接固定，长期可用）

适合「朋友随时能用」「要交作业/答辩演示」的场景。买一台 2 核 2G 的 Linux 云服务器（Ubuntu 22.04 / Debian 12），装好 Docker 和 Docker Compose。

### 1. 代码和构建产物上传

前端要在**能跑 Node 的机器**上构建好（容器里只放 `dist`，更简单）：

```powershell
cd "frontend\eatwhat_食刻校园前端"
npm.cmd run build
```

> 这台机器的 PowerShell 禁止直接跑 `npm`（`npm.ps1` 被拦），所以写 `npm.cmd`。

然后把项目传到服务器（`dist` 一起传，排除依赖目录免得几百 MB）：

```powershell
cd D:\IDEAsave\eatwhat
tar -czf eatwhat.tar.gz --exclude=node_modules --exclude=.maven-cache --exclude=target .
scp eatwhat.tar.gz root@服务器IP:/opt/
```

```bash
# 服务器上
mkdir -p /opt/eatwhat && tar -xzf /opt/eatwhat.tar.gz -C /opt/eatwhat
```

### 2. 在服务器上起容器

```bash
cd /opt/eatwhat
cp deploy/.env.example .env
vi .env                 # 改 MYSQL_ROOT_PASSWORD（顺便改 WEB_PORT，比如 80）
docker compose up -d --build
docker compose ps       # 三个服务都 Up 就对了
```

- `db`：MySQL 8，首次启动自动执行 `schema.sql` + `demo-data.sql`（数据卷 `eatwhat_db-data` 已有数据时不会再执行）。
- `api`：多阶段构建打包 Spring Boot，连 `db:3306`。
- `web`：Nginx 托管 `dist`，把 `/api/` 反向代理给 `api:8081`，并处理 Vue Router 的 history 回落。

### 3. 放行端口

云控制台的**安全组**放行 `WEB_PORT`（用 80 就放行 80）；服务器上如果开了 `ufw` 也要放行：

```bash
ufw allow 80/tcp
```

访问 `http://服务器IP/` 即可。绑定域名就在 Nginx 前面加一层（或用云厂商的反代/证书服务）配 HTTPS。

### 4. 常用命令

```bash
docker compose logs -f api      # 看后端日志
docker compose restart api      # 改完后端代码并重新 build 后重启
docker compose down             # 停（数据在 named volume 里，不会丢）
```

### 5. 改完代码怎么更新

```powershell
# 本机重新构建前端，再传一次 dist，然后在服务器上
docker compose build api && docker compose up -d
```

> 如果服务器拉不到 Maven 依赖，给 `pom.xml` 或 `~/.m2/settings.xml` 换阿里云镜像；也可以在本机 `.\mvnw.cmd -DskipTests package` 出 jar，直接传 `target/*.jar` 用 `java -jar` 跑，容器只留 MySQL + Nginx。

---

## 方案 C：路由器端口映射 + DDNS（一般不建议）

需要家里宽带有**公网 IPv4**（打运营商电话申请，很多地区不给），然后在光猫/路由器把 `8081` 和 `4173` 映射出去，再用 DDNS 解析。国内宽带上行小、80/443 被封、暴露家庭 IP 也有风险，课程项目没必要。

---

## 常见问题

| 现象 | 原因 / 处理 |
| --- | --- |
| 页面打开是白屏 | 端口通了但静态文件不对：确认访问的是 `dist` 产物，Nginx `root` 指向了 `/usr/share/nginx/html` |
| 页面能开，数据一直转圈/报「请求失败」 | 后端没起，或 `/api` 没被代理。方案 A 必须用 `share-public` 脚本（它带 `/api` 代理），单独给 `5173` 开隧道时跨域/地址都是错的 |
| 刷新 `/admin/food` 变 404 | 缺 SPA 回落，用 `deploy/nginx.conf` 里的 `try_files $uri $uri/ /index.html` |
| 图片 404 | 图片在 `public/foods`、`public/gifts`，必须用 `npm run build` 后的 `dist` 部署（别只传 `src`） |
| 后端启动报 `Access denied for user 'root'` | `DB_PASSWORD` 没设置，或和 MySQL 实际密码不一致 |
| 后端启动报 `Communications link failure` | MySQL 没启动；容器里则检查 `DB_URL` 的主机名是不是 `db` |
| 云服务器上只能自己打开，外面打不开 | 安全组/防火墙没放行 `WEB_PORT` |
| 打不开，但本机 `127.0.0.1:4173` 正常 | Windows 防火墙拦了 node.exe / java.exe：第一次启动时弹出的提示要点「允许访问」，或到防火墙里给这两个程序放行专用/公用网络 |
| `trycloudflare.com` 打不开 | 该域名在部分网络被干扰，改用方案 B 或 Tailscale |
| 日志里出现 `429 Tunnelstore request failed`，一直没打印地址 | Cloudflare 对免费快速隧道按出口 IP 限流。脚本会自动重试 3 次；仍失败就**把电脑连手机热点换个 IP** 再跑（最快），或等 30~60 分钟 |
| `scripts\share-public.cmd` 运行后毫无反应 | 检查文件大小是不是 0 字节（被编辑器/杀软清空过）。可以直接绕过它：`powershell -NoProfile -ExecutionPolicy Bypass -File scripts\share-public.ps1` |

## 安全提醒（重要）

- 后端鉴权是「请求头 `X-User-Id` + 数据库里的 `role`」，没有密码校验的会话机制。公网暴露后，任何人都能伪造这个头调用管理接口。**只给朋友演示**时够用；要长期公开，至少把管理端路由和管理接口加上真正的登录态（Session/JWT）。
- 演示账号建议单独注册普通用户，管理员账号只自己用。
- 不要把 MySQL 的 `3306` 暴露到公网。

## 备选：虚拟局域网（不建隧道、不用云服务器）

朋友愿意装一个客户端的话，**Tailscale / ZeroTier** 最稳：

1. 双方装 Tailscale 并登录同一个 tailnet。
2. 你按方案 A 的 `.\scripts\share-public.cmd -NoTunnel` 起服务（会打印局域网地址）。
3. 把 Tailscale 分配给你的 `100.x.x.x` 地址发给朋友：`http://100.x.x.x:4173`。

缺点是需要装客户端，优点是免费、稳定、不用公网 IP。
