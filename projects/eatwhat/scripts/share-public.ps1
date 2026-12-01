<#
.SYNOPSIS
    一键把「食来运转」发布到公网，让不在同一局域网的朋友用浏览器访问。

.DESCRIPTION
    做三件事：
      1) 检查后端 8081 是否在线；
      2) npm run build 打包前端，再用 vite preview 在 0.0.0.0:<Port> 上提供页面（/api 自动转发给后端）；
      3) 用 Cloudflare 免费快速隧道把该端口映射成一个 https://xxx.trycloudflare.com 地址。

    浏览器只请求同一个域名，页面和 /api 接口都走这条隧道，所以不需要公网 IP、不用改路由器。

.PARAMETER Port
    对外提供页面的本地端口，默认 4173。

.PARAMETER BackendPort
    后端端口，默认 8081。

.PARAMETER BackendOrigin
    后端完整地址，例如 http://127.0.0.1:8081；给了它就不用再指定 BackendPort。

.PARAMETER SkipBuild
    跳过 npm run build，直接复用已有的 dist（改了代码请别加这个参数）。

.PARAMETER NoTunnel
    只在本机/局域网起服务，不建公网隧道（用来先自查页面是否正常）。

.EXAMPLE
    .\scripts\share-public.ps1

.EXAMPLE
    .\scripts\share-public.ps1 -SkipBuild -NoTunnel
#>
[CmdletBinding()]
param(
    [int]$Port = 4173,
    [int]$BackendPort = 8081,
    [string]$BackendOrigin = '',
    [switch]$SkipBuild,
    [switch]$NoTunnel
)

$ErrorActionPreference = 'Stop'

# Windows PowerShell 5.1 默认可能用 TLS 1.0/1.1 去下 GitHub 的文件，
# 表现是「基础连接已经关闭」，这里强制 TLS 1.2。
try { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12 } catch { }

$root = Split-Path -Parent $PSScriptRoot
$webDir = Join-Path $root 'frontend\eatwhat_食刻校园前端'
if (-not $BackendOrigin) { $BackendOrigin = "http://127.0.0.1:$BackendPort" }

function Write-Step([string]$Text) { Write-Host "`n==> $Text" -ForegroundColor Cyan }
function Write-Ok([string]$Text) { Write-Host "    $Text" -ForegroundColor Green }
function Write-Note([string]$Text) { Write-Host "    $Text" -ForegroundColor Yellow }

$previewProc = $null
$tunnelProc = $null

try {
    # ---------- 1. 后端自检 ----------
    Write-Step "检查后端 $BackendOrigin/api/health"
    try {
        $null = Invoke-WebRequest "$BackendOrigin/api/health" -UseBasicParsing -TimeoutSec 5
        Write-Ok '后端在线'
    }
    catch {
        Write-Note '后端没起来（接口会返回 502）。用 IDEA 运行 ShilaiYunzhuanApplication，或另开一个窗口执行：'
        Write-Note "  cd `"$root`""
        Write-Note '  $env:DB_PASSWORD=''你的MySQL密码''; .\mvnw.cmd spring-boot:run'
        Write-Note 'MySQL80 服务要处于 Running 状态。'
    }

    # ---------- 2. 构建前端 ----------
    if (-not $SkipBuild) {
        Write-Step '构建前端（npm run build）'
        Push-Location $webDir
        try {
            & npm.cmd run build
            if ($LASTEXITCODE -ne 0) { throw "npm run build 失败，退出码 $LASTEXITCODE" }
        }
        finally { Pop-Location }
        Write-Ok '已生成 dist/'
    }
    elseif (-not (Test-Path (Join-Path $webDir 'dist\index.html'))) {
        throw '找不到 dist/index.html，请不要加 -SkipBuild，让脚本先构建一次。'
    }

    # ---------- 3. 起静态服务（预览 + /api 代理） ----------
    Write-Step "启动页面服务 http://0.0.0.0:$Port （/api -> $BackendOrigin）"
    $viteBin = Join-Path $webDir 'node_modules\vite\bin\vite.js'
    if (-not (Test-Path $viteBin)) { throw "找不到 $viteBin，请先在该目录执行 npm install。" }

    $env:BACKEND_ORIGIN = $BackendOrigin
    $stamp = Get-Date -Format 'HHmmss'
    $previewLog = Join-Path $env:TEMP "eatwhat-preview-$stamp.log"
    $previewProc = Start-Process -FilePath (Get-Command node).Source `
        -ArgumentList @($viteBin, 'preview', '--host', '0.0.0.0', '--port', "$Port", '--strictPort') `
        -WorkingDirectory $webDir -PassThru -WindowStyle Hidden `
        -RedirectStandardOutput $previewLog -RedirectStandardError "$previewLog.err"

    $ready = $false
    for ($i = 0; $i -lt 40; $i++) {
        Start-Sleep -Milliseconds 500
        if ($previewProc.HasExited) { break }
        try {
            $null = Invoke-WebRequest "http://127.0.0.1:$Port/" -UseBasicParsing -TimeoutSec 2
            $ready = $true
            break
        }
        catch { }
    }
    if (-not $ready) {
        if (Test-Path $previewLog) { Get-Content $previewLog -Tail 20 | ForEach-Object { Write-Note $_ } }
        if (Test-Path "$previewLog.err") { Get-Content "$previewLog.err" -Tail 20 | ForEach-Object { Write-Note $_ } }
        throw "页面服务没能在端口 $Port 上启动（端口被占用？换 -Port 参数再试）。"
    }
    Write-Ok '页面服务已就绪'

    # ---------- 4. 起公网隧道 ----------
    if ($NoTunnel) {
        Write-Host "`n本机访问: http://127.0.0.1:$Port" -ForegroundColor Green
        Get-NetIPAddress -AddressFamily IPv4 |
            Where-Object { $_.IPAddress -notlike '127.*' -and $_.IPAddress -notlike '169.254.*' -and $_.PrefixOrigin -ne 'WellKnown' } |
            ForEach-Object { Write-Host "同一局域网: http://$($_.IPAddress):$Port" -ForegroundColor Green }
        Write-Note '按 Ctrl+C 结束。'
        Wait-Process -Id $previewProc.Id
        return
    }

    Write-Step '准备 Cloudflare 隧道（cloudflared）'
    $cloudflared = (Get-Command cloudflared -ErrorAction SilentlyContinue).Source
    if (-not $cloudflared) {
        $cloudflared = Join-Path $root 'tools\cloudflared.exe'
        if (-not (Test-Path $cloudflared)) {
            Write-Note '未检测到 cloudflared，尝试下载到 tools\cloudflared.exe ...'
            $null = New-Item -ItemType Directory -Force -Path (Join-Path $root 'tools')
            $targets = @(
                'https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-windows-amd64.exe',
                'https://gh-proxy.com/https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-windows-amd64.exe',
                'https://ghfast.top/https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-windows-amd64.exe'
            )
            $downloaded = $false
            $hasCurl = [bool](Get-Command curl.exe -ErrorAction SilentlyContinue)
            foreach ($u in $targets) {
                if (Test-Path $cloudflared) { Remove-Item $cloudflared -Force -ErrorAction SilentlyContinue }

                # 优先用系统自带 curl.exe：它走自己的 TLS 栈，
                # 这台机器上 PowerShell 直连 GitHub 会因为「证书吊销列表查询不到」直接断开。
                # curl 的进度和错误都写在 stderr，PS 5.1 在 Stop 模式下会把它当异常，所以临时放宽。
                if ($hasCurl) {
                    $prevEap = $ErrorActionPreference
                    $ErrorActionPreference = 'Continue'
                    try {
                        & curl.exe -fL -s -S --ssl-no-revoke --connect-timeout 20 --max-time 300 -o $cloudflared $u 2>&1 | Out-Null
                        if (-not ((Test-Path $cloudflared) -and (Get-Item $cloudflared).Length -gt 5MB)) {
                            & curl.exe -fL -s -S --connect-timeout 20 --max-time 300 -o $cloudflared $u 2>&1 | Out-Null
                        }
                    }
                    finally { $ErrorActionPreference = $prevEap }
                }
                if ((Test-Path $cloudflared) -and (Get-Item $cloudflared).Length -gt 5MB) {
                    $downloaded = $true
                    break
                }

                # 最后再试一次 PowerShell 自带下载
                try { Invoke-WebRequest -Uri $u -OutFile $cloudflared -UseBasicParsing -TimeoutSec 180 } catch { }
                if ((Test-Path $cloudflared) -and (Get-Item $cloudflared).Length -gt 5MB) {
                    $downloaded = $true
                    break
                }
                Write-Note "下载失败：$u"
            }
            if (-not $downloaded) {
                throw @'
cloudflared 下载失败。请手动下载后放到 tools\cloudflared.exe：
  https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-windows-amd64.exe
然后重新运行本脚本；或者用 -NoTunnel 先只在本机验证。
'@
            }
            Write-Ok "已下载 $cloudflared"
        }
    }
    Write-Ok "使用 $cloudflared"

    # 免费快速隧道偶尔会被 Cloudflare 限流（日志里是 429 Tunnelstore request failed），
    # 这种情况下重开一次基本就好了，所以最多试 3 次。
    $publicUrl = $null
    $attempts = 3
    for ($attempt = 1; $attempt -le $attempts -and -not $publicUrl; $attempt++) {
        if ($attempt -gt 1) {
            Write-Note "上一次没拿到地址（可能是 Cloudflare 临时限流），第 $attempt 次重试 ..."
            Start-Sleep -Seconds 5
            if ($tunnelProc -and -not $tunnelProc.HasExited) {
                Stop-Process -Id $tunnelProc.Id -Force -ErrorAction SilentlyContinue
            }
        }

        $tunnelLog = Join-Path $env:TEMP "eatwhat-tunnel-$stamp-$attempt.log"
        $tunnelProc = Start-Process -FilePath $cloudflared `
            -ArgumentList @('tunnel', '--url', "http://127.0.0.1:$Port", '--no-autoupdate') `
            -PassThru -WindowStyle Hidden `
            -RedirectStandardOutput "$tunnelLog.out" -RedirectStandardError $tunnelLog

        for ($i = 0; $i -lt 60; $i++) {
            Start-Sleep -Milliseconds 500
            foreach ($f in @($tunnelLog, "$tunnelLog.out")) {
                if (Test-Path $f) {
                    $text = Get-Content $f -Raw -ErrorAction SilentlyContinue
                    if ($text -and $text -match 'https://[a-z0-9][a-z0-9-]*\.trycloudflare\.com') {
                        $publicUrl = $Matches[0]
                        break
                    }
                }
            }
            if ($publicUrl) { break }
            if ($tunnelProc.HasExited) { break }
        }

        if (-not $publicUrl) {
            foreach ($f in @($tunnelLog, "$tunnelLog.out")) {
                if (Test-Path $f) { Get-Content $f -Tail 6 | Where-Object { $_ -match 'ERR|error|failed|429' } | ForEach-Object { Write-Note $_ } }
            }
        }
    }

    if (-not $publicUrl) {
        throw @'
隧道没能拿到公网地址（Cloudflare 返回 429，是免费快速隧道对出口 IP 的临时配额限制）。
先这样试，按成功率排序：
  1) 把电脑连到手机热点（换一个出口 IP）再跑本脚本，通常立刻就好
  2) 等 30~60 分钟再跑一次（配额按 IP 恢复）
  3) 换长期方案：云服务器 + docker compose（项目里已备好 docker-compose.yml / deploy/）
  4) Tailscale / ZeroTier 组虚拟局域网，再用 .\scripts\share-public.cmd -NoTunnel 起服务
  5) natapp / 花生壳 / frp 等国内内网穿透
详细步骤见 docs\DEPLOY.md。
'@
    }

    $line = '=' * 64
    Write-Host "`n$line" -ForegroundColor Green
    Write-Host "  公网地址（发给朋友即可，注意是 https）:" -ForegroundColor Green
    Write-Host "  $publicUrl" -ForegroundColor White
    Write-Host "$line" -ForegroundColor Green
    Write-Note '这个地址是临时的：关掉窗口就失效，每次重启都会变。'
    Write-Note '你的电脑要保持开机、后端和本窗口都不能关。'
    Write-Note '按 Ctrl+C 结束（会同时关闭页面服务和隧道）。'

    Wait-Process -Id $tunnelProc.Id
}
finally {
    foreach ($p in @($tunnelProc, $previewProc)) {
        if ($p -and -not $p.HasExited) {
            try { Stop-Process -Id $p.Id -Force -ErrorAction SilentlyContinue } catch { }
        }
    }
    Write-Host "`n已停止页面服务和隧道。" -ForegroundColor DarkGray
}
