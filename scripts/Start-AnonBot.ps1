Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path

function Require-Command([string]$name, [string]$guide) {
  if (-not (Get-Command $name -ErrorAction SilentlyContinue)) {
    Write-Host "缺少 $name。$guide" -ForegroundColor Yellow
    exit 1
  }
}

function Read-Secret([string]$prompt) {
  $secret = Read-Host $prompt -AsSecureString
  $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)
  try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer) }
  finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer) }
}

Require-Command 'java' '请安装 JDK 21，并重新打开本脚本。'
Require-Command 'sbt' '请安装 sbt 1.x，并重新打开本脚本。项目会使用 project/build.properties 指定的版本。'
Require-Command 'node' '请安装 Node.js 20.19+ 或 22.12+。'
Require-Command 'npm' '请随 Node.js 安装 npm。'

if (-not $env:QQBOT_HOST) { $env:QQBOT_HOST = '127.0.0.1' }
if (-not $env:QQBOT_SNOWLUMA_HOME) {
  $candidate = Join-Path $env:USERPROFILE 'Documents\deepseek-harness\default-workspace\_incoming\SnowLuma-v2'
  if (Test-Path (Join-Path $candidate 'release.json')) {
    $env:QQBOT_SNOWLUMA_HOME = $candidate
    Write-Host '已找到本机 SnowLuma 2.4.0。启动后可在部署页管理进程。'
  } else {
    $customHome = Read-Host 'SnowLuma 解压目录（没有则直接回车跳过）'
    if ($customHome -and (Test-Path (Join-Path $customHome 'release.json'))) {
      $env:QQBOT_SNOWLUMA_HOME = $customHome
    }
  }
}

$dbHost = if ($env:QQBOT_DB_HOST) { $env:QQBOT_DB_HOST } else { '127.0.0.1' }
$dbPort = if ($env:QQBOT_DB_PORT) { [int]$env:QQBOT_DB_PORT } else { 5432 }
if (-not (Test-NetConnection -ComputerName $dbHost -Port $dbPort -InformationLevel Quiet)) {
  Write-Host "无法连接 PostgreSQL：${dbHost}:${dbPort}" -ForegroundColor Yellow
  Write-Host '请先安装并启动 PostgreSQL，创建 qqbot 数据库与 qqbot 用户，再重新双击启动。'
  Write-Host '安装与首次配置说明：docs/33-windows-start-guide.md'
  exit 1
}

if (Test-NetConnection -ComputerName 127.0.0.1 -Port 8080 -InformationLevel Quiet) {
  Write-Host '8080 端口已被占用。请先确认是否已有后端在运行。' -ForegroundColor Yellow
  exit 1
}
if (Test-NetConnection -ComputerName 127.0.0.1 -Port 5173 -InformationLevel Quiet) {
  Write-Host '5173 端口已被占用。请先确认是否已有前端在运行。' -ForegroundColor Yellow
  exit 1
}

if (-not $env:QQBOT_DB_PASSWORD) {
  $env:QQBOT_DB_PASSWORD = Read-Secret '请输入本机 qqbot 数据库用户密码'
}
if (-not $env:QQBOT_DB_PASSWORD) {
  Write-Host '数据库密码不能为空。' -ForegroundColor Yellow
  exit 1
}

if (-not $env:QQBOT_CHAT_DEEPSEEK_API_KEY -and -not $env:QQBOT_DEEPSEEK_API_KEY -and (Read-Host '配置 Bot 聊天的 DeepSeek Key？输入 y，回车跳过').Trim().ToLower() -eq 'y') {
  $env:QQBOT_CHAT_DEEPSEEK_API_KEY = Read-Secret '请输入 Bot 聊天 DeepSeek Key（输入时不会显示）'
}
if (-not $env:QQBOT_ASSISTANT_DEEPSEEK_API_KEY -and (Read-Host '配置平台辅助生成人设与资料摘要的独立 DeepSeek Key？输入 y，回车跳过').Trim().ToLower() -eq 'y') {
  $env:QQBOT_ASSISTANT_DEEPSEEK_API_KEY = Read-Secret '请输入平台辅助 DeepSeek Key（输入时不会显示）'
}
if (-not $env:QQBOT_RSSHUB_BASE_URL -and (Read-Host '需要使用自己的 RSSHub 地址吗？输入 y 配置，回车使用默认').Trim().ToLower() -eq 'y') {
  $env:QQBOT_RSSHUB_BASE_URL = Read-Host '请输入 RSSHub HTTPS 或本机 HTTP 根地址'
}
if (-not $env:QQBOT_SNOWLUMA_HTTP_URL -and (Read-Host '本次启动要启用 QQ 空间发布吗？输入 y 配置，回车跳过').Trim().ToLower() -eq 'y') {
  $env:QQBOT_SNOWLUMA_HTTP_URL = Read-Host '请输入 SnowLuma 本机 HTTP 根地址（例：http://127.0.0.1:3000）'
  $env:QQBOT_SNOWLUMA_HTTP_EXPECTED_QQ = Read-Host '请输入 SnowLuma 当前登录的 QQ 号'
  if ((Read-Host 'SnowLuma HTTP 动作需要 token 吗？输入 y 配置，回车跳过').Trim().ToLower() -eq 'y') {
    $env:QQBOT_SNOWLUMA_HTTP_TOKEN = Read-Secret '请输入 SnowLuma HTTP token（输入时不会显示）'
  }
}
if (-not $env:QQBOT_BILIBILI_OPENCLI_ENABLED -and (Read-Host '本次启动要启用 B站 Bot 账号的审核后评论吗？输入 y 配置，回车跳过').Trim().ToLower() -eq 'y') {
  if (-not (Get-Command 'opencli' -ErrorAction SilentlyContinue)) {
    Write-Host '未找到 OpenCLI；先按 docs/35-qzone-comments-and-platform-mentions.md 安装并检查 Edge 连接。' -ForegroundColor Yellow
  } else {
    $globalNodeModules = (& npm root -g).Trim()
    $openCliEntry = Join-Path $globalNodeModules '@jackwener/opencli/dist/src/main.js'
    if (-not (Test-Path $openCliEntry)) {
      Write-Host '找不到 OpenCLI 的 JavaScript 入口；检查全局安装。' -ForegroundColor Yellow
    } else {
      $env:QQBOT_OPENCLI_ENTRY = $openCliEntry
    }
    $env:QQBOT_BILIBILI_BOT_UID = Read-Host '请输入 Bot 专属 B站账号的公开数字 UID'
    if ($env:QQBOT_BILIBILI_BOT_UID -match '^[1-9][0-9]{0,18}$' -and $env:QQBOT_OPENCLI_ENTRY) {
      $env:QQBOT_BILIBILI_OPENCLI_ENABLED = 'true'
    } else {
      Write-Host 'UID 或 OpenCLI 入口不正确，本次不启用 B站发送。' -ForegroundColor Yellow
    }
  }
}
if (-not $env:QQBOT_XHH_CLI_ENABLED -and (Read-Host '本次启动要启用小黑盒 Edge 网页登录后的审核评论吗？输入 y 配置，回车跳过').Trim().ToLower() -eq 'y') {
  $xhhCommand = Get-Command 'xiaoheihe-cli' -ErrorAction SilentlyContinue
  if (-not $xhhCommand) {
    Write-Host '未找到 xiaoheihe-cli；请先按 docs/35-qzone-comments-and-platform-mentions.md 安装并在 Edge 完成 Bot 账号登录。' -ForegroundColor Yellow
  } else {
    $env:QQBOT_XHH_CLI_PATH = $xhhCommand.Source
    $env:QQBOT_XHH_BOT_ID = Read-Host '请输入 Bot 专属小黑盒账号的公开数字 ID'
    if ($env:QQBOT_XHH_CLI_PATH -match '\.exe$' -and $env:QQBOT_XHH_BOT_ID -match '^[1-9][0-9]{0,18}$') {
      $env:QQBOT_XHH_CLI_ENABLED = 'true'
    } else {
      Write-Host '小黑盒 CLI 路径或账号 ID 无效，本次不启用发送。' -ForegroundColor Yellow
    }
  }
}

$frontendPath = Join-Path $projectRoot 'frontend'
$nodeModules = Join-Path $frontendPath 'node_modules'
$frontendCommand = if (Test-Path $nodeModules) { 'npm run dev' } else { 'npm ci; if ($LASTEXITCODE -eq 0) { npm run dev }' }

try {
  Start-Process powershell.exe -WorkingDirectory $projectRoot -ArgumentList @('-NoExit', '-Command', 'sbt run')
} finally {
  Remove-Item Env:QQBOT_DB_PASSWORD -ErrorAction SilentlyContinue
  Remove-Item Env:QQBOT_DEEPSEEK_API_KEY -ErrorAction SilentlyContinue
  Remove-Item Env:QQBOT_CHAT_DEEPSEEK_API_KEY -ErrorAction SilentlyContinue
  Remove-Item Env:QQBOT_ASSISTANT_DEEPSEEK_API_KEY -ErrorAction SilentlyContinue
  Remove-Item Env:QQBOT_SNOWLUMA_HTTP_TOKEN -ErrorAction SilentlyContinue
  Remove-Item Env:QQBOT_SNOWLUMA_HTTP_EXPECTED_QQ -ErrorAction SilentlyContinue
}
Start-Process powershell.exe -WorkingDirectory $frontendPath -ArgumentList @('-NoExit', '-Command', $frontendCommand)

Write-Host '后端与前端已在两个独立窗口启动。等待终端显示就绪后，打开 http://127.0.0.1:5173/welcome'
Write-Host '关闭对应终端即可停止服务。SnowLuma 和 QQ 登录需要另外在 Windows 上由你操作。'
